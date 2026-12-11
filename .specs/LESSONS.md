# LESSONS - auto-maintained by scripts/lessons.py

> Machine-owned. Do NOT hand-edit. Changes are overwritten on the next `lessons.py` write.
> Canonical state lives in `.specs/lessons.json`. Edit lessons only via the script.
> promote_threshold=2 distinct features · window_days=45 · quarantine_threshold=2

## Confirmed (load these at Plan/Checks)

Corroborated across multiple features. Safe to apply as guidance.

### L-004 - A 'does not react to X failing' check must make X fail in the walk; observing the happy path proves nothing.
- signal: `weak_test` · recurrence: 2 feature(s) · scope: `webview` · harmful: 0
- features: offline-screen, car-polish
- evidence: OFF-06 / C6 (webview) (+1 more)
- last seen: 2026-11-11T17:15:45Z

## Candidates (under observation - do NOT load as guidance yet)

Seen once or not yet corroborated. Tracked, not trusted.

### L-001 - When a criterion lists alternative input sources (fallback chain), give each alternative its own asserted case; one green case leaves the others unpinned.
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `parser` · harmful: 0
- features: car-features-verification
- evidence: FEED-08 / C8 (parser)
- last seen: 2026-11-10T22:34:43Z

### L-002 - When a criterion says a state is discarded, test the round trip (change away and back); masking it against the current value passes a one-way test.
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `settings` · harmful: 0
- features: video-fill
- evidence: ASPECT-09 / C13 (settings)
- last seen: 2026-11-11T15:19:41Z

### L-003 - A setting shown on both car and phone needs a proof for each surface; the phone list is built separately from CHOICES.
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `settings` · harmful: 0
- features: video-fill
- evidence: ASPECT-06 / C10 (settings)
- last seen: 2026-11-11T15:19:41Z

### L-005 - A retry-forever loop needs its trigger narrowed to the errors a retry can cure; list the excluded error codes in the spec.
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `webview` · harmful: 0
- features: offline-screen
- evidence: OFF-09 (webview)
- last seen: 2026-11-11T16:01:23Z

### L-006 - A unit test must call the function the production path calls; grep for callers before pointing a check at a helper.
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `webview` · harmful: 0
- features: phone-remote
- evidence: CAST-05 / C6 (webview)
- last seen: 2026-11-11T16:38:30Z

### L-007 - Never build Android framework objects in top-level vals of a file the JVM tests load; use lazy or a function.
- signal: `gate_fail` · recurrence: 1 feature(s) · scope: `jvm-tests` · harmful: 0
- features: phone-remote
- evidence: waitingForCar (jvm-tests)
- last seen: 2026-11-11T16:38:30Z

### L-008 - A pure-function test of page state needs a walk that drives the real page into that state; the function cannot see what the page reports.
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `webview` · harmful: 0
- features: car-polish
- evidence: PLAYBTN-02 / C2 (webview)
- last seen: 2026-11-11T17:15:45Z

### L-009 - When narrowing which element the page reports state from, point every control at the same selector.
- signal: `spec_deviation` · recurrence: 1 feature(s) · scope: `webview` · harmful: 0
- features: car-polish
- evidence: YoutubeCarAppService.kt:171 (webview)
- last seen: 2026-11-11T17:15:45Z

### L-010 - A theme given to a Presentation or window brings its decor too; pick a NoActionBar variant and walk the screen edges after a theme change.
- signal: `gate_fail` · recurrence: 1 feature(s) · scope: `webview` · harmful: 0
- features: car-polish
- evidence: THEME-01 / C21 (webview)
- last seen: 2026-11-11T17:18:32Z

### L-011 - To read a host from a WebView URL use java.net.URL (or Uri.host), not java.net.URI: Chromium leaves | { } ^ unescaped in queries and URI throws on them; test with such a URL.
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `webview` · harmful: 0
- features: car-signin
- evidence: C1 / SIGNIN-01 (webview)
- last seen: 2026-11-17T23:34:16Z

### L-012 - A screen criterion that names contents (icon, text, buttons) needs a walk or a data test of those contents; a visibility-rule unit test alone does not prove it.
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `ui` · harmful: 0
- features: ui-polish
- evidence: C4 / SIGN-04 (ui)
- last seen: 2026-11-18T00:34:07Z

### L-013 - When a car template must redraw after an action, cite the walk that sees the redraw; a unit test of the next state misses a missing invalidate().
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `car-template` · harmful: 0
- features: ui-polish
- evidence: C14 / NAV-06 (car-template)
- last seen: 2026-11-18T00:34:07Z

