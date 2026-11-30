# screen-split proofs

**HEAD**: 286430c
**Tree**: clean
**Shell**: /bin/sh
**Result**: 6 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `run sizes / SCREEN SPLIT OK` | pass |
| C2 | `run unit / BUILD SUCCESSFUL` | pass |
| C3 | `run js / ℹ fail 0` | pass |
| C4 | `walk - DHU 800x480: toque duplo nos dois lados (bolha e pulo de 10 s), arrastar (painel e busca), fim de vídeo` | pass (Walked) |
| C5 | `walk - DHU 800x480: "Só áudio" ligado, velocidade simulada no emulador acima de 2 m/s: capa com arte e título;` | pass (Walked) |
| Build | `./gradlew assembleDebug` | pass |

## Output

`Run sizes` - exit 0

```
SCREEN SPLIT OK
```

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

`Run js` - exit 0

```
✔ ADS-02 Response.json drops the ad fields (1.13813ms)
✔ ADS-03 ytInitialPlayerResponse is stored without the ad fields (1.059769ms)
✔ ADS-04 other fields and ad-free responses stay intact (1.355686ms)
✔ ADS-05 with the flag off responses pass unchanged (0.910378ms)
✔ ADS-13 a nested playerResponse loses the ad fields, alone or inside a list (1.462542ms)
✔ EDGE non-object responses pass unchanged (1.992496ms)
✔ EDGE without yta the flag reads as on (1.19575ms)
ℹ tests 8
ℹ suites 0
ℹ pass 8
ℹ fail 0
ℹ cancelled 0
ℹ skipped 0
ℹ todo 0
ℹ duration_ms 84.824857
```
