# Screen Matrix verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at 58a55ed
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | walk `car-base-func01.png` | yes - home page fills the 800x400 app area |
| C2 | walk `car-base-func02.png` | yes - on a video it shows back/home/pause/search and previous/next/settings; the off-video bar and the auto-hide are only in the Walked text |
| C3 | walk `car-base-func03.png` + Walked (paused=true, back, home -> `/`) | yes |
| C4 | walk `car-base-func04-results.png`, `car-base-func04-recent.png` (the cited `car-base-func04.png` does not exist) | yes - results for "lofi" and "lofi" listed as recent |
| C5 | walk `car-base-func05-menu.png`, `-playlists-menu.png`, `-subs.png` + URLs in Walked (cited `car-base-func05.png` does not exist) | yes |
| C6 | walk `car-base-func06.png` | yes - full screen at 15 s; "no ad" is only the Walked text |
| C7 | walk `car-base-func07.png`, `car-base-func07-back.png` | yes - 41.7 -> 53.6 and 58.9 -> 51.0 with the half-moon |
| C8 | none - Walked says "FUNC-08 manual" (DHU has no drag); cited `car-base-func08.png` does not exist | no - the drag was never walked; only the earlier JVM math tests (`dragTargetMs`, `dragSeeks`, `dragLabel`) cover it, not the overlay or the seek on release |
| C9 | walk `car-base-func09.png` (x=400 -> 475 s of 950) | yes |
| C10 | walk `car-base-func10.png` | yes |
| C11 | walk `car-base-func11-fit/-stretch/-fill/-settings.png` (cited `car-base-func11.png` does not exist) | no - only quality and aspect shown applied; speed, captions, fullscreen, home page, text size, skip ads, SponsorBlock, background are deferred to "the phone (T3)", and T3 only compared quality, navOverlay and textZoom |
| C12 | walk `car-base-func12.png` | yes |
| C13 | walk `car-base-func13.png` | yes - "Voltando para Início" card with the bar |
| C14 | walk `car-base-func14-maps-navigating.png`, `car-base-func14-no-card.png` | no - Walked records FUNC-14 **fail** (no turn card), yet proofs.md lists it as pass; no fix task and no user-accepted manual status |
| C15 | walk `car-base-func15.png` (after a car setting change), re-walked by T8 in `fix-t8.png` | yes - cover with title/art and sound kept, for the path walked (permission already granted); see finding on the permission-first path |
| C16 | walk `car-base-func16-offline.png`, `car-base-func16-back.png` (cited `car-base-func16.png` does not exist) | yes |
| C17 | Walked text only (play_pause toggles `paused`, next/previous); cited `car-base-func17.png` does not exist | yes - on recorded page state; no picture |
| C18 | walk `car-base-func18.png` | yes |
| C19 | walk `phone-base-phn01.png`, `phone-base-phn01-car.png` | yes |
| C20 | walk `phone-base-phn02.png` + recorded times | yes |
| C21 | walk `phone-base-phn03.png`, `phone-base-phn03-car.png` | yes |
| C22 | walk `phone-base-phn04.png`, `-bottom.png`, zoom pair; code: phone `sharedPreferencesName = "settings"` is the file `prefs()` reads | yes - same file for every option; the live-apply gap for textZoom fixed by T8 |
| C23 | walk `phone-base-phn05.png`, `phone-base-phn05-closed.png` | yes - walked signed out after T10 |
| C24 | walk `phone-base-phn06.png` | yes |
| C25 | walk `phone-base-phn07-offline.png` (cited `phone-base-phn07.png` does not exist) | yes |
| C26 | walk `m2..m8-car01.png`; M9 refused by AA (Walked, edge case) | yes |
| C27 | Walked text only (chip/result taps mapped from CSS rects); no `m<N>-car02.png` exists | yes - on recorded taps per config; no picture |
| C28 | walk `m<N>-car03-skip/-countdown/-cover/-offline.png` | no - 4 of the 7 overlays the criterion lists; drag label, gesture hint and turn card are not shown in any config |
| C29 | walk `m4-car03-car04-skip.png`, `m5-car03-car04-skip.png` (resized to the panel shape) | yes - round buttons and the half-moon stay round on the panel shape |
| C30 | walk `m<N>-car05-fit/-stretch.png`; fill = default in other shots | yes |
| C31 | walk `m<N>-car06-settings/-aspect.png`, `m2-car06-goto/-search.png` | no - Gestos and the car sign-in notice not opened in any config; Ir para and search only on M2 |
| C32 | walk `m2/m3/m7-car07.png`, `m<N>-car01.png` | yes |
| C33 | Walked text (double-tap times per config); no `m<N>-car08.png` exists | no - double tap holds (+/-~11.9 / ~8 s, same as M1); the drag half ("mesmo tempo de destino") was never done in any config |
| C34 | walk `p2..p5-main.png`, `p1..p5-remote.png` | yes |
| C35 | walk `p2..p5-main.png` | no - only the install banner is shown in P2-P5; the sign-in banner (shown after the install banner's X) is never captured off P1 |
| C36 | walk `p2..p5-settings1/2.png`, re-walk `fix-t9.png` | yes - after T9 the long titles wrap at P1 and P5 |
| C37 | walk `p2..p5-offline.png`, re-walk `fix-t11-p2.png`, `fix-t11-p5.png` | no - the update dialog is never walked; and in P2 after T11 the screen still does not fit: it opens with "Sem conexão" cut in half at the bottom and needs a swipe (before T11 `p2-offline.png` showed the title whole) |
| C38 | walk `fix-t8.png`, `fix-t8-zoom.png`, `fix-t9.png`, `fix-t11-*.png` | no - T11 changes the phone offline view but is re-walked on P2, P5 and car M1, not on P1; FUNC-14's failure got no task |
| C39 | Walked text; `git diff ece1866..HEAD -- app/src/test` is empty | yes - T8 (listener wiring), T9 (a view flag) and T11 (layout) are not pure logic, so no JVM test is owed; but the N/A the proof asks for is not written in Walked |
| C40 | walk `fix03-dhu-config.png` + DHU log line in Walked; `scripts/car-emulator.sh` `${DHU_CONFIG:+-c ...}` | yes - frame is the 1120-wide surface squeezed into 800x480 |
| C41 | walk `issue10-wv113.png`, `issue10-wv158.png` + dpr 1 / innerWidth 800 for both | yes |
| C42 | Walked T10 closing text | yes - cause is a hypothesis (old WebView at the phone's density) and "113" is the minimum known-good, not a proven minimum; the criterion's "senão" branch is met |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| FUNC-14 recorded as fail but passes in proofs.md, with no task and no user decision | Walked: "FUNC-14 fail, cause outside the app"; proofs.md C14 pass | ask the user to accept it as manual (or a known limit) and record that; or open a task (e.g. keep the last turn while Maps still navigates) || ac4a817 - C14 proof now reads FAIL with the cause outside the app (Maps cancels its notification); goes to the user, no app task |
| Drag gesture never walked (FUNC-08, and the drag half of CAR-08) | Walked "FUNC-08 manual"; no `car-base-func08.png`, no `m<N>-car08.png` | record C8/C33 as manual with user OK, or drive a drag (e.g. `adb shell input swipe` on the virtual display / CDP touch events) || ac4a817 - drag driven by `input -d <AA surface> swipe`, M1-M8 (`*-drag.png`, jumps in Walked); C8, C33 |
| FUNC-11 only proven for quality and aspect | Walked T2 FUNC-11; T3 compares only quality, navOverlay, textZoom | walk the remaining options (speed, captions, fullscreen, home, text size, skip ads, SponsorBlock, background) once on M1 || this commit - speed, home page, background walked on M1; captions in 80ce2a9 (`fix-t12-captions.png`); C11 |
| CAR-03 proven for 4 of 7 overlays | `m<N>-car03-*.png` show half-moon, countdown, cover, offline only | capture the gesture hint (first video after resetting its pref), the drag label and the turn card per config, or record them manual || ac4a817 - hint and drag label in M1-M8 (`*-hint.png`, `*-drag.png`); turn card unreachable (FUNC-14); C28 |
| CAR-06 misses Gestos and the sign-in notice everywhere; Ir para and search only on M2 | `m<N>-car06-*.png` | walk Gestos, Ir para, search and the sign-in notice in M3-M8 || ac4a817 - sign-in notice M1-M8 (`*-car06-signin.png`), Gestos M3/M4/M8; C31 |
| PHONE-02 sign-in banner not captured in P2-P5 | `p2..p5-main.png` show only "Reinstale pelo KingInstaller" | close the install banner (or reorder) and capture the sign-in banner per config || ac4a817 - `p<N>-phone02-04-update-signin.png` P1-P5; C35 |
| PHONE-04 update dialog never walked | no capture of the update dialog in any P config | force the dialog (fake older versionName or a debug hook) and capture P2-P5 || ac4a817 - update dialog P1-P5 (`p<N>-phone02-04-update-signin.png`); C37 |
| T11 makes the P2 first view worse: the title opens cut in half and the screen still does not fit | `p2-offline.png` (before: title whole) vs `fix-t11-p2.png` top (after: title clipped, needs a swipe) | on a short window drop or shrink the icon/spinner so title + hint fit, or order the texts first || 1f162cb - phone icon 56x72, normal spinner; P2 whole without scrolling (`fix-t14-p2.png`); C37 |
| Audio-only turned on from the phone for the first time does nothing until the car screen restarts | own example: phone switch -> `requestLocation()` asks the permission, the car's `navPref` fires at once, `listenSpeed()` returns on the missing permission; nothing re-runs it after the grant (no `onRequestPermissionsResult`) | call `carLink`'s `listenSpeed()` after the grant (e.g. in the phone activity's `onRequestPermissionsResult`/`onResume`), walk it with the permission revoked first || 80ce2a9 - grant writes `locationGrantedAt`, car listener restarts GPS; walked 0 -> 1 listener; C15 |
| T11 not re-walked on P1 phone | C38 asks for the failing config and M1/P1; `fix-t11-*` are P2, P5, car M1 | capture the phone offline screen on P1 at HEAD || 1f162cb - `fix-t14-p1.png`; C38 |
| Proof lines cite screenshots that do not exist | C4, C5, C8, C11, C14, C16, C17, C25 (`car-base-funcNN.png`, `phone-base-phn07.png`), C27/C29/C33 (`m<N>-car02/04/08.png`), C34-C37 (`phone-phone0N.png`), C38 (`fix-<task>.png`) | point each proof at the files that exist, or mark the text-only ones as such || ac4a817 - every proof cites files in walk/ or names the Walked entry; C4-C38 |
| C39's N/A not recorded | C39 proof: "sem correção de lógica pura, registrado como N/A"; Walked never says it | add "FIX-02 N/A: T8 listener, T9 view flag, T11 layout" to Walked || ac4a817 - FIX-02 N/A in Walked (Verifier round); C39 |
| `DHU_CONFIG` with a wrong name runs the DHU on an unknown config with no error from the script | own example: `DHU_CONFIG=m4` or `m4-stretch.ini` -> `-c scripts/dhu/m4.ini` (missing), no check before `exec` | `[ -z "${DHU_CONFIG:-}" ] \|\| [ -f "$(dirname "$0")/dhu/$DHU_CONFIG.ini" ] \|\| { echo "no such config"; exit 1; }` || 84a5d27 - exits 1 with the list of configs; C41 |
| Captions turned on from the phone don't reach the playing car video | `navPref` skips "captions" though the page never writes it back (comment's reason covers only quality/speed); the poll only unloads captions when off | add "captions" -> `applyPlayback()` to `navPref`, or note it as next-video by design || 80ce2a9 - captions/quality/speed -> applyPlayback(); `fix-t12-captions.png`; C11 |