### L-014 - A gesture's starting value (time, position) is read from the page when the gesture starts, not from a polled copy; a pure formula test does not cover where its input comes from.
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `car-gestures` · harmful: 0
- features: video-controls
- evidence: CTRL-14/CTRL-18 (car-gestures)
- last seen: 2026-11-18T15:11:02Z

### L-015 - A walk proof that names screenshots and a measured value needs those captured (screenshot loop during the user's gesture), not the user's verdict.
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `walk` · harmful: 0
- features: video-controls
- evidence: C15 (walk)
- last seen: 2026-11-18T15:11:03Z

### L-016 - Anything shown on the car screen in reaction to playback must check the video is on screen (surface attached, no audio cover): background play keeps the page running behind other apps.
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `car-screen` · harmful: 0
- features: gesture-hint
- evidence: HINT-04 (car-screen)
- last seen: 2026-11-18T15:25:56Z

### L-017 - A regex the JVM tests accept can crash on Android's ICU (the (?U) flag did at class load): install and open the app after any regex change, green unit tests prove nothing about Android syntax.
- signal: `gate_fail` · recurrence: 1 feature(s) · scope: `regex` · harmful: 0
- features: nav-instruction
- evidence: 84bb4b5 / C10 (regex)
- last seen: 2026-11-18T21:58:45Z

### L-018 - A setting that gates something already on the car screen must re-apply it when the setting changes, in the car and on the phone; a pure 'off shows nothing' test cannot see a stale view.
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `car-screen` · harmful: 0
- features: nav-instruction
- evidence: F1 / C19 (car-screen)
- last seen: 2026-11-18T21:58:45Z

### L-019 - When an AC lists player states, walk every one (end of video, ad) and hide YouTube elements with their descendants, not only the parent.
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `webview` · harmful: 0
- features: player-controls
- evidence: player-controls C1 (webview)
- last seen: 2026-11-19T13:18:36Z

### L-020 - A timed car overlay that changes the page must run only while the video screen is in front and drawn, and every strip action that leaves must stop it.
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `car-overlay` · harmful: 0
- features: video-end
- evidence: video-end finding 4 (car-overlay)
- last seen: 2026-11-19T13:39:10Z

### L-021 - When two controls (side strip, steering wheel) do the same thing, route both through one helper and test the helper's output, not a boolean.
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `car-controls` · harmful: 0
- features: prev-next
- evidence: prev-next finding 1-2 (car-controls)
- last seen: 2026-11-19T14:02:11Z

### L-022 - Android Auto binds the car app service on connect but the media browser only when the media card is used; hook car-connect logic on the session, not only onGetRoot.
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `car-install` · harmful: 0
- features: install-check
- evidence: install-check finding 2 (car-install)
- last seen: 2026-11-19T18:34:37Z

### L-023 - Before acting on a player event, confirm the player holds the URL's video, not an ad
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `webview` · harmful: 0
- features: next-video
- evidence: YoutubeCarAppService.kt:195 PAGE_JS ended report (verification finding) (webview)
- last seen: 2026-11-24T23:40:05Z

### L-024 - The app ships values-ar with supportsRtl: any phone-UI spacing must use start/end (layout direction), and the spec needs an RTL criterion walked with set-app-locales ar.
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `phone-ui` · harmful: 0
- features: app-bar-icon
- evidence: ICON-04 / C4 (phone-ui)
- last seen: 2026-11-28T20:23:48Z

### L-025 - LoginActivity shows one banner at a time (install replaces sign-in); an edge case naming both banners must walk each, dismissing the install banner to reach the sign-in one.
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `phone-ui` · harmful: 0
- features: app-bar-icon
- evidence: C3 (phone-ui)
- last seen: 2026-11-28T20:23:49Z

### L-026 - The DHU has no drag command; drive a drag with 'adb shell input -d <display of com.google.android.projection.gearhead/ktb> swipe', never mark it manual.
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `dhu` · harmful: 0
- features: screen-matrix
- evidence: C8 (dhu)
- last seen: 2026-11-29T00:32:57Z

### L-027 - A matrix walk captures every overlay and screen the criterion lists in every config, not a representative subset.
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `walk` · harmful: 0
- features: screen-matrix
- evidence: C28 (walk)
- last seen: 2026-11-29T00:32:57Z

### L-028 - Write walk proof lines from the files actually saved, after the walk, never from a naming plan.
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `walk` · harmful: 0
- features: screen-matrix
- evidence: C4 (walk)
- last seen: 2026-11-29T00:32:57Z

### L-029 - A phone setting the car screen reads must also be applied live when the phone writes it, including the permission it needs.
- signal: `spec_deviation` · recurrence: 1 feature(s) · scope: `car` · harmful: 0
- features: screen-matrix
- evidence: C15 (car)
- last seen: 2026-11-29T00:32:57Z

