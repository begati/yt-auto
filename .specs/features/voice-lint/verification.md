# Voice Lint verification

**Verdict**: PASS (after fix 8cc5015)
**Proofs**: `proofs.md` at HEAD after 8cc5015
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `VoiceLintTest` `VOICE-01 an activity takes the voice search intent` | yes (at 8cc5015) - the Verifier found it never checked `android:exported` and matched a substring a comment could hold; it now drops comments, matches the whole `<action>` and `<category>` tags, and asserts `exported="true"`; C5's lint rule backstops the filter |
| C2 | `VoiceLintTest` `VOICE-02 the intent's query is what the session searches, blank when there is none` | partly - it tests `voiceQuery` only; the extra key and the `playFromSearch` call are covered by the C3 walk (non-empty) and, since round 2, the blank walk (resume 3 of 3) |
| C3 | walk - `am start ... -p dev.begati.youtubeauto --es query lofi`, the car plays Lofi Girl; blank intent with the video paused resumes it | yes for the car open; the no-car path (`idleCallback` → `waitForCar`) is not walked, it is the existing `searchToPlay` path |
| C4 | walk - no ShareActivity left in `dumpsys activity`, toast seen | yes - `Theme.NoDisplay` and `finish()` in `onCreate` |
| C5 | run lint - `0 errors, 29 warnings` | yes - reproduced by the Verifier on a fresh `git clone`; no baseline or lint.xml a clean CI checkout would miss |
| C6 | `VoiceLintTest` `LINT-02 CI runs lintDebug` | yes (at 8cc5015) - it also checks the push-to-master and pull_request triggers, and that no `|| true` or `continue-on-error` hides a failure |
| C7 | `VoiceLintTest` `LINT-03 the Android 15 theme keeps the edge-to-edge opt-out` | yes (at 8cc5015) - both `AppTheme`s extend `Base.AppTheme`, v35 adds only the opt-out, the base no longer has it; walked on an Android 15 AVD after the Verifier (Round 3): with the item the content sits below the action bar, without it (control build) it slides under |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| The voice toast said "Playing in the car" (or "Video saved") before the search ran; the search may end on the results page | `PhoneActivities.kt` picked `video_sent`/`video_saved` from `carPlaying()` alone; `searchToPlay` falls back to `searchUrl` | own neutral strings `voice_sent` ("Buscando no carro") and `voice_saved` in the 11 languages | 8cc5015 |
| `values-v35` redefined `AppTheme` from scratch, so a later item in the base theme would be dropped on Android 15+; C7 hard-coded the parent | `values-v35/themes.xml` parent `Theme.DeviceDefault` | `Base.AppTheme` in `values/`, both `AppTheme`s extend it; C7 asserts that | 8cc5015 |
| C1 looser than its criterion (no `exported`, substring), C6 did not check the triggers, C2 did not reach the intent→session handoff and the blank path was untested | `VoiceLintTest.kt` at 47e1498 | C1 and C6 tightened; blank intent walked (resume 3 of 3); C2 stays a unit test of `voiceQuery` plus the walks | 8cc5015 |

Probed and fine: blank query with the car not open (silent, nothing kept), forwarding `intent.extras`, the exported activity (the SEND share target already lets any app play in the car), unit tests 4/4.
