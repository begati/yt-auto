# Autoplay Setting verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at ba5542c
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `AutoplayTest` `AUTO-01 the autoplay setting follows fullscreen in Playback and is on by default` | yes - asserts the index right after `fullscreen` in `PHONE_GROUPS`, the title, the default on, and the summary; the pt title is pinned by C7 |
| C2 | `AutoplayTest` `AUTO-02 the autoplay bit follows the setting and other prefs stay` | yes - both directions, other prefs kept, other `f5` bits kept (20030/30030) |
| C3 | `AutoplayTest` `AUTO-03 a missing cookie or a broken f5 gets 20000 on and 30000 off` | yes - null, empty and non-hex `f5`, on and off, other prefs kept |
| C4 | walk (no automated test); code at `PageScripts.kt:153-154` | yes - each 500 ms tick reads `aria-pressed`, clicks the switch when it differs from `yta.flag('autoplay')`, and records the flipped state |
| C5 | `AutoplayTest` `AUTO-05 with the setting on an unseen switch starts the next video at once` | yes for the -1 case it names; see the stale-state finding for a switch seen earlier in the session |
| C6 | `AutoplayTest` `AUTO-06 with the setting off an unseen switch starts the countdown at once` | yes for the -1 case it names; the page does not report -1 once a switch was seen earlier (finding 1) |
| C8 | `AutoplayTest.kt` `AUTO-08 a switch state seen on an earlier video never overrides the setting` | added by the fix of finding 1 |
| C7 | `AutoplayTest` `AUTO-07 the autoplay labels exist in every language` | yes - every `values*/strings.xml` (11) has non-empty title and summary; pt title exact |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| Setting turned off on the phone mid-session, then a video ends on a page without YouTube's switch: the car still starts the next video at once instead of the countdown (AC 6 broken) | `PageScripts.kt:153-156` - `window.__ytaAn` is only set when the switch is present and never reset across SPA navigations, so after any earlier switch it reports the old setting (1), never -1; `autonavState(1, setting = false)` is `true`, and a throwaway `earlyNextDue(true, autonavState(1, false), url, false, id)` returned `true` | clear `window.__ytaAn` when the URL's video id changes (or when the switch is absent), so an unseen switch reads as the current setting; add a check for "switch seen on an earlier video, setting changed, switch absent now" | 47fa1a0 - `autonavState` returns the setting; proven by C8 (AUTO-08) |
| An `f5` above 0x7fffffff is read as broken, so its other bits are dropped and it becomes 20000 (AC 2 "keep every other bit") | `ScreenRules.kt:61` `toIntOrNull(16)`; throwaway `prefWithAutoplay("f5=80030000", true)` expected `f5=80020000`, failed | parse with `toLongOrNull(16)` and print the Long; add the case to AUTO-02 | 47fa1a0 - `toLongOrNull(16)`; AUTO-02 asserts 80030000 <-> 80020000 |