### L-030 - A layout fix for a short window is re-walked in the window that failed and on the base phone before its commit.
- signal: `gate_fail` · recurrence: 1 feature(s) · scope: `phone` · harmful: 0
- features: screen-matrix
- evidence: C37 (phone)
- last seen: 2026-11-29T00:32:57Z

### L-031 - For a state machine guard, test the trigger after every other state change (timeout, reset), not only straight after the state it guards.
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `state-machine` · harmful: 0
- features: wheel-hold
- evidence: C8/WH-08 (state-machine)
- last seen: 2026-11-29T01:04:25Z

### L-032 - An event that can arrive first must be tested as the first event, not only after the event that usually precedes it.
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `state-machine` · harmful: 0
- features: wheel-hold
- evidence: C6/WH-06 (state-machine)
- last seen: 2026-11-29T01:04:25Z

### L-033 - A timed on-screen window in the page must be sampled on every poll in the walk, including through buffering (player state 3), not only at its start and end.
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `webview` · harmful: 0
- features: video-title
- evidence: verification.md finding 1 (C8) (webview)
- last seen: 2026-11-30T17:16:57Z

### L-034 - Per-video state kept on window survives m.youtube.com SPA navigation: reset it when leaving /watch or when the video ends, and walk reopening the same video.
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `webview` · harmful: 0
- features: video-title
- evidence: verification.md finding 2 (C8) (webview)
- last seen: 2026-11-30T17:16:57Z

### L-035 - Text the app injects with dir=auto aligns to its own direction under Chromium; walk one Arabic string whenever the app draws page text near the car's strips.
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `webview` · harmful: 0
- features: video-title
- evidence: verification.md RTL finding (C1) (webview)
- last seen: 2026-11-30T17:16:57Z

### L-036 - A proof that code was only moved must compare whole declarations in order, not a bag of lines: reordered statements and moved initializers pass a multiset.
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `scripts` · harmful: 0
- features: file-split
- evidence: verification.md finding 1 (C2) (scripts)
- last seen: 2026-11-30T17:36:45Z

### L-037 - A structure proof must check content, not existence: grep the class each file must hold and the fields that must be gone, not just test -f.
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `specs` · harmful: 0
- features: screen-split
- evidence: verification.md finding 1 (C1) (specs)
- last seen: 2026-11-30T17:55:28Z

### L-038 - Measure host areas on the DHU before writing a rule on them: the strip-less visible area keeps a 12 px host margin, and the strips state is visible-inside-stable, not visible-smaller-than-surface.
- signal: `spec_deviation` · recurrence: 1 feature(s) · scope: `YoutubeScreen` · harmful: 0
- features: title-with-strips
- evidence: title-with-strips AC 5 (YoutubeScreen)
- last seen: 2026-11-30T21:11:58Z

### L-039 - Page state kept on window survives YouTube's SPA video changes: key it to the video id or do not let it decide a later video.
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `webview` · harmful: 0
- features: autoplay-setting
- evidence: PageScripts.kt:153 window.__ytaAn / AUTO-08 (webview)
- last seen: 2026-12-06T19:33:14Z

### L-040 - Hex flags from a cookie can exceed 32 bits: parse them as Long and test a value above 0x7fffffff.
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `rules` · harmful: 0
- features: autoplay-setting
- evidence: ScreenRules.kt prefWithAutoplay / AUTO-02 (rules)
- last seen: 2026-12-06T19:33:14Z

### L-041 - A walk for a CSS override must catch the state only the override creates (the page's own rule already off), not the moment both agree.
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `webview` · harmful: 0
- features: newtube-picks
- evidence: C8 (webview)
- last seen: 2026-12-06T20:29:35Z

### L-042 - Before writing an edge case into a spec, confirm the emulator can reach that state; ads do not show on the emulator.
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `webview` · harmful: 0
- features: newtube-picks
- evidence: spec Edge Cases (ad) (webview)
- last seen: 2026-12-06T20:29:35Z

### L-043 - Probe a YouTube player API on the emulator before specifying behavior built on it; setPlaybackQualityRange pins the top, it does not cap adaptively.
- signal: `spec_precision_gap` · recurrence: 1 feature(s) · scope: `webview` · harmful: 0
- features: newtube-picks
- evidence: P1 quality cap (webview)
- last seen: 2026-12-06T20:29:35Z

### L-044 - When a setting adds values the page itself can write back (YouTube quality changes after 5 s are saved), add a check that the player's own changes leave the saved value intact.
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `webview` · harmful: 0
- features: quality-4k
- evidence: PageScripts.kt:96-97 (webview)
- last seen: 2026-12-08T02:01:53Z

