# Quality Pick verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at 1031434
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | walk - `PageScripts.kt:100-101` (`onPlaybackQualityChange` saves only if `Date.now()-(window.__ytaPickAt\|\|0)<3000`) | yes - the walk's script call came ~7 s after the last menu click (4 s read + 3 s wait), outside the 3 s window, and the setting stayed `hd2160`; with no click ever, `__ytaPickAt` is undefined and `now-0<3000` is false |
| C2 | walk - `PageScripts.kt:92-94` (capture-phase document `click` listener stamping `__ytaPickAt` on a `[role=menuitem]` matching `/\d{3,4}p/`) + `:101` | yes - a save of `hd1440` can only happen through the stamp, so the walk proves the listener, the regex (Kotlin `\\d` gives JS `\d`) and the 3 s window end to end. DevTools `.click()` and car taps (`YoutubeScreen.kt:756-763`, DOWN+UP MotionEvents, which already drive every page tap) both produce DOM `click` |
| C3 | walk (no automated test); `PageScripts.kt:92-95` | added by the fix of the finding |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| A tap on the top-level quality row (the one that opens the submenu) may count as a pick: if YouTube switches quality on its own within the next 3 s and the user backs out without picking, the switch is saved, which breaks AC 1 | Node at HEAD: `/\d{3,4}p/` matches `"Qualidade 2160p"` and `"Qualidade Automática (720p)"`, the way the settings sheet usually shows the current quality next to "Qualidade". I could not check whether that row has `role=menuitem` (the emulator is off-limits to me). If it does, the stamp is set. The spec's assumption only says submenu items are `button[role=menuitem]` | Check the row's markup in DevTools. If it is a `[role=menuitem]`, anchor the test to the item text, e.g. `/^\s*\d{3,4}p/`. That also stops stamping on "Automática (…p)". Auto is out of scope, so this is acceptable. Then walk again: open "Qualidade", back out, `setPlaybackQualityRange` within 3 s, setting unchanged |  591cd82 - regex anchored to the item start (`/^\s*\d{3,4}p/`); proven by C3 (QPICK-03): the "Qualidade1440p" row is a menuitem, and opening it then a script change kept `hd2160` |
