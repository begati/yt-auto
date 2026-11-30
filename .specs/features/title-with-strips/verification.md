# Title With Strips verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at 5c59c5c (HEAD 0e6b39e only adds `proofs.md`; `git diff 8100e9a HEAD -- app` is empty)
**Verifier**: independent sub-agent (author != verifier)

Diff read: fe053d4..0e6b39e (`PageScripts.kt`, `ScreenRules.kt`, `YoutubeScreen.kt`, `TitleWithStripsTest.kt`). Rerun at HEAD:
`./gradlew testDebugUnitTest --rerun` 147 JVM tests, 0 failures; `node --test app/src/test/js/page_start.test.mjs` 8 pass, 0 fail.
I found no code bug on the DHU path. The verdict is FAIL because the tests are looser than AC 5 and C6 claims, and because the code does not hold the split-view edge case for a narrow card.

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `TitleWithStripsTest` `TWS-05 a visible area inside the stable one means the car strips are up` | yes. Asserts `true` on an area equal to the stable one, an area strictly inside it, and surface = stable. If the `<=`/`>=` were made strict, the equal case would fail |
| C2 | `TitleWithStripsTest` `TWS-05 an area past the stable one, no area or a split view mean no strips` | partly. No area, no stable area and a card on the left (caught by the `webViewBounds` guard) are covered. "Passes the stable area" is only tested past the top edge (:21) and past the right edge (:22). Delete `l >= sl` or `b <= sb` at `ScreenRules.kt:22` and every test still passes |
| C6 | `TitleWithStripsTest` `TWS-05 the page hears the strips state` | partly. Asserts the script string `toggle('yta-strips',…)`. It would still pass if `fitToArea` stopped calling `stripsJs`, if `onLoaded` stopped resending the state, or if the CSS selector at `PageScripts.kt:128` used another class name. That the page receives the state is only proven end to end by walk C3 (DevTools saw `yta-strips` toggle) |
| C3 | walk - tap: strips and title together, ~12 s later both gone, YouTube's controls alone do not show it (`**Walked:**`) | yes. Covers both directions with times (18:06:03 shown, 18:06:13 gone together). It also shows the title staying while YouTube's controls hid at 18:06:04, which proves the CSS overrides YouTube's `visibility:hidden`, and the controls opened without the strips leave the title `hidden` (AC 2) |
| C4 | walk - pause from the car's button, 15 s later strips and title (`**Walked:**`) | yes. State 2 at 18:06:37, strips fixed, title visible |
| C5 | walk - next video without a touch, title `hidden` while strips are off (`**Walked:**`) | yes. Driven by `media_session dispatch next` instead of the car's button, which matches AC 4 more closely (no touch). 13 s were observed, covering buffering and the first 6 s of play, which is past the old 5 s window |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| AC 5 "visible area passes the stable one" is only proven for 2 of the 4 sides: dropping the left or bottom bound leaves C1/C2 green. On a right-hand-drive car the rail sits on the left | `ScreenRules.kt:22` `l >= sl && t >= st && r <= sr && b <= sb`. `TitleWithStripsTest.kt:21-22` only go past `t` and `r`. Throwaway at HEAD: `[0,88,712,388]` and `[12,88,712,400]` against `[12,88,712,388]` give `false` (the code is right; the test does not hold it) | in C2 add `assertFalse` for an area past the left edge alone and past the bottom edge alone, e.g. `listOf(0,88,712,388)` and `listOf(12,88,712,400)` | be76f64 |
| C6's test asserts the script string but not that the page reacts to it. A class-name drift between `stripsJs` and the CSS would keep it green, and the walk would be the only thing left to catch it | `TitleWithStripsTest.kt:30-31`. `ScreenRules.kt:27` and `PageScripts.kt:128` both spell `yta-strips` and nothing ties them together. No JVM test reads `PAGE_JS` | in C6 also assert `PAGE_JS.contains("html.yta-watch.yta-strips .yta-title{visibility:visible}")` | be76f64 |
| Split view with a media card narrower than a third of the surface reads as "strips up": the title would stay on screen for as long as the card is there, against AC 5 and the split-view edge case | `stripsShown` delegates the split test to `webViewBounds` (`YoutubeCarAppService.kt:66-69`, card only when the gap is > w/3). Throwaway at HEAD: `stripsShown(800,400,[12,88,600,388],[12,88,600,388])` = `true`. The DHU card (336 of 800 px) is above the threshold, so the walk could not catch it | either record the `> w/3` ceiling in the spec (assumption row, user-confirmed) and add the case to C2 as `true`, or detect a card in `stripsShown` independently of `webViewBounds` | be76f64 |
| The visible-area comment and its `ponytail:` note now document `onStableAreaChanged` | `YoutubeScreen.kt:622-628`: the host-quirk block (template refresh, 2 s window) sits directly above the new `onStableAreaChanged`, while the code it describes is `onVisibleAreaChanged` at :634 | move lines 622-627 down to sit above `onVisibleAreaChanged` | be76f64 |

Probed without a finding (at HEAD):
- Other host geometry, throwaway JVM test (removed): RHD rail on the left, `[88,88,788,388]` in stable `[88,88,788,388]` gives `true`, and idle `[12,12,788,388]` gives `false`. At 1920x720 with a 24 px margin, strips up gives `true` and idle gives `false`. Area = surface with a smaller stable area gives `false`. A card on the right taking 350 px gives `false`. A stable area larger than the idle area (`[0,0,800,400]`) gives `true`, so the title is always shown. That matches AC 5 as written (inside = shown), but it depends on the host reporting stable smaller than the strip-less visible area. An inverted rect `[500,300,100,100]` gives `true` because `webViewBounds` maps it to full and each bound passes. A real inverted area is not seen on the DHU, so this is not reported as a finding.
- CSS: `html.yta-watch .yta-title:not([hidden])` (hidden) and `html.yta-watch.yta-strips .yta-title` (visible) have equal specificity (0,3,1), and the later rule wins. `visibility:visible` on the block shows it under an ancestor hidden by `visibility`, as walk C3 confirms. The ad guard still holds: `tb.hidden=!tk` (`PageScripts.kt:166`) and `.yta-title{display:none}` with `display:block` only on `:not([hidden])`, so an ad or a foreign id keeps the block out even with `yta-strips`.
- New document: `onLoaded` (`YoutubeScreen.kt:517-519`, from `Offline.kt:89` `onPageFinished`) injects `PAGE_JS` and then `fitToArea()`, which resends the class. `fitToArea` at :581 also runs before the first load, where it has no effect. The resend is safe because `onLoaded` comes after it. `onStableAreaChanged` before `displaySize` only stores the area and returns early, and the next `fitToArea` uses it.
- `JS_RESTART` (`PageScripts.kt:205`) still sets `currentTime=0`. Only the `__ytaTId` reset went away. No `__ytaTId`, `__ytaTAt` or `yta-on` is left in `app/src` or `scripts`.
- `onVisibleAreaChanged` still runs `fitToArea` before the card refresh logic, so the strips state follows every area change without waiting for the 500 ms poll.
