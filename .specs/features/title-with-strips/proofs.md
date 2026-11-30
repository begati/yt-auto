# title-with-strips proofs

**HEAD**: be76f64
**Tree**: clean
**Shell**: /bin/sh
**Result**: 7 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `run unit / TitleWithStripsTest > TWS-05 a visible area inside the stable one means the car strips are up PASSE` | pass |
| C2 | `run unit / TitleWithStripsTest > TWS-05 an area past the stable one, no area or a split view mean no strips PA` | pass |
| C6 | `run unit / TitleWithStripsTest > TWS-05 the page hears the strips state PASSED` | pass |
| C3 | `walk - DHU 800x480: um toque no vídeo: screenshot com barras e título; DevTools: yta-strips no <html> e o títu` | pass (Walked) |
| C4 | `walk - DHU 800x480: pausa pelo botão do carro, screenshot 15 s depois com barras e título` | pass (Walked) |
| C5 | `walk - DHU 800x480: próximo vídeo pelo botão do carro e espera as barras sumirem; DevTools nos 5 s seguintes a` | pass (Walked) |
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
