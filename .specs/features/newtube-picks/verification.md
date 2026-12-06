# NewTube Picks verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at 75a2fc8
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | walk - `DHU_CONFIG=xav-ax8500 scripts/car-emulator.sh`; relies on `scripts/dhu/xav-ax8500.ini` (only change from `m7-720p.ini`: `dpi = 145`; resolution 1280x720, touch on, touchpad and controller off) and `car-emulator.sh:19,62` passing `-c dhu/$DHU_CONFIG.ini` | yes - the file holds every value AC 1 names, and the script picks it by name |
| C2 | walk - `am force-stop`, car brings the app back, start page with the session; no code change, relies on the WebView's persisted cookies (`CookieManager`) | yes - nothing in the diff touches it; the walk is the proof the spec asked for |
| C3 | walk - cold start, video at saved quality and speed; relies on `YoutubeScreen.kt:499-508` reading `QUALITY`/`SPEED` from the prefs, not from phone-side memory | yes - the page reads the saved choice through `yta.quality()`/`yta.speed()` on every load |
| C4 | `ProgressWithStripsTest` `NTP-08 the bottom row shows with the car strips` | yes - exact rule `html.yta-watch.yta-strips #player-container-id .ytPlayerProgressBarHost,... player-time-display{visibility:visible!important}`; removing the rule, its scope or the `!important` fails it. AC 3 (paused) rests on the same rule plus `stripsPinned`; timing is C7's |
| C5 | `ProgressWithStripsTest` `NTP-09 without the car strips the bottom row stays hidden` | yes, at the unit layer - exact `:not(.yta-strips)` hidden rule with `!important`; "also while YouTube's controls are up" cannot be shown by a string test and rests on C6's walk |
| C6 | walk - tap: strips, title, bar and time together; ~12 s later none; YouTube controls without strips: bar `hidden`; relies on `stripsJs` from `fitToArea` (`YoutubeScreen.kt:665`) and the two CSS rules | yes, partly - the screenshots are taken right after the tap (YouTube's controls also up) and after the strips leave; the window in between, where only the override shows the bar (YouTube hides its group ~1 s after the tap, title-with-strips walk), is not sampled. See finding 1 |
| C7 | walk - paused from the car's button, 15 s later strips, title, bar and time | yes - YouTube hides its control group while paused (video-title verification, C9), so this screenshot is the one proof that the `visible!important` override shows the bar on its own |
| C8 | walk - strips up, tap at ~75% of the bar, `currentTime` ~75%; relies on `JS_GEOMETRY` reading `getComputedStyle(.ytPlayerProgressBarDragContainer).visibility` and `barTapMs` | no - the proof does not fix YouTube's controls state, so it passes with YouTube's controls up (as they are right after a tap) even if the override never reaches the drag container. See finding 1 |

Own examples (throwaway `ZzVerifierScratchTest`, run at 75a2fc8, deleted):

- `stripsShown` on the XAV-AX8500 surface (1186x698, as `dumpsys` reports it): strips area inside stable -> true, idle area -> false, card area from x=600 -> false. Holds. A card whose left edge is exactly w/3 (395) reads as strips (true), w/3+1 reads as none; that is `webViewBounds`' existing threshold, not this diff, and no real card is that narrow.
- The page CSS parsed into rules: exactly two rules name `ProgressBar`/`player-time-display`/`controls-bottom` (the two new ones), none names `.ytPlayerProgressBarDragContainer`. `barTapMs` with no bar -> null (AC 4: no seek), at the right edge -> full duration, at 75% -> 450 000 of 600 000, 1 px under the bar -> null. Holds.

Other probes: specificity `(1,3,1)` with `!important` beats any non-important YouTube rule and YouTube's inline styles; no earlier PAGE_JS rule (`player-middle-controls *`, the fullscreen-button wrapper) targets the bar or time. Split view: `:not(.yta-strips)` hides the row and `stripsShown` already returns false with a card beside the app (`TitleWithStripsTest` TWS-05, media-card case), so the split-view edge case holds without a new check. A new document gets `yta-strips` again (`fitToArea` at `YoutubeScreen.kt:532`).

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| 1 (Minor) Tap-to-seek in the case this diff creates (strips up, YouTube's controls already hidden) is not proven | The CSS sets `visibility` on `.ytPlayerProgressBarHost`; `JS_GEOMETRY` (`PageScripts.kt:223-227`) reads it on `.ytPlayerProgressBarDragContainer`, so it works only if no element from Host down to the drag container sets its own `visibility`. C8's walk taps "with strips up" without saying YouTube's controls are hidden, and C6 samples only right after the tap and after the strips leave | C8's walk: tap the bar 3-8 s after the strips appear (or while paused), with DevTools showing YouTube's group `visibility:hidden` and the drag container `visible`, then `currentTime` at ~75% | 5f0f405 - C8 re-walked at 17:15 with YouTube's controls hidden and the drag container visible: 18 -> 666 of 888 s; C8's proof now names that state |
| 2 (Minor) The ad edge case has no check | Spec Edge Cases: with the strips up during an ad, the ad's bar and time show and the title stays hidden. No C-row names it; the rule has no `ad-showing` branch, so it holds only if the ad's row is the same `.ytPlayerProgressBarHost`/`player-time-display` under `#player-container-id`. The assumption is marked `n - default do agente`. With the bar visible, a tap on it during an ad now seeks the ad's video (`jsSeekTo` on `MAIN_VIDEO`) | Add a walk check: ad playing (skipAds off), strips up: screenshot with the ad's bar and time, no title; or confirm the assumption with the user and drop the edge case | 5f0f405 - user: "tira o caso do anúncio da spec"; edge case moved to Out of Scope (walk attempt with skipAds off showed no ad on 3 videos) |
| 3 (Cosmetic) tasks.md has duplicated sections | `tasks.md` holds the Test Coverage Matrix, Gate Check Commands, Execution Plan and T1 twice (lines 19-70 and 70-141), and line 70 is a broken heading `## Checks\`.` | Delete the first copy (lines 19-77) so one `## Checks` heading is left | 5f0f405 - first copy deleted; one `## Checks` heading left |
