package dev.begati.youtubeauto

import android.app.Presentation
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Bundle
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.widget.FrameLayout
import androidx.car.app.AppManager
import androidx.car.app.CarContext
import androidx.car.app.CarToast
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.SurfaceCallback
import androidx.car.app.SurfaceContainer
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.CarIcon
import androidx.car.app.navigation.model.NavigationTemplate
import androidx.core.graphics.drawable.IconCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import java.net.URL
import org.json.JSONObject
import kotlin.concurrent.thread

// Car's Tocar/Pausar: only with a video to control - a video page (playing or paused) or one playing elsewhere (miniplayer).
internal fun playToggleShown(url: String, playing: Boolean) = playing || videoIdFromUrl(url) != null

/**
 * Renders a WebView onto the car's navigation Surface through a VirtualDisplay + Presentation.
 * The WebView outlives the surface (the display just loses its surface), so audio keeps going
 * while another car app is on screen; everything is torn down only when the screen is destroyed.
 */
class YoutubeScreen(ctx: CarContext) : Screen(ctx), SurfaceCallback {
    private var display: VirtualDisplay? = null
    private var displaySize: List<Int>? = null
    private var presentation: Presentation? = null
    private var webView: WebView? = null
    private var root: FrameLayout? = null
    // Host's visible area as left, top, right, bottom (see webViewBounds).
    private var area: List<Int>? = null
    // Uptime of the last template refresh asked to confirm a media card (see onVisibleAreaChanged).
    private var confirmAt = 0L
    // The WebView's client: loading screen and retries while offline (see OfflineRetry).
    private var client: OfflineRetry? = null
    // Set while a video is fullscreen; calling it exits fullscreen.
    private var exitFullscreen: WebChromeClient.CustomViewCallback? = null
    private var playing = false
    // End of the video (spec video-end): uptime since the page reports it ended (0 while not), and the autoplay state
    // last seen in the page (null: never seen).
    private var endedAt = 0L
    // Whether YouTube's player has a previous and a next video (spec prev-next), as the page last reported.
    private var hasPrevious = false
    private var hasNext = false
    // Video id the neighbors above belong to.
    private var neighborsOf: String? = null
    private var autonav: Boolean? = null
    // Whether the car already started the next video for the current end (spec next-video).
    private var nextSent = false
    // Countdown panel back to the start page, and whether it is counting.
    private var endView: View? = null
    private var endText: android.widget.TextView? = null
    private var endPanel: View? = null
    private var endFill: View? = null
    private var endCounting = false
    private val goHome = Runnable {
        stopEnd()
        pageUrl = choice(carContext, HOME_PAGE)
        webView?.loadUrl(pageUrl)
    }
    // Whether this car screen already showed the gesture hint (see takeGestureHint), and the panel that shows it.
    private var hintShown = false
    private var hintView: View? = null
    private val hideHint = Runnable {
        hintView?.animate()?.alpha(0f)?.setDuration(200)?.withEndAction { hintView?.visibility = View.GONE }?.start()
    }
    // Whether the last template built had Tocar/Pausar: a page change that flips it rebuilds the template.
    private var toggleShown = false
    private var positionMs = PlaybackState.PLAYBACK_POSITION_UNKNOWN
    private var durationMs = 0L
    private var rate = 1f
    // elapsedRealtime of the PlaybackState last published (see setTime).
    private var published = 0L
    // Metadata last published, to add the duration once the page reports it.
    private var meta: MediaMetadata? = null
    // Title, channel and artwork URL of the metadata last published, to skip duplicate reports and stale downloads.
    private var metaKey = ""
    // Audio-only cover over the page while the car moves (flag "audioWhileMoving"), with the video's art and title.
    private var cover: View? = null
    private var coverArt: android.widget.ImageView? = null
    private var coverTitle: android.widget.TextView? = null
    // Double-tap bubble (see skipBubble): its pieces, and the total it shows since the first of a run of double taps.
    private var skipView: FrameLayout? = null
    private var skipMoon: View? = null
    private var skipLabel: android.widget.LinearLayout? = null
    private var skipIcon: android.widget.ImageView? = null
    private var skipText: android.widget.TextView? = null
    private var skipTotal = 0
    // Drag on a video (see onScroll): the seek indicator, and the gesture in progress (null between gestures).
    private var dragView: View? = null
    private var dragTime: android.widget.TextView? = null
    private var dragDiff: android.widget.TextView? = null
    private var dragFill: View? = null
    private var dragSeeking: Boolean? = null
    private var dragChips = false
    private var dragId: String? = null
    private var dragStartMs = 0L
    private var dragFingerX = 0f
    private var dragTargetMs = 0L
    // The host never says the finger lifted: 300 ms without a scroll ends the gesture.
    private val endDrag = Runnable {
        if (dragSeeking == true && dragId == videoIdFromUrl(pageUrl)) js(jsSeekTo(dragTargetMs / 1000.0))
        dragSeeking = null
        dragView?.visibility = View.GONE
    }
    private var skipAt = 0L
    private val ui = android.os.Handler(android.os.Looper.getMainLooper())
    // Next turn of Waze / Maps (see NavListener), top start corner over everything; shownTurn is the maneuver text on screen.
    private var navView: View? = null
    private var navCard: View? = null
    private var navIcon: android.widget.ImageView? = null
    private var navBadge: android.widget.ImageView? = null
    private var navDistance: android.widget.TextView? = null
    private var navText: android.widget.TextView? = null
    private var shownTurn: String? = null
    private val navChanged = { showNav() }
    // Options changed on the phone while the car screen is up: apply them at once. Held here, prefs keep it weakly.
    // Only the keys nothing in the car writes back: quality and speed are also saved by the page itself.
    private val navPref = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        when (key) {
            "navOverlay" -> showNav()
            "textZoom" -> webView?.settings?.textZoom = choice(carContext, TEXT_ZOOM).toInt()
            "audioWhileMoving", "locationGrantedAt" -> {
                listenSpeed()
                updateCover()
            }
            // Same values the page saves when the driver changes them in the player: no change, no event, no loop.
            "captions", "quality", "speed" -> applyPlayback()
        }
    }
    private val hideSkip = Runnable {
        skipView?.animate()?.alpha(0f)?.setDuration(200)?.withEndAction { skipView?.visibility = View.GONE }
    }
    private var moving = false
    private var lastFix: android.location.Location? = null
    private val speedListener = android.location.LocationListener { l ->
        // Fixes without a speed get one from the distance to the previous fix.
        val prev = lastFix
        lastFix = l
        val dt = prev?.let { (l.elapsedRealtimeNanos - it.elapsedRealtimeNanos) / 1e9f } ?: 0f
        val mps = if (l.hasSpeed()) l.speed else if (dt > 0) l.distanceTo(prev!!) / dt else return@LocationListener
        val m = movingAfter(moving, mps)
        if (m != moving) {
            moving = m
            updateCover()
        }
    }

    // Steering-wheel next/previous: tap changes video, hold seeks (spec wheel-hold).
    private val wheelTick = Runnable { wheel.tick() }
    private val wheel: WheelKeys = WheelKeys({ ui.postDelayed(wheelTick, it) }, { ui.removeCallbacks(wheelTick) }) {
        when (it) {
            Wheel.NEXT -> js(JS_NEXT)
            Wheel.PREVIOUS -> js(previousJs(hasPrevious))
            Wheel.FORWARD -> js(jsSeekBy(10))
            Wheel.BACK -> js(jsSeekBy(-10))
        }
    }

    // Steering-wheel / car media-card controls land here while this screen is alive.
    private val session = mediaSession(ctx).apply {
        setCallback(object : MediaSession.Callback() {
            override fun onMediaButtonEvent(i: Intent): Boolean {
                @Suppress("DEPRECATION") // the typed overload is API 33+
                val k = i.getParcelableExtra<android.view.KeyEvent>(Intent.EXTRA_KEY_EVENT) ?: return super.onMediaButtonEvent(i)
                val down = k.action == android.view.KeyEvent.ACTION_DOWN
                val long = k.flags and android.view.KeyEvent.FLAG_LONG_PRESS != 0
                return wheel.key(down, k.keyCode, k.repeatCount, long) || super.onMediaButtonEvent(i)
            }
            override fun onPlay() { js(JS_PLAY) }
            override fun onPause() { js(JS_PAUSE) }
            override fun onSkipToNext() { js(JS_NEXT) }
            override fun onSkipToPrevious() { js(previousJs(hasPrevious)) } // same as the side strip's previous
            override fun onSeekTo(pos: Long) { js(jsSeekTo(pos / 1000.0)) }
            override fun onCustomAction(action: String, extras: Bundle?) {
                when (action) {
                    REWIND -> js(jsSeekBy(-10))
                    FORWARD -> js(jsSeekBy(10))
                }
            }
            override fun onPlayFromMediaId(mediaId: String, extras: Bundle?) = open(watchUrl(mediaId))
            override fun onPlayFromSearch(query: String?, extras: Bundle?) {
                if (query.isNullOrBlank()) js(JS_PLAY) else searchToPlay(query, ::open)
            }
        })
    }

    init {
        carLink = this
        ctx.getCarService(AppManager::class.java).setSurfaceCallback(this)
        pendingUrl?.let { pageUrl = it }
        pendingUrl = null
        pageUrl = startUrl(prefs(ctx), pageUrl)
        setPlaying(false)
        listenSpeed()
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) {
                stopSpeed()
                teardown()
                if (carLink === this@YoutubeScreen) carLink = null
                // Session is process-wide (MediaService holds its token): detach, don't release.
                session.setCallback(idleCallback)
                session.setPlaybackState(playbackState(false))
            }
        })
    }

    val hasPlayer get() = webView != null

    // Speed for the audio-only cover, from the phone's GPS while the flag is on. Not the car's speed sensor: Android
    // Auto only hands that to apps holding CAR_SPEED, which a sideloaded app can't get. Location access is asked on
    // the phone (LoginActivity); without it the page just stays.
    // ponytail: GPS runs while the car screen lives; fine in a car on a charger, add a lower-power source if battery shows up
    private fun listenSpeed() {
        if (!flag(carContext, "audioWhileMoving")) return stopSpeed()
        if (carContext.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) != android.content.pm.PackageManager.PERMISSION_GRANTED) return
        runCatching {
            carContext.getSystemService(android.location.LocationManager::class.java).requestLocationUpdates(
                android.location.LocationManager.GPS_PROVIDER, 1000L, 0f, speedListener, android.os.Looper.getMainLooper(),
            )
        }
    }

    private fun stopSpeed() {
        runCatching { carContext.getSystemService(android.location.LocationManager::class.java).removeUpdates(speedListener) }
        moving = false
        updateCover()
    }

    // Shows the cover while moving with the flag on; the video keeps playing under it.
    private fun updateCover() {
        val on = moving && flag(carContext, "audioWhileMoving")
        cover?.visibility = if (on) View.VISIBLE else View.GONE
        coverTitle?.text = meta?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty()
        val art = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
        // No artwork: a headphones icon in its place.
        coverArt?.imageTintList = if (art != null) null else android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)
        if (art != null) coverArt?.setImageBitmap(art) else coverArt?.setImageResource(R.drawable.ic_headphones)
        placeEnd() // the cover came or went during a countdown
    }

    // Opens [url] in the car; with no player yet it loads pageUrl when the car shows the screen.
    private fun open(url: String) {
        if (!lifecycle.currentState.isAtLeast(Lifecycle.State.CREATED)) return waitForCar(url) // screen gone meanwhile
        stopEnd()
        pageUrl = url
        val wv = webView
        if (wv != null) wv.loadUrl(url) else sharedSession?.setPlaybackState(waitingForCar())
    }

    /** Reloads the car page (after the phone signs in, so it shows the account). */
    fun reload() {
        webView?.reload()
    }

    /** Re-applies the saved quality and speed to the current video (after the car settings or the phone change them). */
    fun applyPlayback() {
        js(JS_APPLY_QUALITY)
        js(JS_APPLY_PLAYBACK)
    }

    private fun js(code: String) {
        webView?.evaluateJavascript(code, null)
    }

    private fun setPlaying(p: Boolean) {
        // On screen: the surface is drawn, no audio cover over it, and no list (settings, search) pushed on top.
        val visible = display?.surface != null && cover?.visibility != View.VISIBLE && screenManager.top === this
        if (p) stopEnd() // playing again: no countdown back to the start page
        if (p && takeGestureHint(prefs(carContext), onWatch, visible, hintShown)) {
            hintShown = true
            showHint()
        }
        playing = p
        published = SystemClock.elapsedRealtime()
        session.setPlaybackState(playbackState(p, positionMs, rate))
        invalidate()
        dropVideoIfGone()
    }

    private fun setNeighbors(prev: Boolean, next: Boolean) {
        if (prev == hasPrevious && next == hasNext) return
        hasPrevious = prev
        hasNext = next
        invalidate() // the side strip shows next only when there is one
    }

    private fun setEnded(e: Boolean, an: Int, video: String) {
        autonav = if (an < 0) null else an == 1
        endedAt = if (!e) 0L else endedAt.takeIf { it > 0 } ?: SystemClock.uptimeMillis()
        // Autoplay outside a playlist: start YouTube's pick now instead of after its ~10 s wait. If nothing starts,
        // the countdown below still goes home.
        if (earlyNextDue(e, autonav, pageUrl, nextSent, video)) {
            nextSent = true
            js(JS_NEXT)
        }
        if (!e) nextSent = false
        val due = flag(carContext, "fullscreen") && endCountdownDue(e, autonav, SystemClock.uptimeMillis() - endedAt)
        // Only while the video screen is in front and drawn: a countdown nobody sees must not change the page. The page
        // keeps reporting the end, so it starts once the driver is back; leaving cancels a running one.
        val seen = screenManager.top === this && display?.surface != null
        if (!e || !seen) stopEnd() else if (due && !endCounting) startEnd()
    }

    // 5 s with the bar emptying, then the chosen start page (goHome); a tap goes at once (onClick).
    private fun startEnd() {
        val view = endView ?: return
        endCounting = true
        endText?.text = carContext.getString(R.string.going_home, carContext.getString(homeLabel(prefs(carContext))))
        placeEnd()
        endFill?.run {
            animate().cancel()
            // The track's fixed width: the panel may never have been laid out yet (GONE), so width can still be 0.
            pivotX = if (layoutDirection == View.LAYOUT_DIRECTION_RTL) 240 * resources.displayMetrics.density else 0f
            scaleX = 1f
            animate().scaleX(0f).setDuration(5000).setInterpolator(android.view.animation.LinearInterpolator()).start()
        }
        view.alpha = 0f
        view.visibility = View.VISIBLE
        view.animate().alpha(1f).setDuration(200).start()
        ui.removeCallbacks(goHome)
        ui.postDelayed(goHome, 5000)
    }

    // The video plays again or the page left it: no countdown.
    private fun stopEnd() {
        if (!endCounting) return
        endCounting = false
        ui.removeCallbacks(goHome)
        endFill?.animate()?.cancel()
        endView?.visibility = View.GONE
        placeEnd() // the cover gets its art back
    }

    // Countdown over the audio-only cover: at the bottom, with the cover's art hidden so its title and line move up and
    // stay clear of the panel even at 800x480; without the cover, centered. Re-run when the cover shows or hides.
    private fun placeEnd() {
        val overCover = endCounting && cover?.visibility == View.VISIBLE
        coverArt?.visibility = if (overCover) View.GONE else View.VISIBLE
        val panel = endPanel ?: return
        panel.layoutParams = FrameLayout.LayoutParams(-2, -2,
            if (overCover) android.view.Gravity.BOTTOM or android.view.Gravity.CENTER_HORIZONTAL else android.view.Gravity.CENTER).apply {
            if (overCover) bottomMargin = (8 * panel.resources.displayMetrics.density).toInt()
        }
    }

    // Off a video page with nothing playing (Início, search): no video is left in the car, so the phone bar and the
    // media card stop showing the last one and its progress.
    private fun dropVideoIfGone() {
        if (metaKey.isEmpty() || playToggleShown(pageUrl, playing)) return
        meta = null
        metaKey = ""
        durationMs = 0L
        positionMs = PlaybackState.PLAYBACK_POSITION_UNKNOWN
        session.setMetadata(null)
        session.setPlaybackState(playbackState(false))
        updateCover()
    }

    // Position and duration of the URL's video, from the page every 500 ms. No invalidate(): the template doesn't show them.
    private fun setTime(id: String, seconds: Int, duration: Int, playbackRate: Float) {
        resumeAt = id to seconds
        skipSponsors(id, seconds)
        // Readers extrapolate from the last published state, so republish only when that drifts (seek, rate change,
        // stall), not every 500 ms.
        val now = SystemClock.elapsedRealtime()
        val expected = positionMs + if (playing) ((now - published) * rate).toLong() else 0L
        positionMs = seconds * 1000L
        if (playbackRate != rate || kotlin.math.abs(positionMs - expected) > 1500) {
            rate = playbackRate
            published = now
            session.setPlaybackState(playbackState(playing, positionMs, rate))
        } else {
            positionMs = expected // keep the published baseline
        }
        val ms = duration * 1000L
        if (ms > 0 && ms != durationMs) {
            durationMs = ms
            meta?.let { session.setMetadata(MediaMetadata.Builder(it).putLong(MediaMetadata.METADATA_KEY_DURATION, ms).build()) }
        }
    }

    // SponsorBlock segments of video sbId, and those already jumped (a seek back into one plays it).
    private var sbId = ""
    private var sbSegments: List<Pair<Double, Double>> = emptyList()
    private val sbSkipped = mutableSetOf<Pair<Double, Double>>()

    // Fetches a new video's segments once, then jumps each one as playback enters it.
    private fun skipSponsors(id: String, seconds: Int) {
        if (!flag(carContext, "sponsorBlock")) return
        if (id != sbId) {
            sbId = id
            sbSegments = emptyList()
            sbSkipped.clear()
            thread {
                // 404 means no segments for that prefix: the same empty list as a failure.
                val segs = runCatching {
                    parseSegments(URL(sponsorUrl(id)).openStream().bufferedReader().use { it.readText() }, id)
                }.getOrDefault(emptyList())
                carContext.mainExecutor.execute { if (sbId == id) sbSegments = segs }
            }
            return
        }
        val seg = segmentAt(sbSegments, seconds) ?: return
        if (!sbSkipped.add(seg)) return
        js(jsSeekTo(seg.second))
        CarToast.makeText(carContext, R.string.sponsor_skipped, CarToast.LENGTH_SHORT).show()
    }

    private fun setMeta(title: String, artist: String, art: String) {
        val key = "$title|$artist|$art"
        if (key == metaKey) return
        metaKey = key
        durationMs = 0L // the next time report brings the new video's duration
        fun publish(bmp: Bitmap?) {
            if (metaKey != key || !lifecycle.currentState.isAtLeast(Lifecycle.State.CREATED)) return
            meta = MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, title)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, artist)
                .apply { bmp?.let { putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, it) } }
                .apply { if (durationMs > 0) putLong(MediaMetadata.METADATA_KEY_DURATION, durationMs) }
                .build()
            session.setMetadata(meta)
            updateCover()
        }
        publish(null)
        if (!art.startsWith("https://")) return
        thread {
            val bmp = runCatching {
                val full = URL(art).openStream().use(BitmapFactory::decodeStream)
                // Metadata crosses Binder (~1 MB limit), so cap the artwork size.
                val (w, h) = artSize(full.width, full.height)
                if (w != full.width || h != full.height) Bitmap.createScaledBitmap(full, w, h, true) else full
            }.getOrNull()
            carContext.mainExecutor.execute { publish(bmp) }
        }
    }

    private fun icon(id: Int) = CarIcon.Builder(IconCompat.createWithResource(carContext, id)).build()

    // A page picked in Go to: open it and come back to the car screen over settings and the menu.
    private fun goTo(url: String) {
        pageUrl = url
        webView?.loadUrl(url)
        screenManager.popToRoot()
    }

    // Whether the side strip last built was a video's (with previous/next): a page change that flips it rebuilds.
    private var stripWatch = false

    // One action of the side strip (see mapStrip).
    private fun mapAction(key: String): Action = when (key) {
        // Previous video in YouTube's queue, or the start of this one when there is none (spec prev-next).
        "previous" -> Action.Builder().setIcon(icon(R.drawable.ic_skip_previous))
            .setOnClickListener { js(previousJs(hasPrevious)) }.build()
        "next" -> Action.Builder().setIcon(icon(R.drawable.ic_skip_next)).setOnClickListener { js(JS_NEXT) }.build()
        // Go to (Início, Inscrições, Histórico, Playlists) while browsing, one tap from the page.
        "goto" -> Action.Builder().setIcon(icon(R.drawable.ic_video_library))
            .setOnClickListener { screenManager.push(HomeMenuScreen(carContext, ::goTo)) }.build()
        else -> Action.Builder()
            .setIcon(icon(R.drawable.ic_settings))
            .setOnClickListener {
                stopEnd() // a list over the video: the countdown would run unseen
                screenManager.push(SettingsScreen(carContext, onGo = ::goTo) {
                    // Flags are read live by the page; zoom, quality, speed and captions need a push.
                    webView?.settings?.textZoom = choice(carContext, TEXT_ZOOM).toInt()
                    applyPlayback()
                    listenSpeed() // the audio flag may have just been turned on
                    updateCover()
                    showNav() // on-screen navigation may have just been turned on or off
                    invalidate()
                })
            }
            .build()
    }

    // Strips pinned while the video is stopped (spec video-title): rebuilt on every play/pause through setPlaying.
    private var pin = false

    private fun ActionStrip.Builder.add(a: Action) =
        addAction(if (pin) Action.Builder(a).setFlags(Action.FLAG_IS_PERSISTENT).build() else a)

    override fun onGetTemplate(): androidx.car.app.model.Template {
        pin = stripsPinned(onWatch, playing, carContext.carAppApiLevel)
        return NavigationTemplate.Builder()
        .setActionStrip(
            ActionStrip.Builder()
                .add(Action.Builder().setIcon(icon(R.drawable.ic_arrow_back)).setOnClickListener {
                    stopEnd() // leaving the video: no countdown landing over the page gone back to
                    exitFullscreen?.onCustomViewHidden() ?: webView?.goBack()
                }.build())
                // The configured start page, the same place the end-of-video countdown goes (spec critique-fixes).
                .add(Action.Builder().setIcon(icon(R.drawable.ic_home)).setOnClickListener {
                    stopEnd()
                    pageUrl = choice(carContext, HOME_PAGE)
                    webView?.loadUrl(pageUrl)
                }.build())
                .apply {
                    toggleShown = playToggleShown(pageUrl, playing)
                    if (toggleShown)
                        add(Action.Builder().setIcon(icon(if (playing) R.drawable.ic_pause else R.drawable.ic_play_arrow)).setOnClickListener { js(JS_TOGGLE) }.build())
                }
                .add(Action.Builder().setIcon(icon(R.drawable.ic_search)).setOnClickListener {
                    stopEnd()
                    screenManager.push(SearchScreen(carContext) { query ->
                        pageUrl = searchUrl(query)
                        webView?.loadUrl(pageUrl)
                    })
                }.build())
                .build()
        )
        .setMapActionStrip(
            ActionStrip.Builder().apply {
                stripWatch = onWatch
                for (key in mapStrip(onWatch, hasNext)) add(mapAction(key))
            }.build()
        )
        .build()
    }

    override fun onSurfaceAvailable(container: SurfaceContainer) {
        val surface = container.surface ?: return
        val size = listOf(container.width, container.height, container.dpi)
        // Same size: reattach to the live display, page and playback untouched.
        // Different size: Presentation dismisses itself on metric changes, so rebuild (reloads pageUrl).
        if (display != null && size == displaySize) {
            display?.surface = surface
            return
        }
        teardown()
        val dm = carContext.getSystemService(DisplayManager::class.java)
        val vd = dm.createVirtualDisplay("youtube", container.width, container.height, container.dpi, surface, 0)
        display = vd
        displaySize = size
        // Explicit dark theme without an action bar (AppTheme has one, a black band over the page): the WebView asks
        // YouTube for dark mode whatever the phone or the car day/night mode is.
        presentation = Presentation(carContext, vd.display, android.R.style.Theme_DeviceDefault_NoActionBar).apply {
            val frame = FrameLayout(context)
            val offline = offlineView(context, car = true)
            val wv = WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                // Bigger text and tap targets for a touchscreen at arm's length.
                settings.textZoom = choice(carContext, TEXT_ZOOM).toInt()
                addJavascriptInterface(object {
                    @JavascriptInterface
                    fun playing(p: Boolean) = carContext.mainExecutor.execute { setPlaying(p) }

                    @JavascriptInterface
                    fun quality() = choice(carContext, QUALITY)

                    @JavascriptInterface
                    fun speed() = choice(carContext, SPEED)

                    @JavascriptInterface
                    fun saveQuality(q: String) = setChoice(carContext, QUALITY, q)

                    @JavascriptInterface
                    fun saveSpeed(r: String) = setChoice(carContext, SPEED, r)

                    @JavascriptInterface
                    fun time(id: String, t: Int, dur: Int, rate: Float) = carContext.mainExecutor.execute { setTime(id, t, dur, rate) }

                    @JavascriptInterface
                    fun flag(key: String) = flag(carContext, key)

                    @JavascriptInterface
                    fun aspect() = choice(carContext, ASPECT)

                    @JavascriptInterface
                    fun neighbors(prev: Boolean, next: Boolean) = carContext.mainExecutor.execute { setNeighbors(prev, next) }

                    @JavascriptInterface
                    fun ended(e: Boolean, autonav: Int, video: String) = carContext.mainExecutor.execute { setEnded(e, autonav, video) }

                    @JavascriptInterface
                    fun meta(title: String, artist: String, art: String) =
                        carContext.mainExecutor.execute { setMeta(title, artist, art) }
                }, "yta")
                webViewClient = object : OfflineRetry(carContext, offline) {
                    override fun onLoaded(view: WebView) {
                        view.evaluateJavascript(PAGE_JS, null)
                    }

                    // The car has no keyboard for Google's sign-in form: keep the page, point to the phone.
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                        if (!request.isForMainFrame || !isCarSignIn(request.url.toString())) return false
                        if (screenManager.top !is SignInScreen) screenManager.push(SignInScreen(carContext))
                        return true
                    }

                    override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
                        url ?: return
                        pageUrl = url
                        // Another video: the last one's previous/next no longer apply until the page reports this one's.
                        if (videoIdFromUrl(url) != neighborsOf) {
                            neighborsOf = videoIdFromUrl(url)
                            setNeighbors(false, false)
                        }
                        if (playToggleShown(url, playing) != toggleShown || (videoIdFromUrl(url) != null) != stripWatch) invalidate()
                        dropVideoIfGone()
                    }
                }
                client = webViewClient as OfflineRetry // the object above
                webChromeClient = object : WebChromeClient() {
                    private var custom: View? = null

                    override fun onShowCustomView(view: View, callback: CustomViewCallback) {
                        custom = view
                        exitFullscreen = callback
                        frame.addView(view, 1) // over the page, under the offline screen and the audio cover
                        fitToArea() // the native fullscreen video also stops at a media card
                    }

                    override fun onHideCustomView() {
                        custom?.let(frame::removeView)
                        custom = null
                        exitFullscreen = null
                    }
                }
                // Ads are stripped from the player responses before the page reads them (assets/page_start.js); a
                // WebView without document-start scripts keeps only the skip in PAGE_JS.
                if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                    val start = carContext.assets.open("page_start.js").bufferedReader().use { it.readText() }
                    WebViewCompat.addDocumentStartJavaScript(this, start, setOf("https://m.youtube.com"))
                }
                loadUrl(withResume(pageUrl, resumeAt))
            }
            webView = wv
            root = frame
            frame.addView(wv)
            // Gesture feedback: over the page, under the offline screen and the audio cover.
            frame.addView(skipBubble(context).also { skipView = it })
            frame.addView(dragIndicator(context).also { dragView = it })
            frame.addView(gestureHint(context).also { hintView = it })
            frame.addView(offline)
            frame.addView(audioCover(context).also { cover = it })
            frame.addView(navOverlay(context).also { navView = it }) // over the audio cover too: driving is when it matters
            frame.addView(endIndicator(context).also { endView = it }) // over the audio cover too: same dead end under it
            onNavChanged = navChanged
            prefs(carContext).registerOnSharedPreferenceChangeListener(navPref)
            showNav()
            updateCover()
            fitToArea()
            setContentView(frame)
            show()
        }
    }

    // Keep the display, WebView and playback alive; only drop the surface we can no longer draw on.
    override fun onSurfaceDestroyed(container: SurfaceContainer) {
        display?.surface = null
        stopEnd() // unseen: it starts again from the next ended report once the screen is back
        if (!flag(carContext, "background")) js(JS_PAUSE)
    }

    private fun teardown() {
        client?.release()
        client = null
        webView?.destroy()
        presentation?.dismiss()
        display?.release()
        webView = null
        root = null
        cover = null
        coverArt = null
        coverTitle = null
        ui.removeCallbacks(hideSkip)
        ui.removeCallbacks(wheelTick)
        ui.removeCallbacks(endDrag)
        dragSeeking = null
        dragView = null
        ui.removeCallbacks(hideHint)
        hintView = null
        ui.removeCallbacks(goHome)
        endCounting = false
        endView = null
        endText = null
        endPanel = null
        endFill = null
        dragTime = null
        dragDiff = null
        dragFill = null
        if (onNavChanged === navChanged) onNavChanged = null
        prefs(carContext).unregisterOnSharedPreferenceChangeListener(navPref)
        navView = null
        navCard = null
        navIcon = null
        navBadge = null
        navDistance = null
        navText = null
        shownTurn = null
        skipView = null
        skipMoon = null
        skipLabel = null
        skipIcon = null
        skipText = null
        exitFullscreen = null
        presentation = null
        display = null
        displaySize = null
    }

    // Visible area: it shrinks while the action strips show and when a media card sits beside the app.
    // Going back full screen from the split view, the host sends the full area and then repeats the split one,
    // correcting it only when the strips next hide (~10 s). So an area with a card is confirmed once by a template
    // refresh, which makes the host resend the real area; the 2 s window keeps a real card from looping.
    // ponytail: host quirk seen on the DHU; drop the refresh if the host starts sending the right area on its own
    override fun onVisibleAreaChanged(visibleArea: android.graphics.Rect) {
        area = visibleArea.run { listOf(left, top, right, bottom) }
        val (w, h) = displaySize ?: return
        fitToArea()
        val now = SystemClock.uptimeMillis()
        if (webViewBounds(w, h, area) != listOf(0, 0, w, h) && now - confirmAt > 2000) {
            confirmAt = now
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                if (lifecycle.currentState.isAtLeast(Lifecycle.State.CREATED)) invalidate()
            }, 500)
        }
    }

    // Sizes every child of the frame: the WebView and, while shown, the native fullscreen video.
    private fun fitToArea() {
        val frame = root ?: return
        val (w, h) = displaySize ?: return
        val (l, t, r, b) = webViewBounds(w, h, area)
        for (i in 0 until frame.childCount) {
            frame.getChildAt(i).layoutParams = FrameLayout.LayoutParams(r - l, b - t).apply {
                leftMargin = l
                topMargin = t
            }
        }
    }

    // Half-moon on the tapped side with an arrow and the seconds skipped, like YouTube's own double-tap feedback.
    // Sized per show from the WebView's area (see showSkip); never takes touches.
    private fun skipBubble(ctx: Context) = FrameLayout(ctx).apply {
        visibility = View.GONE
        addView(View(ctx).also { skipMoon = it }.apply {
            background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(0x99000000.toInt()) // white label over white video: 5.7:1
            }
        })
        addView(android.widget.LinearLayout(ctx).also { skipLabel = it }.apply {
            orientation = android.widget.LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            addView(android.widget.ImageView(ctx).also { skipIcon = it }.apply {
                imageTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)
            }, android.widget.LinearLayout.LayoutParams(dp(56), dp(56)))
            addView(android.widget.TextView(ctx).also { skipText = it }.apply {
                setTextColor(android.graphics.Color.WHITE)
                textSize = 20f
                typeface = android.graphics.Typeface.DEFAULT_BOLD
                setShadowLayer(4f, 0f, 1f, 0x80000000.toInt())
                setPadding(0, dp(4), 0, 0)
            }, android.widget.LinearLayout.LayoutParams(-2, -2))
        })
    }

    private fun showSkip(skip: Int) {
        val view = skipView ?: return
        val (w, h) = displaySize ?: return
        val (l, t, r, b) = webViewBounds(w, h, area)
        val now = SystemClock.uptimeMillis()
        val added = skipTotal != 0 && addSkip(skipTotal, skipAt, skip, now) != skip
        skipTotal = addSkip(skipTotal, skipAt, skip, now)
        skipAt = now
        // Physical side, also in right-to-left languages: it is where the finger was.
        val side = if (skipTotal < 0) android.view.Gravity.LEFT else android.view.Gravity.RIGHT
        val aw = r - l
        val ah = b - t
        val out = (aw * 0.12f).toInt() // part of the moon off the edge, so its curve faces the middle
        skipMoon?.layoutParams = FrameLayout.LayoutParams((aw * 0.42f).toInt(), (ah * 1.6f).toInt(), side or android.view.Gravity.CENTER_VERTICAL).apply {
            if (side == android.view.Gravity.LEFT) leftMargin = -out else rightMargin = -out
        }
        // The host's strips sit on the page's edge while shown (the visible area shrinks by them): the label keeps clear.
        val strip = area?.let { if (side == android.view.Gravity.LEFT) it[0] - l else r - it[2] }?.coerceIn(0, aw / 4) ?: 0
        skipLabel?.layoutParams = FrameLayout.LayoutParams((aw * 0.42f).toInt() - out - strip, -2, side or android.view.Gravity.CENTER_VERTICAL).apply {
            if (side == android.view.Gravity.LEFT) leftMargin = strip else rightMargin = strip
        }
        skipIcon?.setImageResource(if (skipTotal < 0) R.drawable.ic_rewind else R.drawable.ic_fast_forward)
        skipText?.text = carContext.getString(R.string.seek_seconds, kotlin.math.abs(skipTotal))
        ui.removeCallbacks(hideSkip)
        view.animate().cancel()
        if (view.visibility != View.VISIBLE) {
            view.alpha = 0f
            view.visibility = View.VISIBLE
        }
        view.animate().alpha(1f).setDuration(120).setInterpolator(android.view.animation.DecelerateInterpolator()).start()
        // Each added 10 s nudges the count, so the change reads at a glance.
        if (added) skipLabel?.run {
            scaleX = 1.15f
            scaleY = 1.15f
            animate().scaleX(1f).scaleY(1f).setDuration(160).setInterpolator(android.view.animation.DecelerateInterpolator()).start()
        }
        ui.postDelayed(hideSkip, 600)
    }

    // Player and progress bar in surface px, the main video's duration and time; read from the page when a gesture lands.
    private class Geometry(val player: List<Float>?, val bar: List<Float>?, val durationMs: Long, val positionMs: Long)

    private fun geometry(then: (Geometry) -> Unit) {
        val wv = webView ?: return
        val (w, h) = displaySize ?: return
        val (l, t) = webViewBounds(w, h, area)
        val d = wv.resources.displayMetrics.density
        wv.evaluateJavascript(JS_GEOMETRY) { json ->
            // Unreadable page: no player, no bar, no duration, so the gesture falls back to what it did before.
            val o = runCatching { JSONObject(json) }.getOrNull() ?: JSONObject()
            fun rect(k: String) = o.optJSONArray(k)?.let { a -> List(4) { (a.getDouble(it) * d).toFloat() + if (it % 2 == 0) l else t } }
            then(Geometry(rect("p"), rect("b"), (o.optDouble("d", 0.0) * 1000).toLong(), (o.optDouble("t", 0.0) * 1000).toLong()))
        }
    }

    private val onWatch get() = videoIdFromUrl(pageUrl) != null

    // Double tap (the host's onScale with factor 2): 10 s back on the player's left half, forward on its right half.
    override fun onScale(focusX: Float, focusY: Float, scaleFactor: Float) {
        touched()
        if (scaleFactor != 2f || !onWatch) return // a pinch, or no video: nothing to read
        geometry { g ->
            val skip = doubleTapSkip(onWatch, scaleFactor, focusX, focusY, g.player)
            if (skip == 0) return@geometry
            js(jsSeekBy(skip))
            showSkip(skip)
        }
    }

    // Black screen with the video's art, title and "Audio only while driving"; swallows taps.
    // Sizes in dp of [ctx]'s display: the car's virtual display.
    private fun audioCover(ctx: Context): View = FrameLayout(ctx).apply {
        setBackgroundColor(android.graphics.Color.BLACK)
        visibility = View.GONE
        isClickable = true
        addView(
            android.widget.LinearLayout(ctx).apply {
                orientation = android.widget.LinearLayout.VERTICAL
                gravity = android.view.Gravity.CENTER_HORIZONTAL
                setPadding(dp(32), 0, dp(32), 0)
                addView(android.widget.ImageView(ctx).also { coverArt = it }, android.widget.LinearLayout.LayoutParams(dp(320), dp(180)))
                addView(android.widget.TextView(ctx).also { coverTitle = it }.apply {
                    setTextColor(android.graphics.Color.WHITE)
                    textSize = 24f
                    maxLines = 2
                    ellipsize = android.text.TextUtils.TruncateAt.END
                    gravity = android.view.Gravity.CENTER
                    setPadding(0, dp(24), 0, dp(8))
                })
                addView(android.widget.TextView(ctx).apply {
                    setText(R.string.audio_only_moving)
                    setTextColor(0xB3FFFFFF.toInt())
                    textSize = 20f
                    gravity = android.view.Gravity.CENTER
                })
            },
            FrameLayout.LayoutParams(-1, -2, android.view.Gravity.CENTER),
        )
    }

    // Next-turn card, same family as the drag panel: maneuver icon, distance big, maneuver text below. Never takes touches.
    private fun navOverlay(ctx: Context) = FrameLayout(ctx).apply {
        visibility = View.GONE
        addView(android.widget.LinearLayout(ctx).also { navCard = it }.apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPaddingRelative(dp(14), dp(12), dp(20), dp(14))
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = dp(PANEL_CORNER_DP).toFloat()
                setColor(PANEL_SCRIM)
            }
            elevation = dp(4).toFloat()
            addView(FrameLayout(ctx).apply {
                addView(android.widget.ImageView(ctx).also { navIcon = it }, FrameLayout.LayoutParams(dp(72), dp(72)))
                // Source badge: 26 dp app icon in a 2 dp ring of the card's color, so it reads apart from the arrow.
                addView(android.widget.ImageView(ctx).also { navBadge = it }.apply {
                    visibility = View.GONE
                    setPadding(dp(2), dp(2), dp(2), dp(2))
                    background = android.graphics.drawable.GradientDrawable().apply {
                        shape = android.graphics.drawable.GradientDrawable.OVAL
                        setColor(0xFF000000.toInt())
                    }
                }, FrameLayout.LayoutParams(dp(30), dp(30), android.view.Gravity.BOTTOM or android.view.Gravity.END))
                // Inside the icon's box: the card clips anything past it (a negative margin cut the badge).
            }, android.widget.LinearLayout.LayoutParams(dp(72), dp(72)).apply {
                marginEnd = dp(14)
            })
            addView(android.widget.LinearLayout(ctx).apply {
                orientation = android.widget.LinearLayout.VERTICAL
                addView(android.widget.TextView(ctx).also { navDistance = it }.apply {
                    setTextColor(android.graphics.Color.WHITE)
                    textSize = 32f
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    fontFeatureSettings = "tnum" // the distance counts down without the card twitching
                    includeFontPadding = false
                    maxLines = 1
                })
                addView(android.widget.TextView(ctx).also { navText = it }.apply {
                    setTextColor(0xDEFFFFFF.toInt())
                    textSize = 20f
                    maxLines = 2
                    ellipsize = android.text.TextUtils.TruncateAt.END
                    maxWidth = dp(290) // two lines of 20 sp at the width 18 sp had
                    setPadding(0, dp(2), 0, 0)
                })
            }, android.widget.LinearLayout.LayoutParams(-2, -2))
        // Start corner: top right in right-to-left languages, where reading begins.
        }, FrameLayout.LayoutParams(-2, -2, android.view.Gravity.TOP or android.view.Gravity.START).apply {
            marginStart = dp(12)
            topMargin = dp(12)
        })
    }

    // Shows, updates or hides the card from navFeed. Only a new maneuver animates; the distance ticking down does not.
    private fun showNav() {
        val view = navView ?: return
        val turn = navToShow(prefs(carContext), navFeed)
        if (turn == null) {
            if (view.visibility == View.VISIBLE) view.animate().alpha(0f).setDuration(150).withEndAction { view.visibility = View.GONE }.start()
            shownTurn = null
            return
        }
        navDistance?.text = turn.distance
        navDistance?.visibility = if (turn.distance.isEmpty()) View.GONE else View.VISIBLE
        navText?.text = turn.maneuver
        navText?.visibility = if (turn.maneuver.isEmpty()) View.GONE else View.VISIBLE
        val icon = turn.icon
        // Maps' arrow is a one-color glyph tinted black (seen on the phone): white, like the app's own icons.
        navIcon?.imageTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)
        if (icon != null) navIcon?.setImageIcon(icon) else navIcon?.setImageResource(maneuverIcon(maneuverOf(turn.maneuver)))
        // Who sends the route: the app's own launcher icon, small, on the maneuver icon's corner.
        val badge = runCatching { carContext.packageManager.getApplicationIcon(turn.app) }.getOrNull()
        navBadge?.setImageDrawable(badge)
        navBadge?.visibility = if (badge == null) View.GONE else View.VISIBLE
        val ease = android.view.animation.DecelerateInterpolator(2f)
        if (view.visibility == View.VISIBLE) {
            view.animate().cancel() // a hide still fading out (a quick remove + post) would end GONE
            view.alpha = 1f
        }
        if (view.visibility != View.VISIBLE) {
            view.animate().cancel()
            view.alpha = 0f
            view.visibility = View.VISIBLE
            navCard?.translationY = -navCard!!.resources.displayMetrics.density * 8
            view.animate().alpha(1f).setDuration(200).setInterpolator(ease).start()
            navCard?.animate()?.translationY(0f)?.setDuration(240)?.setInterpolator(ease)?.start()
        } else if (turn.maneuver != shownTurn) navCard?.run {
            scaleX = 0.96f
            scaleY = 0.96f
            pivotX = if (layoutDirection == View.LAYOUT_DIRECTION_RTL) width.toFloat() else 0f // grows from its corner
            pivotY = 0f
            animate().scaleX(1f).scaleY(1f).setDuration(220).setInterpolator(ease).start()
        }
        shownTurn = turn.maneuver
    }

    // Centered panel at the end of a video (spec video-end): "Voltando para Início" and a bar emptying in 5 s; same
    // family as the drag panel. Never takes touches: a tap reaches onClick, which goes at once.
    private fun endIndicator(ctx: Context) = FrameLayout(ctx).apply {
        visibility = View.GONE
        addView(android.widget.LinearLayout(ctx).also { endPanel = it }.apply {
            orientation = android.widget.LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER_HORIZONTAL
            setPadding(dp(28), dp(16), dp(28), dp(20))
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = dp(PANEL_CORNER_DP).toFloat()
                setColor(PANEL_SCRIM)
            }
            addView(android.widget.TextView(ctx).also { endText = it }.apply {
                setTextColor(android.graphics.Color.WHITE)
                textSize = 24f
                gravity = android.view.Gravity.CENTER
                maxLines = 2
                maxWidth = dp(420)
                typeface = android.graphics.Typeface.DEFAULT_BOLD
            }, android.widget.LinearLayout.LayoutParams(-2, -2))
            // What the tap does (onClick goes at once): otherwise nothing on screen says it.
            addView(android.widget.TextView(ctx).apply {
                setText(R.string.going_home_tap)
                setTextColor(0xB3FFFFFF.toInt())
                textSize = 20f
                gravity = android.view.Gravity.CENTER
                maxLines = 2 // "Коснитесь, чтобы перейти сейчас" is 2.4x the English
                maxWidth = dp(420)
                setPadding(0, dp(2), 0, dp(12))
            }, android.widget.LinearLayout.LayoutParams(-2, -2))
            addView(FrameLayout(ctx).apply {
                setBackgroundColor(0x4DFFFFFF)
                addView(View(ctx).also { endFill = it }.apply { setBackgroundColor(android.graphics.Color.WHITE) }, FrameLayout.LayoutParams(-1, -1))
            }, android.widget.LinearLayout.LayoutParams(dp(240), dp(PANEL_BAR_DP)))
        }, FrameLayout.LayoutParams(-2, -2, android.view.Gravity.CENTER))
    }

    // The three video gestures on the first videos (takeGestureHint), at the bottom in the panels' family: icon, what
    // to do, what it does. Never takes touches; goes after 8 s or at the first touch (the driver is trying them).
    private fun gestureHint(ctx: Context) = FrameLayout(ctx).apply {
        visibility = View.GONE
        addView(android.widget.LinearLayout(ctx).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(dp(24), dp(16), dp(28), dp(16))
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = dp(PANEL_CORNER_DP).toFloat()
                setColor(PANEL_SCRIM)
            }
            GESTURE_ROWS.forEachIndexed { i, (title, text, icon) ->
                addView(android.widget.LinearLayout(ctx).apply {
                    orientation = android.widget.LinearLayout.HORIZONTAL
                    gravity = android.view.Gravity.CENTER_VERTICAL
                    addView(android.widget.ImageView(ctx).apply {
                        setImageResource(icon)
                        imageTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)
                    }, android.widget.LinearLayout.LayoutParams(dp(32), dp(32)).apply { marginEnd = dp(16) })
                    addView(android.widget.LinearLayout(ctx).apply {
                        orientation = android.widget.LinearLayout.VERTICAL
                        addView(android.widget.TextView(ctx).apply {
                            setText(title)
                            setTextColor(android.graphics.Color.WHITE)
                            textSize = 20f
                            typeface = android.graphics.Typeface.DEFAULT_BOLD
                            maxLines = 1
                            ellipsize = android.text.TextUtils.TruncateAt.END
                        })
                        addView(android.widget.TextView(ctx).apply {
                            setText(text)
                            setTextColor(0xB3FFFFFF.toInt())
                            textSize = 20f
                            maxLines = 1
                            ellipsize = android.text.TextUtils.TruncateAt.END
                        })
                    }, android.widget.LinearLayout.LayoutParams(-2, -2))
                }, android.widget.LinearLayout.LayoutParams(-2, -2).apply { if (i > 0) topMargin = dp(10) })
            }
        }, FrameLayout.LayoutParams(-2, -2, android.view.Gravity.BOTTOM or android.view.Gravity.CENTER_HORIZONTAL).apply {
            bottomMargin = dp(16)
            marginStart = dp(16)
            marginEnd = dp(16)
        })
    }

    private fun showHint() {
        val view = hintView ?: return
        view.animate().cancel()
        view.alpha = 0f
        view.translationY = view.resources.displayMetrics.density * 8
        view.visibility = View.VISIBLE
        view.animate().alpha(1f).translationY(0f).setDuration(240).setInterpolator(android.view.animation.DecelerateInterpolator(2f)).start()
        ui.removeCallbacks(hideHint)
        ui.postDelayed(hideHint, 8000)
    }

    // Any touch on the car screen: the hint has done its job.
    private fun touched() {
        if (hintView?.visibility != View.VISIBLE) return
        ui.removeCallbacks(hideHint)
        hideHint.run()
    }

    // Centered panel while a drag seeks: target / duration, the signed jump and a track at the target.
    private fun dragIndicator(ctx: Context) = FrameLayout(ctx).apply {
        visibility = View.GONE
        addView(android.widget.LinearLayout(ctx).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER_HORIZONTAL
            setPadding(dp(28), dp(16), dp(28), dp(20))
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = dp(PANEL_CORNER_DP).toFloat()
                setColor(PANEL_SCRIM)
            }
            addView(android.widget.TextView(ctx).also { dragTime = it }.apply {
                setTextColor(android.graphics.Color.WHITE)
                textSize = 32f
                typeface = android.graphics.Typeface.DEFAULT_BOLD
                fontFeatureSettings = "tnum" // digits keep their width while they change
            }, android.widget.LinearLayout.LayoutParams(-2, -2))
            addView(android.widget.TextView(ctx).also { dragDiff = it }.apply {
                setTextColor(0xB3FFFFFF.toInt())
                textSize = 20f
                fontFeatureSettings = "tnum"
                setPadding(0, dp(2), 0, dp(12))
            }, android.widget.LinearLayout.LayoutParams(-2, -2))
            addView(FrameLayout(ctx).apply {
                setBackgroundColor(0x4DFFFFFF)
                addView(View(ctx).also { dragFill = it }.apply { setBackgroundColor(android.graphics.Color.WHITE) }, FrameLayout.LayoutParams(0, -1))
            }, android.widget.LinearLayout.LayoutParams(dp(240), dp(PANEL_BAR_DP)))
        }, FrameLayout.LayoutParams(-2, -2, android.view.Gravity.CENTER))
    }

    // A drag on a video that starts sideways seeks, the WebView's width being the whole video; any other drag scrolls
    // the page. The seek happens once, when the drag ends (endDrag), not on every scroll.
    override fun onScroll(distanceX: Float, distanceY: Float) {
        touched()
        ui.removeCallbacks(endDrag)
        ui.postDelayed(endDrag, 300)
        // distanceX is how far the content would scroll: positive when the finger moves left.
        if (dragSeeking == null) {
            dragSeeking = dragSeeks(onWatch, durationMs, -distanceX, distanceY)
            dragChips = dragScrollsChips(onWatch, distanceX, distanceY)
            dragId = videoIdFromUrl(pageUrl)
            dragStartMs = positionMs.coerceAtLeast(0)
            dragFingerX = 0f
            // positionMs lags up to 500 ms: start from the page's own time as soon as it answers.
            if (dragSeeking == true) geometry { g -> if (dragSeeking == true && g.durationMs > 0) { dragStartMs = g.positionMs; showDrag() } }
        }
        if (dragChips) return js(jsScrollChips((distanceX / (webView?.resources?.displayMetrics?.density ?: 1f)).toInt()))
        if (dragSeeking != true) {
            webView?.scrollBy(distanceX.toInt(), distanceY.toInt())
            return
        }
        dragFingerX -= distanceX
        showDrag()
    }

    private fun showDrag() {
        val (w, h) = displaySize ?: return
        val (l, _, r) = webViewBounds(w, h, area)
        dragTargetMs = dragTargetMs(dragStartMs, dragFingerX, (r - l).toFloat(), durationMs)
        val (time, diff) = dragLabel(dragTargetMs, durationMs, dragStartMs)
        dragTime?.text = time
        dragDiff?.text = diff
        val track = (dragFill?.parent as? View)?.width ?: 0
        dragFill?.layoutParams = dragFill?.layoutParams?.apply { width = (track * dragTargetMs / durationMs).toInt() }
        dragView?.visibility = View.VISIBLE
    }

    // Called only on hosts with Car API level >= 5. On a video, a tap on YouTube's visible progress bar seeks there
    // (the player ignores a tap with no movement); any other tap goes to the page.
    override fun onClick(x: Float, y: Float) {
        touched()
        if (endCounting) return goHome.run() // the countdown's tap: go now
        if (!onWatch) return tap(x, y)
        geometry { g ->
            val ms = barTapMs(x, y, g.bar, g.durationMs)
            if (ms == null) tap(x, y) else js(jsSeekTo(ms / 1000.0))
        }
    }

    private fun tap(x: Float, y: Float) {
        val target = root ?: return
        val t = SystemClock.uptimeMillis()
        for (action in intArrayOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
            val e = MotionEvent.obtain(t, t, action, x, y, 0)
            target.dispatchTouchEvent(e)
            e.recycle()
        }
    }
}

