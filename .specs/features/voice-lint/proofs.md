# voice-lint proofs

**HEAD**: 5acf6b6
**Tree**: clean
**Shell**: /bin/sh
**Result**: 8 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `run unit / VOICE-01 an activity takes the voice search intent PASSED` | pass |
| C2 | `run unit / VOICE-02 the intent's query is what the session searches, blank when there is none PASSED` | pass |
| C3 | `walk - adb shell am start -a android.media.action.MEDIA_PLAY_FROM_SEARCH -p dev.begati.youtubeauto --es query ` | pass (Walked) |
| C4 | `walk - dumpsys activity sem a ShareActivity depois do intent, aviso visto na tela do celular` | pass (Walked) |
| C5 | `run lint / 0 errors` | pass |
| C6 | `run unit / LINT-02 CI runs lintDebug PASSED` | pass |
| C7 | `run unit / LINT-03 the Android 15 theme keeps the edge-to-edge opt-out PASSED` | pass |
| Build | `./gradlew assembleDebug` | pass |

## Output

`Run unit` - exit 0

```
> Task :app:processDebugJavaRes UP-TO-DATE
> Task :app:processDebugUnitTestJavaRes UP-TO-DATE

> Task :app:testDebugUnitTest

VoiceLintTest > LINT-02 CI runs lintDebug PASSED

VoiceLintTest > LINT-03 the Android 15 theme keeps the edge-to-edge opt-out PASSED

VoiceLintTest > VOICE-02 the intent's query is what the session searches, blank when there is none PASSED

VoiceLintTest > VOICE-01 an activity takes the voice search intent PASSED

BUILD SUCCESSFUL in 1s
24 actionable tasks: 1 executed, 23 up-to-date
```

`Run lint` - exit 0

```
0 errors, 29 warnings
```