### L-045 - Before matching a page control by its text, list every element the selector reaches; a parent row can carry the same text as its options.
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `webview` · harmful: 0
- features: quality-pick
- evidence: PageScripts.kt:92-95 (webview)
- last seen: 2026-12-08T02:18:46Z

### L-046 - An animation that drives WebView.scrollBy must stop when canScrollVertically is false; the WebView's View scrollY is not clamped and keeps moving past the page ends
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `car-gestures` · harmful: 0
- features: smooth-scroll
- evidence: YoutubeScreen.kt flingStep (C15) (car-gestures)
- last seen: 2026-12-10T19:11:40Z

### L-047 - Take a gesture's direction from its recent motion, not from the sum of the whole drag or from one event
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `car-gestures` · harmful: 0
- features: smooth-scroll
- evidence: Gestures.kt pageFlingY (C13) (car-gestures)
- last seen: 2026-12-10T19:11:40Z

### L-048 - A rule that reacts to vertical movement must ignore a mostly sideways drag, not only a drag with zero vertical movement
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `car-gestures` · harmful: 0
- features: smooth-scroll
- evidence: Gestures.kt pageFlingY (C14) (car-gestures)
- last seen: 2026-12-10T19:11:40Z

### L-049 - Ending a gesture early must not drop an asynchronous page answer that the gesture's result still depends on
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `car-gestures` · harmful: 0
- features: smooth-scroll
- evidence: YoutubeScreen.kt onFling (finding 4) (car-gestures)
- last seen: 2026-12-10T19:11:40Z

### L-050 - A check about a page-specific case must exercise the rule that classifies that page, not feed the classified value in directly
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `car-gestures` · harmful: 0
- features: smooth-scroll
- evidence: SmoothScrollTest SS-02 (C3) (car-gestures)
- last seen: 2026-12-10T19:11:41Z

### L-051 - Test a sign rule in both directions so a rule keyed on an always-positive value cannot pass
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `car-gestures` · harmful: 0
- features: smooth-scroll
- evidence: SmoothScrollTest SS-01 turn (C13) (car-gestures)
- last seen: 2026-12-10T19:11:41Z

### L-052 - Page geometry read from JS must skip elements the app hides, whose rect reads as zero, and the rule that skips them belongs in Kotlin where tests reach
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `webview` · harmful: 0
- features: row-snap
- evidence: PageScripts.kt JS_ROWS (C15) (webview)
- last seen: 2026-12-10T19:31:49Z

### L-053 - A clamp to the page's ends must not turn a movement against its own direction
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `car-gestures` · harmful: 0
- features: row-snap
- evidence: Gestures.kt rowSnap (C16) (car-gestures)
- last seen: 2026-12-10T19:31:49Z

### L-054 - Test a nearest-value rule with a case where the nearest lies past the reference, not only before it
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `car-gestures` · harmful: 0
- features: row-snap
- evidence: RowSnapTest SNAP-04 (C6) (car-gestures)
- last seen: 2026-12-10T19:31:49Z

### L-055 - Do not assume a car host sends optional SurfaceCallback events (onFling): a real car sent none, so derive gestures from onScroll timing as a fallback and walk it with input motionevent pauses, not only even-speed swipes.
- signal: `spec_deviation` · recurrence: 1 feature(s) · scope: `car` · harmful: 0
- features: smooth-scroll
- evidence: spec.md decision Host sem onFling (car)
- last seen: 2026-12-11T02:21:20Z

### L-056 - A speed from event timestamps needs a minimum time window and a cap: projected touch arrives in bursts 1-2 ms apart.
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `car` · harmful: 0
- features: smooth-scroll
- evidence: Gestures.kt dragVelocity (car)
- last seen: 2026-12-11T02:21:20Z

### L-057 - Before flagging an install source as wrong, read how each supported installer (KingInstaller methods) records it, so a correct path is not warned.
- signal: `spec_precision_gap` · recurrence: 1 feature(s) · scope: `install` · harmful: 0
- features: install-shell
- evidence: verification.md finding 1 (install)
- last seen: 2026-12-11T14:08:02Z

### L-058 - A manifest test must strip XML comments, match whole tags and assert android:exported for components other apps start.
- signal: `weak_test` · recurrence: 1 feature(s) · scope: `manifest` · harmful: 0
- features: voice-lint
- evidence: verification.md C1 (manifest)
- last seen: 2026-12-11T14:08:02Z

## Quarantined (failed when applied - ignore)

A confirmed lesson that recurred alongside failure. Kept for the maintainer to review.

_none_
