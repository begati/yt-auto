# Smooth Scroll verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at 3b87438
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `SmoothScrollTest` `SS-01 a fast swipe up off a video keeps the page going down at the host's speed` | yes - exact 3000 for both host signs |
| C2 | `SmoothScrollTest` `SS-01 a fast swipe down keeps the page going up` | yes - exact -4500 for both host signs |
| C3 | `SmoothScrollTest` `SS-02 a vertical swipe on the video page flings too` | partly - same inputs as C1 (`dragSeeking = false`); nothing about the video page is exercised, it would stay green if a vertical drag on `/watch` were classified as seeking (that rests on `VideoControlsTest` `dragSeeks(true, .., 3f, 12f)`) |
| C4 | `SmoothScrollTest` `SS-05 no fling after a drag that sought the video` | yes |
| C5 | `SmoothScrollTest` `SS-06 no fling after a drag that scrolled the chips` | yes |
| C6 | `SmoothScrollTest` `edge no fling when the drag never moved the page vertically` | partly - holds for no `onScroll` (`dragDy = 0`); a sideways drag that scrolled the page with a few px of vertical jitter still flings (finding 2) |
| C7 | walk - `scrollY` every 50 ms after a fast swipe on home | yes - `onFling` starts an `OverScroller` fling, `flingStep` applies one `scrollBy` per frame, decelerating |
| C8 | walk - same on `/watch` | yes - vertical drag on `/watch` has `dragSeeking = false`, so `dragDy` accumulates and `pageFlingY` is non-zero |
| C9 | walk - 600 ms swipe stops where the finger stopped | yes - no fling is started without `onFling`; depends on the host not sending one for a slow lift |
| C10 | walk - new drag 250 ms into the fling stops it and follows the finger | yes - `onFling` runs `endDrag`, so the next `onScroll` sees `dragSeeking == null` and calls `fling.forceFinished(true)` |
| C11 | walk - sideways swipe on the player seeks, page does not move | yes - `dragSeeking == true` gives 0; `endDrag` now seeks at once (see finding 4) |
| C12 | walk - tap during the fling stops it, URL unchanged | yes while the page is visibly moving; the guard also swallows taps after the page has visibly stopped (finding 1) |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| A tap is swallowed after the page has already stopped at its top or bottom: the fling keeps running unseen, so "tapping works as today" breaks for up to ~1-2 s | `YoutubeScreen.kt` `onFling` flings with bounds `-1_000_000..1_000_000` and `onClick` returns on `!fling.isFinished`; when `scrollBy` hits the page end the `OverScroller` keeps going for its full spline duration (`flingStep` never checks whether the WebView actually moved). A swipe down to return to the top then a tap on an item does nothing | in `flingStep`, `forceFinished(true)` when the WebView's `scrollY` did not change after `scrollBy` (or `!canScrollVertically(sign)`); add a walk: fling to the top, tap at once, the item opens || ed8c38a - C15 |
| Reversal in one gesture flings the wrong way: drag down, then flick up, and the page keeps going up (the direction of the earlier part) | own example: `pageFlingY(false, false, dragDy = -300f + 100f, velocityY = 4000f)` returns -4000 (page up) for a final upward flick; the sign comes from the sum of the whole drag (`dragDy += distanceY`), not from the motion at lift | take the sign from the last `onScroll` distanceY (or the last ~100 ms), and add a test for drag-then-reverse || ed8c38a - C13 |
| A mostly sideways drag on `/watch` before the duration is known (`durationMs == 0`, so `dragSeeks` false and `dragScrollsChips` false) flings vertically on a few px of jitter, against the edge case "onFling without a vertical drag does not scroll" | own example: `pageFlingY(false, false, dragDy = 2f, velocityY = 800f)` returns 800; C6's test only covers `dragDy = 0` | require the drag to have been vertical (e.g. pass the first `onScroll`'s `abs(dy) > abs(dx)`, or `abs(dragDy)` over a small threshold) and test the sideways-with-jitter case || ed8c38a - C14 |
| A fast seek flick now seeks from the lagged start time: `onFling` runs `endDrag` at once, before the `geometry` answer that refreshes `dragStartMs` (it was covered by the 300 ms wait before); `endDrag` nulls `dragSeeking`, so the late answer is dropped and the seek target can be off by up to the 500 ms `positionMs` lag | `YoutubeScreen.kt` `onScroll` (`geometry { g -> if (dragSeeking == true ...) dragStartMs = g.positionMs }`) vs `onFling` (`ui.removeCallbacks(endDrag); endDrag.run()`) | on a seeking drag, let `onFling` keep the delayed `endDrag` (only end at once when `dragSeeking != true`), or seek inside the geometry answer when it arrives after the lift || ed8c38a - C11 (seek keeps the 300 ms `endDrag`) |
| C3's test is C1 with other numbers: it would pass if a vertical drag on the video page were classified as seeking | `SmoothScrollTest.kt` `SS-02 ...` calls `pageFlingY(dragSeeking = false, ...)` directly | in the same test assert `dragSeeks(onWatch = true, durationMs > 0, dx small, dy large) == false` feeding `pageFlingY` || ed8c38a - C3 |

Probed and fine: fling after the car screen closes (`teardown` calls `forceFinished`, `flingStep` returns on null `webView`); `onFling` with no preceding `onScroll` (`dragDy == 0`, `sign` gives 0); stale `dragChips` (reset by the next drag's first `onScroll`, and `dragDy` is 0 meanwhile); velocity truncation (`toInt()` on px/s, magnitude kept, 25000 checked); sign mapping (positive `dragDy` = page down = positive `OverScroller` velocity = positive `scrollBy`).
