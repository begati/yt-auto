# autoplay-setting proofs

**HEAD**: f000775
**Tree**: clean
**Shell**: /bin/sh
**Result**: 9 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `run unit / AUTO-01 the autoplay setting follows fullscreen in Playback and is on by default PASSED` | pass |
| C2 | `run unit / AUTO-02 the autoplay bit follows the setting and other prefs stay PASSED` | pass |
| C3 | `run unit / AUTO-03 a missing cookie or a broken f5 gets 20000 on and 30000 off PASSED` | pass |
| C4 | `walk - emulator: setting on, YouTube's switch turned off by script on a car video page; within a second the sw` | pass (Walked) |
| C5 | `run unit / AUTO-05 with the setting on an unseen switch starts the next video at once PASSED` | pass |
| C6 | `run unit / AUTO-06 with the setting off an unseen switch starts the countdown at once PASSED` | pass |
| C8 | `run unit / AUTO-08 a switch state seen on an earlier video never overrides the setting PASSED` | pass |
| C7 | `run unit / AUTO-07 the autoplay labels exist in every language PASSED` | pass |
| Build | `./gradlew assembleDebug` | pass |

## Output

`Run unit` - exit 0

```

WheelHoldTest > WH-02 a quick previous tap goes back once PASSED

WheelHoldTest > WH-03 holding next seeks forward every 500 ms PASSED

WheelHoldTest > WH-09 a down-only unit skips on every down PASSED

WheelHoldTest > WH-07 a hold with no sign of life stops after 3 s PASSED

WheelHoldTest > WH-04 holding previous seeks back every 500 ms PASSED

WheelHoldTest > WH-05 releasing after a hold stops without skipping PASSED

BUILD SUCCESSFUL in 1s
24 actionable tasks: 1 executed, 23 up-to-date
```