// Moving above 2 m/s (7 km/h), stopped again below 0.5 m/s: the gap keeps a crawl in traffic from flickering.
// ponytail: thresholds picked, not measured; retune if the cover lags at a stop or blinks in stop-and-go
internal fun movingAfter(was: Boolean, mps: Float) = if (was) mps >= 0.5f else mps > 2f

// Corners, background and progress bar of the car's panels (drag, end countdown, turn card): one look. The background
// keeps white text above 12:1 even over a white video frame.
internal const val PANEL_CORNER_DP = 16
// dp in px of this view's display (the car's virtual display for car overlays).
private fun View.dp(n: Int) = (n * resources.displayMetrics.density).toInt()
internal const val PANEL_BAR_DP = 6
internal const val PANEL_SCRIM = 0xCC000000.toInt()

/**
 * The car's side strip (spec prev-next): on a video, previous, next (only when YouTube has one), aspect and settings;
 * elsewhere settings only, as the aspect changes nothing off a video (spec critique-fixes). The host allows four.
 */
// The car's strips stay up while a video is stopped (spec video-title); the flag needs Car API 4.
internal fun stripsPinned(onWatch: Boolean, playing: Boolean, carApi: Int) = onWatch && !playing && carApi >= 4

internal fun mapStrip(onWatch: Boolean, hasNext: Boolean) =
    if (!onWatch) listOf("goto", "settings") else listOfNotNull("previous", "next".takeIf { hasNext }, "settings")

