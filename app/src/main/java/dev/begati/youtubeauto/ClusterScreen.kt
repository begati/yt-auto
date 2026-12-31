package dev.begati.youtubeauto

import android.app.Presentation
import android.graphics.Color
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.MediaMetadata
import android.media.session.MediaController
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.car.app.AppManager
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.SurfaceCallback
import androidx.car.app.SurfaceContainer
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.navigation.model.NavigationTemplate
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

/** What the instrument cluster shows (issue #36): never the video, which the driver must not see. */
internal sealed class ClusterContent {
    /** The next turn of Waze / Google Maps, read from their navigation notification (NavListener). */
    data class Turn(val turn: NavInstruction) : ClusterContent()
    /** No route: what is playing, as a media card would show it. */
    data class NowPlaying(val title: String, val channel: String) : ClusterContent()
    /** Nothing playing: the app's icon on the cluster's background. */
    object Idle : ClusterContent()
}

internal fun clusterContent(turn: NavInstruction?, title: String?, channel: String?): ClusterContent = when {
    turn != null -> ClusterContent.Turn(turn)
    !title.isNullOrBlank() -> ClusterContent.NowPlaying(title, channel.orEmpty())
    else -> ClusterContent.Idle
}

/**
 * Android Auto gives the instrument cluster to the navigation app in front, which YT Auto is while open; without a
 * cluster session it shows a black box with our icon there (issue #36). This session draws [ClusterContent] instead.
 */
internal class ClusterSession : Session() {
    override fun onCreateScreen(intent: android.content.Intent): Screen = ClusterScreen(carContext)
}

internal class ClusterScreen(ctx: CarContext) : Screen(ctx), SurfaceCallback {
    private val ui = Handler(Looper.getMainLooper())
    private var display: VirtualDisplay? = null
    private var presentation: Presentation? = null
    private var icon: ImageView? = null
    private var big: TextView? = null
    private var small: TextView? = null
    private var shown: ClusterContent? = null
    private val controller: MediaController = mediaSession(ctx).controller
    private val navHook = { render() }
    private val media = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) = render()
    }

    init {
        ctx.getCarService(AppManager::class.java).setSurfaceCallback(this)
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onCreate(owner: LifecycleOwner) {
                onClusterNavChanged = navHook
                controller.registerCallback(media, ui)
            }

            override fun onDestroy(owner: LifecycleOwner) {
                if (onClusterNavChanged === navHook) onClusterNavChanged = null
                controller.unregisterCallback(media)
                teardown()
            }
        })
    }

    // The host draws neither the strip nor the template's own parts on the cluster; the template only has to be valid.
    override fun onGetTemplate() = NavigationTemplate.Builder()
        .setActionStrip(ActionStrip.Builder().addAction(Action.Builder().setTitle("YT Auto").build()).build())
        .build()

    override fun onSurfaceAvailable(container: SurfaceContainer) {
        val surface = container.surface ?: return
        teardown()
        val vd = carContext.getSystemService(DisplayManager::class.java)
            .createVirtualDisplay("yt-auto-cluster", container.width, container.height, container.dpi, surface, 0)
        display = vd
        presentation = Presentation(carContext, vd.display, android.R.style.Theme_DeviceDefault_NoActionBar).apply {
            setContentView(layout(context, container.width, container.height))
            show()
        }
        shown = null
        render()
    }

    override fun onSurfaceDestroyed(container: SurfaceContainer) = teardown()

    private fun teardown() {
        presentation?.dismiss()
        display?.release()
        presentation = null
        display = null
        icon = null
        big = null
        small = null
    }

    // Centered icon over two lines, sized from the cluster's own height (clusters range from a strip to a whole dial).
    private fun layout(ctx: android.content.Context, w: Int, h: Int): View {
        val dark = carContext.isDarkMode
        val fg = if (dark) Color.WHITE else 0xFF202124.toInt()
        val side = (minOf(w, h) * 0.38f).toInt()
        return FrameLayout(ctx).apply {
            setBackgroundColor(if (dark) Color.BLACK else 0xFFF1F3F4.toInt())
            addView(LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                addView(ImageView(ctx).also { icon = it }, LinearLayout.LayoutParams(side, side))
                fun line(size: Float, bold: Boolean) = TextView(ctx).apply {
                    setTextColor(fg)
                    setTextSize(TypedValue.COMPLEX_UNIT_PX, size)
                    if (bold) typeface = android.graphics.Typeface.DEFAULT_BOLD
                    gravity = Gravity.CENTER
                    maxLines = 1
                    ellipsize = android.text.TextUtils.TruncateAt.END
                    maxWidth = (w * 0.9f).toInt()
                }
                addView(line(h * 0.14f, true).also { big = it })
                addView(line(h * 0.09f, false).also { small = it })
            }, FrameLayout.LayoutParams(-2, -2, Gravity.CENTER))
        }
    }

    private fun render() {
        val icon = icon ?: return
        val m = controller.metadata
        val c = clusterContent(navFeed.current, m?.getString(MediaMetadata.METADATA_KEY_TITLE), m?.getString(MediaMetadata.METADATA_KEY_ARTIST))
        if (c == shown) return
        shown = c
        val fg = if (carContext.isDarkMode) Color.WHITE else 0xFF202124.toInt()
        icon.imageTintList = null
        when (c) {
            is ClusterContent.Turn -> {
                val arrow = c.turn.icon
                icon.imageTintList = android.content.res.ColorStateList.valueOf(fg)
                if (arrow != null) icon.setImageIcon(arrow) else icon.setImageResource(maneuverIcon(maneuverOf(c.turn.maneuver)))
                big?.text = c.turn.distance
                small?.text = c.turn.maneuver
            }
            is ClusterContent.NowPlaying -> {
                icon.setImageResource(R.mipmap.ic_launcher)
                big?.text = c.title
                small?.text = c.channel
            }
            ClusterContent.Idle -> {
                icon.setImageResource(R.mipmap.ic_launcher)
                big?.text = ""
                small?.text = ""
            }
        }
        big?.visibility = if (big?.text.isNullOrEmpty()) View.GONE else View.VISIBLE
        small?.visibility = if (small?.text.isNullOrEmpty()) View.GONE else View.VISIBLE
    }
}
