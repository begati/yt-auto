# Screen Split verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at e75a12b
**Verifier**: independent sub-agent (author != verifier)

No behavior difference found in the code. The verdict is FAIL on two proofs that are looser than their criteria.
Base for the comparison: bac3c20 (parent of T1 6e25be0) against 40c7e4e (T9); e75a12b only adds docs.

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `run sizes` - the 8 files exist and `YoutubeScreen.kt` has at most 750 lines (`SCREEN SPLIT OK`) | no for AC 1, yes for AC 2. `test -f` passes on 8 empty files, or on files without the class, with the old fields still in the screen. Read at HEAD: each file holds its `internal class` with its views and state; none of `skipView`, `dragView`, `navView`, `endView`, `hintView`, `coverArt`, `sbSegments`, `speedListener`, `skipTotal`, `shownTurn` is left in `YoutubeScreen.kt` (745 lines) |
| C2 | `run unit` - `./gradlew testDebugUnitTest --rerun`, `BUILD SUCCESSFUL` | yes for "pass", no for "without changing a test". The proof does not see a changed test. Read: `git diff bac3c20..40c7e4e -- app/src/test` is empty. Rerun at HEAD: build and 144 JVM tests green |
| C3 | `run js` - `node --test app/src/test/js/page_start.test.mjs`, `ℹ fail 0` | yes for "pass"; same gap as C2 for "unchanged" (the JS test is under `app/src/test`, untouched) |
| C4 | walk - DHU 800x480 at 8c3f385: hint, double tap both sides, drag, end countdown to Início, turn card, SponsorBlock jump; after T9 (40c7e4e): double tap, drag, bar tap (`**Walked:**`) | yes - each panel was seen with its values, so a panel that is missing, empty or wrong fails it. T9 moved only pure rules (unit-tested) and `Geometry`, whose three users were walked again. Not walked: the countdown over the audio cover, the hint dismissed by a touch, the card hiding when the route ends, a surface rebuild. Those paths were read line by line against bac3c20 (see below), no difference |
| C5 | walk - "Só áudio" on, `geo fix` at 20 knots covers the video with art and title, 0 knots uncovers (`**Walked:**`) | yes - both sides of the hysteresis were driven. Not walked: the flag turned off while covered (`stopSpeed` -> `updateCover`), read as identical |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| C1 passes without the components being in their files: AC 1 asks for a class per component with its views and state, the proof only asks that the files exist | `tasks.md` `Run sizes`: `test -f .../$f.kt` per file. 8 empty files and the old `YoutubeScreen` under 750 lines would print `SCREEN SPLIT OK` | in `Run sizes`, require `grep -q "internal class $f(" $f.kt` per file, and `! grep -qE 'skipView or dragView or navView or endView or hintView or coverArt or sbSegments or speedListener' YoutubeScreen.kt` | a120f70 - `Run sizes` greps `internal class <name>(` in each file and fails if `YoutubeScreen.kt` still holds `skipView`, `dragView`, `navView`, `endView`, `hintView`, `coverArt`, `sbSegments` or `speedListener` |
| C2 and C3 do not prove "sem mudar um teste existente" (AC 3): a test edited to pass still prints `BUILD SUCCESSFUL` / `fail 0` | `Run unit` and `Run js` only run the suites; nothing compares `app/src/test` with the base | add to the C2 run `git diff --quiet bac3c20 HEAD -- app/src/test &&` before the Gradle call (or a lone proof that prints `TESTS UNCHANGED`) | a120f70 - `Run unit` and `Run js` start with `git diff --quiet bac3c20 HEAD -- app/src/test &&`, so a changed test fails C2 and C3 |

Probed without a finding (bac3c20 against 40c7e4e):
- Lifetime. `SpeedWatch` (`moving`, `lastFix`) and `SponsorSkip` (`id`, segments, skipped) are `val`s of the screen, created once like the old fields, not per surface. `SkipBubble.total/at` and `NavCard.shown` now reset on a surface rebuild. `shownTurn` was already nulled in `teardown`. `skipTotal/skipAt` were not, but a run of taps within 1 s across a rebuild cannot happen: the rebuild destroys the WebView whose `geometry` callback would show the bubble.
- Init order. `speed` (YoutubeScreen.kt:131) is declared before `init` (:172), which calls `listenSpeed`/`stopSpeed`. `sponsors` (:343) comes after `init`, but `init` never reaches `setTime`, as before with `sbId`.
- Pending runnables. `teardown` calls `skip?.release()` and `hint?.release()` (:605, :610) in place of `removeCallbacks(hideSkip/hideHint)`. `goHome`, `endDrag` and `wheelTick` are still removed. The runnables now capture their own view instead of reading a nulled field. After `release` none is left posted. A running fade only touches a detached view.
- Z-order and defaults. The `addView` order at :572-578 is the old one. Every panel's root starts `GONE`, and so does the nav badge.
- Null guards. `cover?.shown != true` and `cover?.shown == true` equal the old `cover?.visibility != / == View.VISIBLE` with `cover` null too. `touched()` -> `hint?.dismiss()` keeps the `!= VISIBLE` early return. `showSkip`'s `displaySize ?: return` moved to the caller (:674), still before `total` changes.
- Contexts. Panels are built from the Presentation's `context`. `seek_seconds` and `going_home` still come from `carContext`. `SpeedWatch(ctx)` and `ctx.mainExecutor` are the same `CarContext`.
- Call order. `startEnd`: `endCounting`, text, `placeEnd`, bar animation, fade in. `stopEnd`: cancel the bar, `GONE`, `placeEnd`. `placeEnd`: art first, then the panel's gravity. `updateCover`: visibility, title, art, then `placeEnd`. `showNav`: the badge lookup now runs before the drawing, with no side effect. All match the old code.
- SponsorBlock gate. `setTime` (:322) is the only caller of `sponsors.onTime`, as `skipSponsors` was. With the flag off nothing runs, as before. `SpeedWatch.stop` no longer calls `updateCover`, but both callers do: `stopSpeed` at :205, and `onDestroy` goes through `stopSpeed`.
- `parseGeometry`, a throwaway JVM test at HEAD (removed): `null`, `"null"` and `"\"oops\""` give null rects with 0 ms; `{"p":[1,2,3,4],"b":[0,5,100,6],"d":12.5,"t":3.25}` at density 2 from (10, 20) gives `[12,24,16,28]`, `[10,30,210,32]`, 12500 and 3250. `movingAfter`: 2.0 stays stopped, 2.01 moves, 0.5 stays moving, 0.49 stops. All passed; the unit count was 144 + 5.
- `View.dp` went from `private` to `internal` in Panels.kt. The only other `dp` is `RemoteBar`'s private member, so the panel code resolves to the same function.
- 004114c (`scripts/split_check.py`) pins the file-split proof to 6700ece. That is the previous feature's proof, and no app code changed.