/**
 * Script for previous, from the car's side strip and from the steering wheel / media card alike: the previous video
 * in YouTube's queue when there is one, else the start of the current video.
 */
internal fun previousJs(hasPrevious: Boolean) = if (hasPrevious) JS_PREVIOUS else JS_RESTART

/**
 * Whether a video that [ended] (for [endedForMs]) should start the countdown back to the start page (spec video-end):
 * with autoplay off ([autonav] false) nothing comes next, so at once; on or unknown, only if YouTube opened nothing in
 * 10 s.
 */
internal fun endCountdownDue(ended: Boolean, autonav: Boolean?, endedForMs: Long) =
    ended && (autonav == false || endedForMs >= 10_000)

/**
 * Whether the car starts the next video itself as a video [ended] on page [url] (spec next-video): only outside a
 * playlist (YouTube already moves a playlist on at once), with autoplay ([autonav]) known to be on (YouTube would wait
 * about 10 s), once per end ([sent] is whether it already did), and only when the player's own video ([playerVideo])
 * is the URL's: during an ad the player holds the ad, whose end is not the video's.
 */
internal fun earlyNextDue(ended: Boolean, autonav: Boolean?, url: String, sent: Boolean, playerVideo: String) =
    ended && autonav == true && !sent && !Regex("[?&]list=").containsMatchIn(url) && playerVideo == videoIdFromUrl(url)

internal const val GESTURE_HINT_SESSIONS = 3
