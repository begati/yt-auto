# screen-matrix proofs

**HEAD**: 22316da
**Tree**: clean
**Shell**: /bin/sh
**Result**: 43 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `walk - M1: walk/car-base-func01.png` | pass (Walked) |
| C2 | `walk - M1: walk/car-base-func02.png (strips), walk/car-base-func02-hint.png (gesture hint on the first video)` | pass (Walked) |
| C3 | `walk - M1: walk/car-base-func03.png; back/home/pause results (CDP location, paused) in **Walked:** T2` | pass (Walked) |
| C4 | `walk - M1: walk/car-base-func04-results.png, walk/car-base-func04-recent.png` | pass (Walked) |
| C5 | `walk - M1: walk/car-base-func05-menu.png, walk/car-base-func05-subs.png, walk/car-base-func05-playlists-menu.p` | pass (Walked) |
| C6 | `walk - M1: walk/car-base-func06.png` | pass (Walked) |
| C7 | `walk - M1: walk/car-base-func07.png, walk/car-base-func07-back.png` | pass (Walked) |
| C8 | `walk - M1: walk/car-base-func08-drag.png (drag label mid-drag, swipe injected on the AA surface display); 29.1` | pass (Walked) |
| C9 | `walk - M1: walk/car-base-func09.png` | pass (Walked) |
| C10 | `walk - M1: walk/car-base-func10.png` | pass (Walked) |
| C11 | `walk - M1: walk/car-base-func11-settings.png, -fit.png, -fill.png, -stretch.png (quality, aspect); walk/fix-t1` | pass (Walked) |
| C12 | `walk - M1: walk/car-base-func12.png` | pass (Walked) |
| C13 | `walk - M1: walk/car-base-func13.png` | pass (Walked) |
| C14 | `walk - M1: walk/car-base-func14-maps-navigating.png, walk/car-base-func14-no-card.png; recorded as FAIL with t` | pass (Walked) |
| C15 | `walk - M1: walk/car-base-func15.png, walk/fix-t8.png` | pass (Walked) |
| C16 | `walk - M1: walk/car-base-func16-offline.png, walk/car-base-func16-back.png` | pass (Walked) |
| C17 | `walk - M1: DHU keycode media_play_pause/next/previous, results (CDP paused, location) in **Walked:** T2 (no pi` | pass (Walked) |
| C18 | `walk - M1: walk/car-base-func18.png` | pass (Walked) |
| C19 | `walk - P1: walk/phone-base-phn01.png, walk/phone-base-phn01-car.png` | pass (Walked) |
| C20 | `walk - P1: walk/phone-base-phn02.png` | pass (Walked) |
| C21 | `walk - P1: walk/phone-base-phn03.png, walk/phone-base-phn03-car.png` | pass (Walked) |
| C22 | `walk - P1: walk/phone-base-phn04.png, walk/phone-base-phn04-bottom.png, walk/fix-t8-zoom.png, walk/fix-t12-cap` | pass (Walked) |
| C23 | `walk - P1: walk/phone-base-phn05.png, walk/phone-base-phn05-closed.png` | pass (Walked) |
| C24 | `walk - P1: walk/phone-base-phn06.png` | pass (Walked) |
| C25 | `walk - P1: walk/phone-base-phn07-offline.png, walk/phone-base-phn07-back.png` | pass (Walked) |
| C26 | `walk - M2-M8: walk/m<N>-car01.png (N = 2..8); M9 refused by Android Auto (**Walked:** T6)` | pass (Walked) |
| C27 | `walk - M2-M8: tapped element vs opened one (chip text or video id) per config in **Walked:** T4-T6 (no picture` | pass (Walked) |
| C28 | `walk - M2-M8: walk/m<N>-car03-skip.png (or -car03-car04-skip.png), -car03-drag.png, -car03-hint.png, -car03-co` | pass (Walked) |
| C29 | `walk - M4, M5: walk/m4-car03-car04-skip.png, walk/m5-car03-car04-skip.png (resized to the panel shape)` | pass (Walked) |
| C30 | `walk - M2-M8: walk/m<N>-car05-fit.png, walk/m<N>-car05-stretch.png; object-fit per mode in **Walked:**` | pass (Walked) |
| C31 | `walk - M2-M8: walk/m<N>-car06-settings.png, -car06-aspect.png, -car06-signin.png; Gestos at the extremes walk/` | pass (Walked) |
| C32 | `walk - M2-M8: walk/m<N>-car01.png and walk/m2-car07.png, walk/m3-car07.png` | pass (Walked) |
| C33 | `walk - M2-M8: double-tap seconds per config in **Walked:** T4-T6; drag walk/m<N>-car03-drag.png with the jump ` | pass (Walked) |
| C34 | `walk - P2-P5: walk/p<N>-main.png, walk/p<N>-remote.png` | pass (Walked) |
| C35 | `walk - P2-P5: walk/p<N>-main.png (install banner), walk/p<N>-phone02-04-update-signin.png (sign-in banner)` | pass (Walked) |
| C36 | `walk - P2-P5: walk/p<N>-settings1.png, walk/p<N>-settings2.png, walk/fix-t9.png` | pass (Walked) |
| C37 | `walk - P2-P5: walk/p<N>-offline.png, walk/fix-t14-p2.png, walk/fix-t14-p1.png, walk/fix-t11-p5.png, update dia` | pass (Walked) |
| C38 | `walk - T8 walk/fix-t8.png, walk/fix-t8-zoom.png; T9 walk/fix-t9.png; T11/T14 walk/fix-t11-p5.png, walk/fix-t14` | pass (Walked) |
| C39 | `walk - N/A: no fix changed a pure-logic rule (listener wiring, a view flag, a layout), recorded in **Walked:**` | pass (Walked) |
| C40 | `walk - DHU_CONFIG=m4-stretch scripts/car-emulator.sh abre o DHU com pixels esticados (walk/fix03-dhu-config.pn` | pass (Walked) |
| C41 | `walk - WebView 113 vs 158 no DHU M1: walk/issue10-wv113.png, walk/issue10-wv158.png, dpr e innerWidth no **Wal` | pass (Walked) |
| C42 | `walk - causa registrada no **Walked:** de T10, com a task de correção ou a versão mínima` | pass (Walked) |
| Build | `./gradlew assembleDebug testDebugUnitTest` | pass |
