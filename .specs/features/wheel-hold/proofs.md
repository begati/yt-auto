# wheel-hold proofs

**HEAD**: 7477879
**Tree**: clean
**Shell**: /bin/sh
**Result**: 17 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `run unit / WH-01 a quick next tap skips once and never seeks PASSED` | pass |
| C2 | `run unit / WH-02 a quick previous tap goes back once PASSED` | pass |
| C3 | `run unit / WH-03 holding next seeks forward every 500 ms PASSED` | pass |
| C4 | `run unit / WH-04 holding previous seeks back every 500 ms PASSED` | pass |
| C5 | `run unit / WH-05 releasing after a hold stops without skipping PASSED` | pass |
| C6 | `run unit / WH-06 a repeat or long-press down starts the hold at once PASSED` | pass |
| C7 | `run unit / WH-07 a hold with no sign of life stops after 3 s PASSED` | pass |
| C8 | `run unit / WH-08 a second down without an up skips at once PASSED` | pass |
| C9 | `run unit / WH-09 a down-only unit skips on every down PASSED` | pass |
| C10 | `run unit / WH-10 the fast-forward key seeks forward once per press PASSED` | pass |
| C11 | `run unit / WH-11 the rewind key seeks back once per press PASSED` | pass |
| C12 | `walk - DHU: card do painel mostra play/pausa, anterior e próximo como antes; o diff não toca em playbackState(` | pass (Walked) |
| C13 | `run unit / WH-E1 an up without a down does nothing PASSED` | pass |
| C14 | `run unit / WH-E2 other keys are left to the session PASSED` | pass |
| C15 | `run unit / WH-06 a repeat or long-press down with no plain down before starts the hold PASSED` | pass |
| C16 | `run unit / WH-08 a second down after the 3 s stop still skips at once PASSED` | pass |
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
