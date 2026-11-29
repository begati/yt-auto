# Screen Matrix Tasks

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-spec-driven` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Design**: none - no architectural decision; the walks follow the spec matrix and each fix is local
**Status**: In Progress
**Approved**: 2026-11-28 - user: "aprovado, pode seguir"
**Build**: `./gradlew assembleDebug testDebugUnitTest`

---

## Test Coverage Matrix

> Generated from codebase, project guidelines, and spec - confirm before Execute. Guidelines found: `CLAUDE.md` (prove every change on the car emulator), `PRODUCT.md` (7" central as the floor, 76 dp targets), existing JUnit 4 tests in `app/src/test/java/dev/begati/youtubeauto/`.

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Pure logic in `YoutubeCarAppService.kt` (`internal fun`: area, gestures, sizes) | unit | Each fixed rule has a test that fails without the fix | `app/src/test/java/dev/begati/youtubeauto/*Test.kt` | `./gradlew testDebugUnitTest` |
| Views, templates, WebView, layouts | none (walk) | Screenshot on the configuration that failed and on M1/P1 | `.specs/features/screen-matrix/walk/*.png` | car emulator + DHU |
| Scripts and DHU configs | none (walk) | DHU opens with the chosen config | `scripts/` | `DHU_CONFIG=<name> scripts/car-emulator.sh` |

## Gate Check Commands

> Generated from codebase - confirm before Execute.

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | Tasks with unit tests | `./gradlew testDebugUnitTest` |
| Full | Same as quick (no integration suite) | `./gradlew testDebugUnitTest` |
| Build | Every task | `./gradlew assembleDebug testDebugUnitTest` |

---

## Execution Plan

### Phase 1: Matrix setup

```
T1
```

### Phase 2: Functions on the base screens

```
T2 → T3
```

### Phase 3: Car and phone matrix

```
T4 → T5 → T6 → T7
```

### Phase 4: Fixes (appended as found)

```
T8 → T9 → T10 → T11 → T12 → T13 → T14
```

Each failure found in T2-T7 becomes a task T8, T9, ... here, written before it is fixed (FIX-01, approved in the spec). Each is one fix in one place, with a JVM test when the rule is pure logic (FIX-02), redoes the failing configuration and M1/P1, and commits alone. A fix that changes product behaviour beyond the defect is asked first.

---

## Task Breakdown

### T1: DHU configs in the repo and `DHU_CONFIG` in the emulator script

**What**: `scripts/dhu/m1..m9.ini` with the spec matrix, and `scripts/car-emulator.sh` passing `-c scripts/dhu/$DHU_CONFIG.ini` to the DHU when `DHU_CONFIG` is set
**Where**: `scripts/car-emulator.sh` (+ the `.ini` data files)
**Depends on**: None
**Reuses**: `~/Android/Sdk/extras/google/auto/config/default.ini` keys
**Requirement**: FIX-03

**Done when**:

- [x] `DHU_CONFIG=m4-stretch scripts/car-emulator.sh` opens the DHU stretched; screenshot `walk/fix03-dhu-config.png`
- [x] A config the DHU refuses is noted in `**Walked:**` with its message and left out of the matrix T2 (2026-11-28, M1 800x480@160, app area 800x400, debug build, signed in, pt-BR; driven by the DHU fifo, page state read over CDP on the car WebView, the one with screenY 0): FUNC-01 pass, home fills the area (`car-base-func01.png`). FUNC-02 pass, a tap shows back/home/search + Ir para/settings off a video and back/home/pause/search + previous/next/settings on one, hidden again after ~10 s (`car-base-func02.png`). FUNC-03 pass: pause -> `paused=true`, icon turns to play (`car-base-func03.png`); back from results -> previous page; home -> `https://m.youtube.com/`. FUNC-04 pass: "lofi" typed on the car keyboard opens `results?search_query=lofi` (`car-base-func04-results.png`), and the next search lists "lofi" as recent (`car-base-func04-recent.png`). FUNC-05 pass: Ir para lists Início/Inscrições/Histórico/Playlists (`car-base-func05-menu.png`, `car-base-func05-playlists-menu.png`) and opens `/`, `/feed/subscriptions`, `/feed/history`, `/feed/playlists`. FUNC-06 pass: a tap on a feed video plays it full screen at 15 s, no ad wait (`car-base-func06.png`). FUNC-07 pass: double tap right 41.7 -> 53.6 s with the half-moon "10 s" (`car-base-func07.png`), left 58.9 -> 51.0 s (`car-base-func07-back.png`). FUNC-08 manual: the DHU has no drag command (`swipe`/`drag` absent from its command set) and ydotool has no daemon or /dev/uinput access; the drag math is covered by the existing JVM tests (`dragTargetMs`, `dragSeeks`, `dragLabel`). FUNC-09 pass once YouTube's bar is visible: tap at x=400 of the 30..770 bar -> 475 s of 950 s (`car-base-func09.png`); a first try failed only because my tap had hidden the controls. FUNC-10 pass: next -> another video, previous -> back to 4qg0KnQU5Q4 at 5 s (`car-base-func10.png`). FUNC-11 pass for the car's settings: quality 480p -> player `large`; aspect fit/stretch/fill -> `object-fit` contain/fill/cover (`car-base-func11-fit.png`, `-stretch.png`, `-fill.png`); the car list holds Ir para, quality, speed, aspect, captions, on-screen navigation, gestures, more on phone (`car-base-func11-settings.png`); the other options live on the phone (T3). FUNC-12 pass (`car-base-func12.png`). FUNC-13 pass: autoplay off, seek to the end -> "Voltando para Início" card with the 5 s bar, then `/` (`car-base-func13.png`). FUNC-14 fail, cause outside the app: Maps 26.47.00 (AA 18.2.664614) navigating from the car posts its `category=navigation` notification (title empty, text "em direção a R. Plínio Figueiredo") while Maps, the phone app or the split view is in front, and cancels it within 3 s of YT Auto going full screen, while still navigating (`car-base-func14-maps-navigating.png`, `car-base-func14-no-card.png`); NavListener is bound and "Navegação na tela" is on, so there is nothing to read. Waze not installed on the emulator. FUNC-15 fail -> T8: "Só áudio com o carro em movimento" turned on from the phone (the only place it lives) while the car runs registers no GPS listener (no `10190/dev.begati.youtubeauto` registration in `dumpsys location`), so 20.6 m/s fixes (`adb emu geo fix <lon> <lat> 760 8 40`) leave the video up (`car-base-func15-bug-no-cover.png`); after a car setting change calls `listenSpeed()` the cover shows title + art + "Só áudio enquanto dirige..." and the audio keeps playing (`paused=false`) (`car-base-func15.png`). FUNC-16 pass: Wi-Fi and data off -> "Sem conexão. Tentando de novo..." (`car-base-func16-offline.png`), back on -> the page reloads by itself (`car-base-func16-back.png`). FUNC-17 pass: DHU `keycode media_play_pause` toggles `paused`, `media_next` opens the next video, `media_previous` returns. FUNC-18 pass: the dashboard media card shows title, channel and art (`car-base-func18.png`). T3 (P1 1080x2400@420, same session): PHN-01 pass, a tap on a phone feed video plays PvSVkQmvz-A in the car and the phone bar shows it (`phone-base-phn01.png`, `phone-base-phn01-car.png`). PHN-02 pass: bar pause -> car `paused=true`, play -> false, +10 s 22 -> 34, -10 s 34 -> 25, a tap mid-bar -> 325 s of 653, next -> 9hTg914I4k4 (`phone-base-phn02.png`). PHN-03 pass: `am start -a SEND` of `https://youtu.be/4qg0KnQU5Q4` to ShareActivity -> toast "Tocando no carro" and the car opens that video (`phone-base-phn03.png`, `phone-base-phn03-car.png`). PHN-04 pass for sharing: the phone shows quality 480p and on-screen navigation on, both set in the car (`phone-base-phn04.png`, `phone-base-phn04-bottom.png`); fail -> T8: text size 150% picked on the phone leaves the car page at 130% until a car setting changes (`phone-base-phn04-car-zoom-stale.png` vs `phone-base-phn04-car-zoom-after-car-change.png`), the same cause as FUNC-15; text size set back to 130%. Found for PHONE-03 already on P1 -> T9: the title "Só áudio com o carro em moviment..." is cut to one line (`phone-base-phn04.png`). PHN-05 manual: the account is signed in; signing out to see the banner would lose the session and signing back in needs the user's password. PHN-06 pass: the install banner "Reinstale pelo KingInstaller" with "Baixar KingInstaller" and X (`phone-base-phn06.png`). PHN-07 pass: Wi-Fi and data off, navigating -> "Sem conexão. Tentando de novo..." with spinner; back on -> History loads (`phone-base-phn07-offline.png`, `phone-base-phn07-back.png`). T4: M2 800x480@120 -> AA gives the app 800x420 at 120 dpi (the rail is 60 px), WebView CSS 1066x560 at dpr 0.75, so the page shows more content and stays legible (`m2-car07.png`). CAR-01 pass (`m2-car01.png`). CAR-02 pass: CSS rect of the 3rd chip mapped to the framebuffer (x0.75) and tapped -> "Jogos" selected. CAR-03 pass: half-moon + "10 s", countdown card, audio-only cover, offline screen all whole (`m2-car03-*.png`). CAR-04 N/A (square pixels). CAR-05 pass: contain/fill/cover (`m2-car05-fit.png`, `-stretch.png`; fill = earlier default). CAR-06 pass: settings, aspect choice, search with recent, Ir para -> Histórico (`m2-car06-*.png`). CAR-07 pass. CAR-08 pass: right 124.5 -> 136.4, left 138.0 -> 129.9. M3 800x480@100 -> AA moves its rail to the left edge (50 px) and gives the app 744x468 at 100 dpi, CSS 1190x748 at dpr 0.625; text is small but legible at 7" because the DHU says 100 dpi (`m3-car07.png`). CAR-01 pass (`m3-car01.png`). CAR-02 pass: 3rd chip at CSS 255,30 -> fb 209,25 -> "Podcasts" selected. CAR-03 pass (`m3-car03-*.png`). CAR-05 pass: contain/fill/cover. CAR-06 pass (`m3-car06-settings.png`, `m3-car06-aspect.png`). CAR-08 pass: right 124.5 -> 136.3, left 137.9 -> 129.8. Seen once, not reproduced: after the network stayed off for over 2 minutes (my script hung before turning it back on), the car stayed on "Sem conexão" for over a minute after the network came back, until a tap on Início (`m3-car03-offline-stuck.png`); 3 more off 8 s / on cycles all recovered by themselves, so no fix task. T5: with `pixelaspectratio` the DHU's `tap X Y` takes coordinates of the stretched window (1200 or 1702 wide), not of the 800/1280 framebuffer; I first misread a left double tap as a bug, then probed the page (`pointerdown` clientX) and mapped taps from that. Pictures are the framebuffer resized to the panel's shape (`-resize 1200x480!`, `1702x720!`) to judge them as the driver sees them. M4 800x480 pixelaspectratio 1.5 -> AA gives the app 1120x480 at 160 dpi, squeezed into the frame, rail on the left. CAR-01 pass (`m4-car01.png`). CAR-02 pass: probe taps land at the page x the mapping predicts (tap 1190 -> CSS 1110 of 1120), 3rd chip "Jogos" tapped and selected. CAR-03 pass (`m4-car03-*.png`). CAR-04 pass: on the panel shape the round strip buttons, the half-moon and the text keep their proportions (`m4-car03-car04-skip.png`). CAR-05 pass: contain shows the video at its own proportions with side bars on the panel, fill and cover (`m4-car05-*.png`). CAR-06 pass (`m4-car06-*.png`). CAR-08 pass: right 124.4 -> 136.3, left 137.9 -> 129.7. M5 1280x720 pixelaspectratio 1.33 -> app 1598x696 at 160 dpi; CAR-01..08 pass the same way (`m5-*.png`), 3rd chip "Podcasts" tapped and selected, skips 124.5 -> 136.2 and 137.8 -> 129.8. M6 1280x720 marginheight 220 -> the DHU draws a 1280x500 strip (2.56:1) and the app gets 1190x480; CAR-01..08 pass (`m6-*.png`, cropped to the strip), 3rd chip "Pedais de guitarras" tapped and selected, skips 124.5 -> 136.3 and 137.9 -> 129.8. In every config the audio-only cover kept the sound (`paused=false`) and the countdown went back to `/`. T10 measures (done before T6, on M1): WebView 158.0.8127.46 -> car page dpr 1, innerWidth 800 (`issue10-wv158.png`); `pm uninstall-system-updates com.google.android.webview` -> factory 113.0.5672.136 -> car page dpr 1, innerWidth 800, the same layout (`issue10-wv113.png`). Not reproduced on 113: the emulator image's factory WebView is already new enough. The reporter's photo shows the page laid out for a narrow CSS width (bottom bar and title ~2.5x), which fits a WebView taking the density of the phone's own display (420 dpi here, dpr 2.625) instead of the car's virtual display (160 dpi) for the Presentation; an Android 10 phone ships a much older factory WebView than 113, and updating it fixed the report. Side effect of the downgrade: Chromium dropped the newer profile, so the emulator's YouTube session is signed out (cookies without SAPISID); restored 158 with `adb install -r` of the pulled APK (`dumpsys webviewupdate`: 158.0.8127.46). Signing back in needs the user's password. PHN-05 then walked signed out: the install banner shows first; after its X the sign-in banner "Entre para ver suas inscrições no carro" with "Entrar" and X shows, and its X hides it (`phone-base-phn05.png`, `phone-base-phn05-closed.png`). T6 (signed out from here on, see T10): CAR-02 now taps the 2nd result of a "lofi" search (CSS rect -> tap) and checks the opened id. M7 1280x720@160 -> app 1190x700, dpr 1. CAR-01..08 pass (`m7-*.png`): result sF80I-TQiW0 tapped and opened; skips 124.6 -> 136.6 and 138.2 -> 130.4; contain/fill/cover; countdown -> `/`; cover keeps the sound; offline screen, then `/` loads when the network is back (the offline proof now goes through Início, `off.sh`, as a CDP navigation with the network down hangs the DevTools call). M8 1920x1080@240 -> app 1785x1050 at 240 dpi, CSS 1190x700, dpr 1.5; the DHU window is bounded to my 1920-wide screen, so its `tap` Y is scaled by 1080/1005 (probed). CAR-01..08 pass (`m8-*.png`, saved at 1280 wide): result rFZHOHl-L8A tapped and opened; skips 124.4 -> 136.3 and 138.0 -> 130.2; the half-moon first looked missing because the 1080p screenshot lands late, repeated double taps show it ("30 s"), next to SponsorBlock's "Patrocínio pulado" toast, both whole (`m8-car03-skip.png`). M9 2560x1440@320 refused by Android Auto itself, as the spec's edge case allows: gearhead logs "VideoCodecResolutionType 4 (4) is not allowed for the codec type 3 (3)" then "No working configuration", and the DHU exits ("Failed to read from transport"); DHU 2.0 offers only H.264, which AA caps at 1080p, so M9 leaves the matrix. DHU back on M1. T7 (phone signed out, KingInstaller banner forced back by editing `settings.xml` through run-as; a car video playing for the remote bar): rotation is ignored while Android Auto projects (`user_rotation`, `cmd window user-rotation lock 1` leave ROTATION_0), so P2 is the same shape through `wm size 2400x1080` at 420 dpi. P2: PHONE-01 pass, app bar, YouTube and remote bar whole and tappable (`p2-remote.png`), but with the banner open the page keeps only YouTube's header and chips (~90 dp) - reported to the user, not a criterion failure; PHONE-02 pass (`p2-main.png`); PHONE-03 pass, settings scroll to "Tamanho do texto" (`p2-settings1.png`, `p2-settings2.png`); PHONE-04 fail -> T11: the offline view (icon 88 dp + large spinner 76 dp + title + hint, ~245 dp) is taller than the ~249 dp under the banner minus the gesture bar, so the hint falls below the screen (`p2-offline.png`). P3 720x1280@240 (480 dp wide): PHONE-01..04 pass, even "Só áudio com o carro em movimento" fits on one line (`p3-*.png`). P4 480x854@160: PHONE-01..04 pass (`p4-*.png`). P5 1080x2400@420 font_scale 1.3: PHONE-01, 02 pass (`p5-main.png`, `p5-remote.png`); PHONE-03 fail -> T9: "Pular patrocínios (SponsorB..." and "Só áudio com o carro em m..." cut (`p5-settings2.png`); PHONE-04: the hint "Confira os dados móveis ou o Wi-Fi do celular" runs edge to edge with no margin -> T11 (`p5-offline.png`). Remote bar whole in P1-P5 (`p*-remote.png`). Restored: `wm size` 1080x2400, `wm density` 420, `font_scale` 1.0, rotation auto. T8 (M1, debug build with the fix): with the car screen on a video, the phone's switch off -> 0 app listeners on the gps provider, on -> 1 (`dumpsys location`), and 20.6 m/s fixes then show the cover with the sound playing (`fix-t8.png`); switched off while moving -> listeners 0 and the video is back. Text size 150% picked on the phone enlarges the car page at once ("A ROCKSTAR TÁ SUANDO FRIO" wraps to two lines), set back to 130% (`fix-t8-zoom.png`, before | after). T9: `isSingleLineTitle = false` on every phone preference. P1: "Só áudio com o carro em movimento" wraps to two lines; P5 (font 1.3): "Pular patrocínios (SponsorBlock)" and "Só áudio com o carro em movimento" wrap whole (`fix-t9.png`, P1 | P5); font scale back to 1.0. T10 closed: ISSUE10-01 pass on this image (113 and 158 give the same dpr 1 and 800 CSS px on M1). ISSUE10-02: the reporter's WebView is older than this image's factory 113, and Android refuses to install a WebView below the system version, so the cause cannot be reproduced here; the app already builds the car page from the virtual display's own context (Presentation on the car display, `container.dpi`), and the photo matches an old WebView laying out at the phone's density. No app-side fix can be proven without that WebView, so no fix task; minimum known-good WebView: 113.0.5672.136. Suggested to the user: a README troubleshooting line "update Android System WebView" for this symptom. T11: the offline view is a ScrollView (fillViewport) holding the column with 24 dp side and 16 dp vertical padding. P2 2400x1080 with the banner: icon and spinner first, a swipe up brings "Sem conexão. Tentando de novo..." and the hint whole (`fix-t11-p2.png`, before | after the swipe). P5 font 1.3: the hint wraps to two lines inside the margins (`fix-t11-p5.png`). Car M1: Wi-Fi and data off, a new search -> the same offline screen as before, centered; network back -> `/results` loads by itself (`fix-t11-car.png`). T12 (Verifier round): location revoked (`pm revoke`, which restarts the app), car screen open -> 0 app gps listeners; the phone's location prompt answered "Durante o uso do app" -> `locationGrantedAt` written and 1 listener at once. Captions turned on in the phone settings while the car plays 4qg0KnQU5Q4 -> player caption track `pt` and captions drawn over the car video (`fix-t12-captions.png`); turned back off. Verifier round (2026-11-28, after the FAIL): drag now walked - `adb shell input -d <display of com.google.android.projection.gearhead/ktb> swipe` reaches the app's surface like a finger (the DHU fifo has no drag), label mid-drag and the jump read over CDP: M1 29.1 -> 364.0, M2 29.4 -> 363.3, M3 29.3 -> 364.1, M4 29.2 -> 364.1, M5 29.1 -> 361.7, M6 29.4 -> 363.6, M7 29.1 -> 364.2, M8 29.1 -> 363.7 s, the same share of the width in each (`*-drag.png`). Gesture hint after resetting `gestureHints` to 0 and reconnecting, on the first video, whole in M1-M8 (`*-hint.png`). Car sign-in notice ("Entre pelo celular", opened by navigating the car page to accounts.google.com) whole in M1-M8 (`*-signin.png`). Gestos screen opened from the car settings (scrolled with the list's chevron) in M3, M4, M8 (`m3/m4/m8-car06-gestos.png`). Phone: update dialog (temporary build with versionName 0.1, not committed, real 1.6 reinstalled) and sign-in banner (after X on the install banner) whole in P1-P5 (`p<N>-phone02-04-update-signin.png`). FIX-02: N/A, none of T8/T9/T11/T12/T14 touches a pure-logic rule. FUNC-14 stays a FAIL whose cause is outside the app; no fix task, the user decides. FUNC-11 rest on M1: speed 1,5x in the car settings -> `playbackRate` 1.5, Normal -> 1; home page Histórico on the phone -> the car's home button opens `/feed/history` (`car-base-func11-home.png`), set back to Início; "Tocar com outro app na tela" on, Maps opened from the rail -> the car video keeps `paused=false` (`car-base-func11-background.png`); skip ads = FUNC-06 (no ad wait), SponsorBlock = "Patrocínio pulado" on M8 (`m8-car03-skip.png`), full screen = FUNC-06.
- [x] Gate check passes: `./gradlew assembleDebug testDebugUnitTest`

**Tests**: none
**Gate**: build
**Commit**: `feat(scripts): open the DHU with a config from scripts/dhu`

---

### T2: Walk every car function on M1

**What**: FUNC-01..18 on the DHU at 800x480@160, one screenshot each in `walk/car-base-funcNN.png`, result per criterion in `**Walked:**`
**Where**: `.specs/features/screen-matrix/walk/`
**Depends on**: None (runs after Phase 1)
**Reuses**: `/tmp/dhu.fifo` tap/screenshot, CDP on the debug WebView (memory dhu-testing)
**Requirement**: FUNC-01..FUNC-18

**Done when**:

- [x] Each FUNC criterion is pass, fail (becomes a Phase 4 task) or manual with reason
- [x] Gate check passes: `./gradlew assembleDebug testDebugUnitTest`

**Tests**: none
**Gate**: build
**Commit**: `docs: walk the car functions on the base screen`

---

### T3: Walk every phone function on P1

**What**: PHN-01..07 on the emulator at 1080x2400@420, screenshots `walk/phone-base-phnNN.png`
**Where**: `.specs/features/screen-matrix/walk/`
**Depends on**: T2
**Reuses**: `uiautomator dump` tap helper in `scripts/car-emulator.sh`
**Requirement**: PHN-01..PHN-07

**Done when**:

- [x] Each PHN criterion is pass, fail (Phase 4 task) or manual with reason
- [x] Gate check passes: `./gradlew assembleDebug testDebugUnitTest`

**Tests**: none
**Gate**: build
**Commit**: `docs: walk the phone functions on the base screen`

---

### T4: Walk the car on low dpi (M2, M3)

**What**: CAR-01..08 on 800x480@120 and @100, screenshots `walk/m<N>-carNN.png`
**Where**: `.specs/features/screen-matrix/walk/`
**Depends on**: None (runs after Phase 2)
**Reuses**: T1 configs
**Requirement**: CAR-01..CAR-08

**Done when**:

- [x] Each CAR criterion is pass or fail (Phase 4 task) per configuration
- [x] Gate check passes: `./gradlew assembleDebug testDebugUnitTest`

**Tests**: none
**Gate**: build
**Commit**: `docs: walk the car on low dpi screens`

---

### T5: Walk the car on stretched screens (M4, M5, M6)

**What**: CAR-01..08 on 800x480 `pixelaspectratio 1.5`, 1280x720 `pixelaspectratio 1.33` and 1280x720 `marginheight 220`
**Where**: `.specs/features/screen-matrix/walk/`
**Depends on**: T4
**Reuses**: T1 configs
**Requirement**: CAR-01..CAR-08

**Done when**:

- [x] Each CAR criterion is pass or fail (Phase 4 task) per configuration
- [x] Gate check passes: `./gradlew assembleDebug testDebugUnitTest`

**Tests**: none
**Gate**: build
**Commit**: `docs: walk the car on stretched screens`

---

### T6: Walk the car on HD screens (M7, M8, M9)

**What**: CAR-01..08 on 1280x720@160, 1920x1080@240 and 2560x1440@320
**Where**: `.specs/features/screen-matrix/walk/`
**Depends on**: T5
**Reuses**: T1 configs
**Requirement**: CAR-01..CAR-08

**Done when**:

- [x] Each CAR criterion is pass or fail (Phase 4 task) per configuration
- [x] DHU back on M1 at the end
- [x] Gate check passes: `./gradlew assembleDebug testDebugUnitTest`

**Tests**: none
**Gate**: build
**Commit**: `docs: walk the car on HD screens`

---

### T7: Walk the phone matrix (P2-P5)

**What**: PHONE-01..04 in landscape, 720x1280@240, 480x854@160 and `font_scale 1.3`, screenshots `walk/p<N>-phoneNN.png`
**Where**: `.specs/features/screen-matrix/walk/`
**Depends on**: T6
**Reuses**: `adb shell wm size`, `wm density`, `settings put system font_scale`
**Requirement**: PHONE-01..PHONE-04

**Done when**:

- [x] Each PHONE criterion is pass or fail (Phase 4 task) per configuration
- [x] `wm size reset`, `wm density reset` and `font_scale 1.0` restored
- [x] Gate check passes: `./gradlew assembleDebug testDebugUnitTest`

**Tests**: none
**Gate**: build
**Commit**: `docs: walk the phone on small, landscape and large-font screens`

---

### T8: Settings changed on the phone apply to the running car screen at once

**What**: the car screen's settings listener (`navPref`, which only handled `navOverlay`) also applies `textZoom` (WebView text zoom) and `audioWhileMoving` (`listenSpeed()` + cover) at once; quality and speed stay out because the page saves them itself
**Where**: `app/src/main/java/dev/begati/youtubeauto/YoutubeCarAppService.kt`
**Depends on**: None (runs after Phase 3)
**Reuses**: `navPref` listener pattern
**Requirement**: FIX-01 (FUNC-15, PHN-04)

**Done when**:

- [x] With the car screen running, turning the flag on in the phone settings registers the app on the gps provider (`dumpsys location`) and 20 m/s fixes show the cover; screenshot `walk/fix-t8.png`
- [x] Turning it off removes the registration and the cover
- [x] Text size 150% picked on the phone enlarges the car page at once; screenshot `walk/fix-t8-zoom.png`
- [x] Gate check passes: `./gradlew assembleDebug testDebugUnitTest`

**Tests**: none
**Gate**: build
**Commit**: `fix(car): apply settings changed on the phone at once`

---

### T9: Phone settings titles wrap instead of being cut

**What**: `isSingleLineTitle = false` on the phone's list and switch preferences, so "Só áudio com o carro em movimento" shows whole
**Where**: `app/src/main/java/dev/begati/youtubeauto/YoutubeCarAppService.kt` (`SettingsActivity.Prefs`)
**Depends on**: T8
**Reuses**: `android.preference.Preference.setSingleLineTitle` (API 26; minSdk 29)
**Requirement**: FIX-01 (PHONE-03)

**Done when**:

- [x] P1 settings show "Só áudio com o carro em movimento" whole, on two lines; screenshot `walk/fix-t9.png`
- [x] Gate check passes: `./gradlew assembleDebug testDebugUnitTest`

**Tests**: none
**Gate**: build
**Commit**: `fix(phone): wrap long settings titles`

---

### T10: Reproduce issue #10 on the factory WebView and find the cause

**What**: on the emulator, revert Android System WebView to the image's factory 113 (`pm uninstall-updates`), measure the car page (`devicePixelRatio`, `innerWidth`, screenshot) against 158 on the same DHU config, find the cause, then reinstall 158 from the pulled APK
**Where**: `.specs/features/screen-matrix/walk/` (a fix, if any, becomes its own task)
**Depends on**: T9
**Reuses**: `$S/webview158/base.apk` pulled from the emulator
**Requirement**: ISSUE10-01, ISSUE10-02

**Done when**:

- [x] Screenshots `walk/issue10-wv113.png` and `walk/issue10-wv158.png` with dpr and CSS width for each in `**Walked:**`
- [x] Cause recorded; WebView back on 158 (`dumpsys webviewupdate`)
- [x] Gate check passes: `./gradlew assembleDebug testDebugUnitTest`

**Tests**: none
**Gate**: build
**Commit**: `docs: reproduce issue 10 on the factory webview`

---

### T11: Phone offline screen fits short and narrow windows

**What**: the offline view scrolls when its content is taller than the window (ScrollView with `fillViewport`, content still centered when it fits), and its texts get side padding and wrap
**Where**: `app/src/main/java/dev/begati/youtubeauto/YoutubeCarAppService.kt` (`offlineView`)
**Depends on**: T10
**Reuses**: `offlineView`
**Requirement**: FIX-01 (PHONE-04)

**Done when**:

- [x] P2 (2400x1080) with the KingInstaller banner: title and hint visible or reachable by scroll; screenshot `walk/fix-t11-p2.png`
- [x] P5 (font 1.3): the hint wraps inside side margins; screenshot `walk/fix-t11-p5.png`
- [x] Car offline (M1) unchanged; screenshot `walk/fix-t11-car.png`
- [x] Gate check passes: `./gradlew assembleDebug testDebugUnitTest`

**Tests**: none
**Gate**: build
**Commit**: `fix(phone): keep the offline screen whole on short windows`

---

### T12: Phone-side grant and playback options reach the running car screen

**What**: the car screen's settings listener also applies `captions`, `quality` and `speed` (`applyPlayback()`), and a location grant from the phone (LoginActivity, SettingsActivity) writes `locationGrantedAt`, which the listener answers with `listenSpeed()` (Verifier findings on T8)
**Where**: `app/src/main/java/dev/begati/youtubeauto/YoutubeCarAppService.kt`
**Depends on**: T11
**Reuses**: `navPref`, `applyPlayback()`, `listenSpeed()`
**Requirement**: FIX-01 (FUNC-15, PHN-04)

**Done when**:

- [x] Location revoked, car screen open: 0 gps listeners; grant from the phone -> 1 at once
- [x] Captions turned on in the phone settings show on the car video already playing (`walk/fix-t12-captions.png`)
- [x] Gate check passes: `./gradlew assembleDebug testDebugUnitTest`

**Tests**: none
**Gate**: build
**Commit**: `fix(car): apply the phone's location grant and playback options at once`

---

### T13: `DHU_CONFIG` with an unknown name stops with the list of configs

**What**: `scripts/car-emulator.sh` exits 1 with the available names when `scripts/dhu/$DHU_CONFIG.ini` is missing (Verifier finding)
**Where**: `scripts/car-emulator.sh`
**Depends on**: T12
**Reuses**: none
**Requirement**: FIX-03

**Done when**:

- [x] `DHU_CONFIG=nope scripts/car-emulator.sh` prints "No DHU config nope; pick one of: m1-base ..." and exits 1
- [x] Gate check passes: `./gradlew assembleDebug testDebugUnitTest`

**Tests**: none
**Gate**: build
**Commit**: `fix(scripts): stop on an unknown DHU config`

---

### T14: Phone offline screen fits a landscape window without scrolling

**What**: on the phone the offline icon is 56x72 dp and the spinner the normal 48 dp one, with 8 dp vertical padding, so the column fits P2 under the banner; the car keeps its 72x88 icon and no spinner (Verifier finding: after T11 the P2 first view cut the title)
**Where**: `app/src/main/java/dev/begati/youtubeauto/YoutubeCarAppService.kt` (`offlineView`)
**Depends on**: T13
**Reuses**: `offlineView`
**Requirement**: FIX-01 (PHONE-04)

**Done when**:

- [x] P2 with the banner: icon, spinner, title and hint whole without scrolling (`walk/fix-t14-p2.png`); P1 centered (`walk/fix-t14-p1.png`)
- [x] Gate check passes: `./gradlew assembleDebug testDebugUnitTest`

**Tests**: none
**Gate**: build
**Commit**: `fix(phone): fit the offline screen in landscape without scrolling`

---

## Checks

**C1** - WHEN o motorista abre o YT Auto na grade de apps THEN o app SHALL mostrar a página inicial configurada preenchendo a área do app (FUNC-01, AC 1)
Proof: walk - M1: `walk/car-base-func01.png`

**C2** - WHEN o motorista toca na página THEN o app SHALL mostrar a barra superior (voltar, início, tocar/pausar, busca) e a lateral (Ir para, configurações; num vídeo, anterior/próximo/configurações) e escondê-las sozinho depois (FUNC-02, AC 2)
Proof: walk - M1: `walk/car-base-func02.png` (strips), `walk/car-base-func02-hint.png` (gesture hint on the first video)

**C3** - WHEN o motorista usa cada botão da barra superior THEN o app SHALL voltar uma página, ir à página inicial, alternar tocar/pausar e abrir a busca, respectivamente (FUNC-03, AC 3)
Proof: walk - M1: `walk/car-base-func03.png`; back/home/pause results (CDP `location`, `paused`) in `**Walked:**` T2

**C4** - WHEN o motorista pesquisa pelo teclado do carro THEN o app SHALL abrir os resultados do YouTube e guardar o termo nas buscas recentes mostradas na próxima busca (FUNC-04, AC 4)
Proof: walk - M1: `walk/car-base-func04-results.png`, `walk/car-base-func04-recent.png`

**C5** - WHEN o motorista escolhe Início, Inscrições, Histórico ou Playlists em "Ir para" THEN o app SHALL abrir a página correspondente (FUNC-05, AC 5)
Proof: walk - M1: `walk/car-base-func05-menu.png`, `walk/car-base-func05-subs.png`, `walk/car-base-func05-playlists-menu.png`; the four URLs in `**Walked:**` T2

**C6** - WHEN o motorista abre um vídeo THEN o app SHALL tocar em tela cheia, sem anúncio antes do vídeo (FUNC-06, AC 6)
Proof: walk - M1: `walk/car-base-func06.png`

**C7** - WHEN o motorista toca duas vezes na metade direita ou esquerda do vídeo THEN o app SHALL avançar ou voltar 10 s e mostrar a meia-lua com os segundos (FUNC-07, AC 7)
Proof: walk - M1: `walk/car-base-func07.png`, `walk/car-base-func07-back.png`

**C8** - WHEN o motorista arrasta para o lado sobre o vídeo e solta THEN o app SHALL mostrar o tempo de destino durante o arraste e pular para ele ao soltar (FUNC-08, AC 8)
Proof: walk - M1: `walk/car-base-func08-drag.png` (drag label mid-drag, swipe injected on the AA surface display); 29.1 -> 364.0 s in `**Walked:**` (Verifier round)

**C9** - WHEN o motorista toca na barra de progresso do YouTube THEN o app SHALL ir àquele ponto do vídeo (FUNC-09, AC 9)
Proof: walk - M1: `walk/car-base-func09.png`

**C10** - WHEN o motorista usa anterior e próximo na lateral THEN o app SHALL ir ao vídeo anterior (ou ao início do atual) e ao próximo (FUNC-10, AC 10)
Proof: walk - M1: `walk/car-base-func10.png`

**C11** - WHEN o motorista muda cada opção das configurações do carro (qualidade, velocidade, proporção, legendas, tela cheia, página inicial, tamanho do texto, pular anúncios, SponsorBlock, só áudio em movimento, navegação na tela, segundo plano) THEN o app SHALL salvar a opção e aplicá-la ao vídeo ou à página (FUNC-11, AC 11)
Proof: walk - M1: `walk/car-base-func11-settings.png`, `-fit.png`, `-fill.png`, `-stretch.png` (quality, aspect); `walk/fix-t12-captions.png` (captions); `walk/car-base-func11-home.png` (home page Histórico), `walk/car-base-func11-background.png` (Maps in front, video playing); speed, skip ads, SponsorBlock, full screen in `**Walked:**`

**C12** - WHEN o motorista abre Gestos nas configurações THEN o app SHALL listar os três gestos com texto (FUNC-12, AC 12)
Proof: walk - M1: `walk/car-base-func12.png`

**C13** - WHEN um vídeo termina sem próximo THEN o app SHALL mostrar a contagem de 5 s e voltar à página inicial (FUNC-13, AC 13)
Proof: walk - M1: `walk/car-base-func13.png`

**C14** - WHILE o Google Maps navega no emulador com a navegação na tela ligada, the app SHALL mostrar a próxima curva no canto superior esquerdo sobre o vídeo (FUNC-14, AC 14)
Proof: walk - M1: `walk/car-base-func14-maps-navigating.png`, `walk/car-base-func14-no-card.png`; recorded as FAIL with the cause outside the app (Maps cancels its notification), left to the user

**C15** - WHILE o GPS simulado indica movimento acima de 2 m/s com "só áudio em movimento" ligado, the app SHALL cobrir o vídeo com o aviso de só áudio e continuar o som (FUNC-15, AC 15)
Proof: walk - M1: `walk/car-base-func15.png`, `walk/fix-t8.png`

**C16** - IF a rede cai THEN o app SHALL mostrar a tela offline no carro e recarregar a página quando a rede volta (FUNC-16, AC 16)
Proof: walk - M1: `walk/car-base-func16-offline.png`, `walk/car-base-func16-back.png`

**C17** - WHEN o motorista usa tocar/pausar, próximo e anterior pelas teclas de mídia do DHU THEN o app SHALL agir no vídeo (FUNC-17, AC 17)
Proof: walk - M1: DHU `keycode media_play_pause/next/previous`, results (CDP `paused`, `location`) in `**Walked:**` T2 (no picture: the state is the player's)

**C18** - WHEN o vídeo toca THEN o card "tocando agora" do Android Auto SHALL mostrar título, canal e capa (FUNC-18, AC 18)
Proof: walk - M1: `walk/car-base-func18.png`

**C19** - WHEN o usuário toca num vídeo no celular THEN o vídeo SHALL tocar no carro (PHN-01, AC 1)
Proof: walk - P1: `walk/phone-base-phn01.png`, `walk/phone-base-phn01-car.png`

**C20** - WHEN o usuário usa tocar/pausar, próximo, barra de progresso e voltar/avançar 10 s na barra do celular THEN o vídeo no carro SHALL responder (PHN-02, AC 2)
Proof: walk - P1: `walk/phone-base-phn02.png`

**C21** - WHEN o usuário compartilha um link do YouTube com o YT Auto THEN o vídeo SHALL tocar no carro (PHN-03, AC 3)
Proof: walk - P1: `walk/phone-base-phn03.png`, `walk/phone-base-phn03-car.png`

**C22** - WHEN o usuário abre as configurações no celular THEN cada opção SHALL ser alterável e a mesma no carro (PHN-04, AC 4)
Proof: walk - P1: `walk/phone-base-phn04.png`, `walk/phone-base-phn04-bottom.png`, `walk/fix-t8-zoom.png`, `walk/fix-t12-captions.png`

**C23** - WHILE o app está deslogado, the celular SHALL mostrar o aviso de login no topo, e o X SHALL fechá-lo (PHN-05, AC 5)
Proof: walk - P1: `walk/phone-base-phn05.png`, `walk/phone-base-phn05-closed.png`

**C24** - WHILE o APK foi instalado sem KingInstaller, the celular SHALL mostrar o aviso de instalação com a ação para o KingInstaller (PHN-06, AC 6)
Proof: walk - P1: `walk/phone-base-phn06.png`

**C25** - IF a rede cai THEN o celular SHALL mostrar a tela offline (PHN-07, AC 7)
Proof: walk - P1: `walk/phone-base-phn07-offline.png`, `walk/phone-base-phn07-back.png`

**C26** - WHEN o app abre THEN a página SHALL ocupar toda a área do app, sem faixa preta nem conteúdo atrás das barras fixas do Android Auto (CAR-01, AC 1)
Proof: walk - M2-M8: `walk/m<N>-car01.png` (N = 2..8); M9 refused by Android Auto (`**Walked:**` T6)

**C27** - WHEN o motorista toca num item da página (vídeo, aba, botão do YouTube) THEN o item tocado SHALL ser o que está sob o dedo (CAR-02, AC 2)
Proof: walk - M2-M8: tapped element vs opened one (chip text or video id) per config in `**Walked:**` T4-T6 (no picture: the proof is the selected element read over CDP)

**C28** - The sobreposições desenhadas pelo app (meia-lua do toque duplo, rótulo do arraste, dica de gestos, card de curva, contagem do fim, aviso de só áudio, tela offline) SHALL aparecer inteiras dentro da área do app, com texto sem corte (CAR-03, AC 3)
Proof: walk - M2-M8: `walk/m<N>-car03-skip.png` (or `-car03-car04-skip.png`), `-car03-drag.png`, `-car03-hint.png`, `-car03-countdown.png`, `-car03-cover.png`, `-car03-offline.png`; the turn card cannot be reached (FUNC-14)

**C29** - WHERE a configuração tem `pixelaspectratio`, the meia-lua e os ícones desenhados pelo app SHALL aparecer sem deformação na janela do DHU (círculo continua círculo) (CAR-04, AC 4)
Proof: walk - M4, M5: `walk/m4-car03-car04-skip.png`, `walk/m5-car03-car04-skip.png` (resized to the panel shape)

**C30** - WHEN a proporção é ajustar, preencher ou esticar THEN o vídeo SHALL mostrar o quadro inteiro com barras, cobrir a área cortando as bordas, ou cobrir a área deformando, respectivamente (CAR-05, AC 5)
Proof: walk - M2-M8: `walk/m<N>-car05-fit.png`, `walk/m<N>-car05-stretch.png`; `object-fit` per mode in `**Walked:**`

**C31** - WHEN o motorista abre configurações, uma escolha, Ir para, Gestos, busca e o aviso de login THEN cada tela SHALL abrir e cada item SHALL responder ao toque (CAR-06, AC 6)
Proof: walk - M2-M8: `walk/m<N>-car06-settings.png`, `-car06-aspect.png`, `-car06-signin.png`; Gestos at the extremes `walk/m3-car06-gestos.png`, `walk/m4-car06-gestos.png`, `walk/m8-car06-gestos.png`; search and Ir para `walk/m2-car06-search.png`, `walk/m2-car06-goto.png`

**C32** - The texto da página do YouTube no tamanho padrão (130%) SHALL caber sem sobrepor elementos nem cortar títulos no meio da linha (CAR-07, AC 7)
Proof: walk - M2-M8: `walk/m<N>-car01.png` and `walk/m2-car07.png`, `walk/m3-car07.png`

**C33** - WHEN o motorista faz toque duplo e arraste sobre o vídeo THEN os gestos SHALL pular os mesmos 10 s e o mesmo tempo de destino proporcional à largura que em M1 (CAR-08, AC 8)
Proof: walk - M2-M8: double-tap seconds per config in `**Walked:**` T4-T6; drag `walk/m<N>-car03-drag.png` with the jump per config in `**Walked:**` (Verifier round)

**C34** - The tela principal SHALL mostrar a barra do app, o YouTube e a barra de controle remoto com todos os botões inteiros e tocáveis (PHONE-01, AC 1)
Proof: walk - P2-P5: `walk/p<N>-main.png`, `walk/p<N>-remote.png`

**C35** - The avisos de login e de instalação SHALL mostrar o texto inteiro e os botões sem corte (PHONE-02, AC 2)
Proof: walk - P2-P5: `walk/p<N>-main.png` (install banner), `walk/p<N>-phone02-04-update-signin.png` (sign-in banner)

**C36** - The tela de configurações SHALL rolar até a última opção, com título e resumo de cada opção sem corte (PHONE-03, AC 3)
Proof: walk - P2-P5: `walk/p<N>-settings1.png`, `walk/p<N>-settings2.png`, `walk/fix-t9.png`

**C37** - The tela offline e o diálogo de atualização SHALL caber na tela com os botões visíveis (PHONE-04, AC 4)
Proof: walk - P2-P5: `walk/p<N>-offline.png`, `walk/fix-t14-p2.png`, `walk/fix-t14-p1.png`, `walk/fix-t11-p5.png`, update dialog `walk/p<N>-phone02-04-update-signin.png`

**C38** - WHEN um critério FUNC, PHN, CAR ou PHONE falha numa configuração THEN o defeito SHALL ganhar uma task própria com a correção e o mesmo critério SHALL passar naquela configuração e em M1/P1 depois dela (FIX-01, AC 1)
Proof: walk - T8 `walk/fix-t8.png`, `walk/fix-t8-zoom.png`; T9 `walk/fix-t9.png`; T11/T14 `walk/fix-t11-p5.png`, `walk/fix-t14-p2.png`, `walk/fix-t14-p1.png`, `walk/fix-t11-car.png`; T12 `walk/fix-t12-captions.png`

**C39** - WHERE a correção muda uma regra de lógica pura (cálculo de tamanho, área, gesto) the correção SHALL vir com um teste JVM que falha sem ela (FIX-02, AC 2)
Proof: walk - N/A: no fix changed a pure-logic rule (listener wiring, a view flag, a layout), recorded in `**Walked:**` (Verifier round); `./gradlew testDebugUnitTest` green at HEAD

**C40** - WHEN `DHU_CONFIG=<nome>` é passado a `scripts/car-emulator.sh` THEN o DHU SHALL abrir com `scripts/dhu/<nome>.ini` (FIX-03, AC 3)
Proof: walk - `DHU_CONFIG=m4-stretch scripts/car-emulator.sh` abre o DHU com pixels esticados (`walk/fix03-dhu-config.png`)

**C41** - WHILE o celular usa o WebView de fábrica da imagem do emulador (113) THEN a página do carro SHALL ter o mesmo `devicePixelRatio` e a mesma largura CSS que com o WebView atualizado (158) na mesma configuração do DHU (ISSUE10-01, AC 1)
Proof: walk - WebView 113 vs 158 no DHU M1: `walk/issue10-wv113.png`, `walk/issue10-wv158.png`, dpr e innerWidth no `**Walked:**`

**C42** - IF a causa estiver no WebView antigo e o app puder compensar com uma mudança local THEN o app SHALL compensar e a correção SHALL ganhar sua própria task; senão o relatório SHALL registrar a causa e a versão mínima do WebView (ISSUE10-02, AC 2)
Proof: walk - causa registrada no `**Walked:**` de T10, com a task de correção ou a versão mínima

---

## Handoff

**Settled mid-build:** 2026-11-28, user: "adicione essa issue também nos testes, eu fechei, mas é bom conferir o que pode estar causando isso https://github.com/begati/yt-auto/issues/10" (issue #10 "Zoom muito alto": after a phone reset the car page is hugely zoomed even at 100% text size; the reporter fixed it by updating Android System WebView) -> spec ISSUE10-01, task T10.
**Dispatched:** Verifier at HEAD b966b56 (diff ece1866..b966b56); no screens sub-agent (no capture)
**Walked:** T1 (2026-11-28): `DHU_CONFIG=m4-stretch scripts/car-emulator.sh --install` loads the file (DHU log: "Loaded configuration from 'scripts/dhu/m4-stretch.ini'"); Android Auto then gives the app a 1120x480 surface at 160 dpi (`dumpsys display`, display "youtube") and squeezes it into the 800x480 frame, so the framebuffer screenshot is narrow and the 1.5x panel shows it round (`walk/fix03-dhu-config.png`). No config refused yet; m3-dpi100 is tried in T4. YouTube is signed in on the emulator (personal chips on the home page). Baseline: 126 JVM tests.

---

## Phase Execution Map

```
Phase 1 → Phase 2 → Phase 3 → Phase 4

Phase 1:  T1
Phase 2:  T2 ------→ T3
Phase 3:  T4 ------→ T5 ------→ T6 ------→ T7
Phase 4:  T8 → T9 → T10 → T11 → T12 → T13 → T14
```
