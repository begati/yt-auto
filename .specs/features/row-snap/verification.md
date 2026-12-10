# Row Snap verification

**Verdict**: PASS (after fix b677d5f)
**Proofs**: `proofs.md` at 7fea232
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `RowSnapTest` `SNAP-01 a fling down the page stops with a row where the first row sits at the top` | partly - exact 699, but 760 sits below 699's midpoint, so a "never overshoot the free end" rule passes too (see C6) |
| C2 | `RowSnapTest` `SNAP-01 the stop is in surface px at another density` | yes |
| C3 | `RowSnapTest` `SNAP-02 a fling up the page stops at a row` | yes - 699 over 1049 tells nearest from not-past apart going up |
| C4 | `RowSnapTest` `SNAP-02 a fling up near the top stops at the top of the page` | yes |
| C5 | `RowSnapTest` `SNAP-03 a weak fling still goes to the next row` | yes - both directions, exact values |
| C6 | `RowSnapTest` `SNAP-04 a strong fling stops at the row nearest where it would stop` | yes (at b677d5f) - adds `home(0)`, 1300 -> 1398, where the row past the end is nearer than 1049 before it, so a floor rule now fails |
| C7 | `RowSnapTest` `SNAP-05 no snap off the home` | yes |
| C8 | `RowSnapTest` `SNAP-07 no snap when the rows cannot be read` | yes - null, "null", no rows, no y |
| C9 | `RowSnapTest` `edge a row past the page's end stops at the end` | yes |
| C10 | `RowSnapTest` `edge a weak fling from a row never stays put` | yes |
| C11 | `RowSnapTest` `edge no row further down frees the fling` | yes |
| C12 | walk - CDP row top = 62 after each fling | yes (at b677d5f) - `JS_ROWS` sends `[top, height]` and `rowSnap` drops height-0 rows, so a `display:none` ad cell is no longer a stop or `tops[0]`; the round-2 walk injected 3 hidden cells (7 of 7 at 62 px). Scratch: a hidden cell at y 40 with an up fling still goes to the top (-40) |
| C13 | walk - fling on `/results` goes where the physics sends it | yes - `p != "/"` -> null -> `fling.fling`; the `DecelerateInterpolator` only drives OverScroller's SCROLL_MODE (`startScroll`), not FLING_MODE, so free flings keep the spline |
| C14 | walk - drag or tap during the run to the row stops it | yes - `onScroll` and `onClick` call `stopFling` (seq++, `flingAsking` false, forceFinished), and both the 2-frame callback and the JS callback drop on a changed `flingSeq`/`webView`; screen close calls `stopFling` too |
| C15 | `RowSnapTest` `SNAP-01 a hidden ad cell is not a row` | yes - exact 699 from the top and -350 from a row, both with a `[y,0]` cell, the two cases that failed at 7fea232 |
| C16 | `RowSnapTest` `edge a fling down never moves the page up` | yes - `y 1500, m 1490` asserts null; the sign check `(it > 0) == (freePx > 0)` would also stop an up fling going down, and a clamp to 0 going up is unaffected (scratch: 1100, -5000 -> -1100) |
| C17 | `RowSnapTest` `SNAP-05 only the home reads rows` | yes - `/`, no path and `/?app=m` true; `/results`, `/watch`, `/feed/subscriptions` false. The onFling branch itself (free fling at once) is not unit-tested, but the round-2 walk saw it start on the first frame on `/results`. `rowSnap`'s `p` check stays behind it, so a stale `pageUrl` that says home costs only the 2-frame delay |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| A hidden ad cell in the home grid throws off the row stops (breaks AC1/AC2/AC3) | `FEED_ADS` (PageScripts.kt:13) sets `ytm-rich-item-renderer:has(ad-slot-renderer,...)` to `display:none` under `yta-noads` (default with skipAds). Its `getBoundingClientRect().top` is 0, so `JS_ROWS` reports it at `round(scrollY)`. Scratch tests at HEAD: from the page top (y 0) with one such cell, a fling of 760 returns 761, not 699, because `tops[0]` becomes 0 and the row ends up at viewport 0, under the chips. From a row (y 1049) a weak fling up (-40) returns -62, not -350: the cell becomes a fake stop 62 px above | in `JS_ROWS`, skip elements that are not rendered (e.g. `e.offsetParent`/`getClientRects().length`, or `:not(:has(ad-slot-renderer,...))`), and add a `RowSnapTest` case with a fake row at y || b677d5f - C15 |
| A fling down can move the page up | `rowSnap`: `stop.coerceIn(0.0, max)` with `max < y` (scrollY past `scrollHeight-innerHeight`, e.g. the page got shorter while loading) gives a negative delta. Scratch test: `y 1500, m 1490, freePx 300` returns -10 | drop or null a stop that `coerceIn` moves against the fling's sign || b677d5f - C16 |
| Nothing going down tells "nearest row" apart from "last row before the free end" | C1 (760 -> 699) and C6 (1500 -> 1398) both pick the stop just before the end; a floor rule passes both | add a down case where the row past the end is nearer, e.g. `home(0)`, `freePx 1300` -> 1398 || b677d5f - C6 |
