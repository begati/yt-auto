# file-split proofs

**HEAD**: 4f8229b
**Tree**: clean
**Shell**: /bin/sh
**Result**: 7 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `run split / SIZES OK` | pass |
| C2 | `run split / SAME CODE` | pass |
| C3 | `run unit / BUILD SUCCESSFUL` | pass |
| C4 | `run js / ℹ fail 0` | pass |
| C5 | `run split / UNTOUCHED` | pass |
| C6 | `walk - DHU 800x480: feed, um vídeo, um toque (controles e título), configurações do carro, rota no Maps pelo c` | pass (Walked) |
| Build | `./gradlew assembleDebug` | pass |

## Output

`Run split` - exit 0

```
SIZES OK
SAME CODE
UNTOUCHED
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
✔ ADS-02 Response.json drops the ad fields (1.274111ms)
✔ ADS-03 ytInitialPlayerResponse is stored without the ad fields (1.399406ms)
✔ ADS-04 other fields and ad-free responses stay intact (2.348128ms)
✔ ADS-05 with the flag off responses pass unchanged (2.179321ms)
✔ ADS-13 a nested playerResponse loses the ad fields, alone or inside a list (3.08977ms)
✔ EDGE non-object responses pass unchanged (2.368172ms)
✔ EDGE without yta the flag reads as on (1.01968ms)
ℹ tests 8
ℹ suites 0
ℹ pass 8
ℹ fail 0
ℹ cancelled 0
ℹ skipped 0
ℹ todo 0
ℹ duration_ms 96.153175
```
