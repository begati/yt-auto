# newtube-picks proofs

**HEAD**: 97fe967
**Tree**: clean
**Shell**: /bin/sh
**Result**: 9 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `walk - DHU_CONFIG=xav-ax8500 scripts/car-emulator.sh: DHU screenshot 1280x720 with the page; dumpsys display s` | pass (Walked) |
| C2 | `walk - am force-stop dev.begati.youtubeauto with the DHU connected; the car brings the app back: screenshot of` | pass (Walked) |
| C3 | `walk - saved speed set to 1.25 in the app's prefs, am force-stop, the car brings the app back, open a video: D` | pass (Walked) |
| C4 | `run unit / ProgressWithStripsTest > NTP-08 the bottom row shows with the car strips PASSED` | pass |
| C5 | `run unit / ProgressWithStripsTest > NTP-09 without the car strips the bottom row stays hidden PASSED` | pass |
| C6 | `walk - DHU 800x480: a tap on the video: screenshot with strips, title, bar and time; DevTools: bar visibility ` | pass (Walked) |
| C7 | `walk - DHU 800x480: pause from the car's button; screenshot 15 s later with strips, title, bar and time` | pass (Walked) |
| C8 | `walk - DHU 800x480: strips up and YouTube's controls already hidden (tap on the video, wait ~4 s), DevTools: .` | pass (Walked) |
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
24 actionable tasks: 2 executed, 22 up-to-date
```
