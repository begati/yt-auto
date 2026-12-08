# Quality 4K verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at 76d9c83 (HEAD 536e015 differs only in `spec.md` and `proofs.md`)
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `Quality4kTest` `Q4K-01 quality options are the eight keys and labels in order` | yes - exact key list and label id list, in order; one missing, extra or swapped option fails it (`SettingsTest` SET-07 and `UiPolishTest` PSET-04 also pin the eight keys) |
| C2 | `Quality4kTest` `Q4K-02 the 1440p and 4K labels say not recommended in every language` | yes - exact pt and en strings; every one of the 11 `values*` dirs must hold both keys as `1440p (...)` / `2160p 4K (...)`. The other nine texts are fixed only as "some parenthetical", which the criterion does not fix further; read by hand, all nine mean "not recommended" (ar غير موصى به, de nicht empfohlen, es no recomendado, fr déconseillé, in tidak disarankan, it sconsigliato, pl niezalecane, ru не рекомендуется, tr önerilmez) |
| C3 | `Quality4kTest` `Q4K-03 a saved hd1440 or hd2160 reads back` | yes - goes through `setChoice`/`choice`, which drop any key not in `QUALITIES`, so it fails if either key is missing |
| C4 | walk - `PageScripts.kt:43` `JS_APPLY_QUALITY` (`setPlaybackQualityRange(q,q)` with `yta.quality()` = `choice(QUALITY)`, `YoutubeScreen.kt:499`); car list from `CHOICES` in `CarScreens.kt:27` | yes - walk log records 3840x2160 at hd2160 on `_ViYFwnX2vM` and on `LXb3EKWsInQ` after YouTube's ramp; the emulator's `shared_prefs/settings.xml` still holds `quality=hd2160` |
| C5 | walk - `PageScripts.kt:43` (`setPlaybackQualityRange` with a level the video lacks; YouTube picks one it has) | yes - walk log: `jNQXAC9IVRw` (small, tiny) played at small, 320x240, state 1 |
| C6 | walk (no automated test); `PageScripts.kt:96-97` listener | added by the fix of the finding: the walk samples the saved setting while YouTube drops to hd1440 on its own |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| YouTube's own quality changes after 5 s are saved as the user's pick, and no check covers this rule for the new qualities. The spec records YouTube's 4K ramp at 11-32 s, past the 5 s guard; a ramp or a downgrade (the probe saw 333 of 556 frames dropped at 4K) that ends below hd2160 after 5 s would silently replace the user's hd2160 setting | `PageScripts.kt:96-97` - `onPlaybackQualityChange` saves `v` when `Date.now()-__ytaQAt>5000`; spec Assumptions row "A user picking 1440p or 4K in YouTube's own quality menu" has no check; the C4 walk passed only because the ramp ended at hd2160 itself | add a walk check: with hd2160 saved, play a 4K video and a video whose top level is hd1440 for 60 s each, then read `quality` in `shared_prefs/settings.xml` = hd2160; if it reads anything else, save only changes made from the player's quality menu | 13c9934 - walk C6 (Q4K-06): YouTube dropped `LXb3EKWsInQ` to hd1440 at 15 s and the setting read hd2160 at all 12 samples; no code change needed. A video topping out at hd1440 was not walked |
