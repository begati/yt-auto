# row-snap proofs

**HEAD**: bf9aff8
**Tree**: clean
**Shell**: /bin/sh
**Result**: 18 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `run unit / SNAP-01 a fling down the page stops with a row where the first row sits at the top PASSED` | pass |
| C2 | `run unit / SNAP-01 the stop is in surface px at another density PASSED` | pass |
| C3 | `run unit / SNAP-02 a fling up the page stops at a row PASSED` | pass |
| C4 | `run unit / SNAP-02 a fling up near the top stops at the top of the page PASSED` | pass |
| C5 | `run unit / SNAP-03 a weak fling still goes to the next row PASSED` | pass |
| C6 | `run unit / SNAP-04 a strong fling stops at the row nearest where it would stop PASSED` | pass |
| C7 | `run unit / SNAP-05 no snap off the home PASSED` | pass |
| C8 | `run unit / SNAP-07 no snap when the rows cannot be read PASSED` | pass |
| C9 | `run unit / edge a row past the page's end stops at the end PASSED` | pass |
| C10 | `run unit / edge a weak fling from a row never stays put PASSED` | pass |
| C11 | `run unit / edge no row further down frees the fling PASSED` | pass |
| C15 | `run unit / SNAP-01 a hidden ad cell is not a row PASSED` | pass |
| C16 | `run unit / edge a fling down never moves the page up PASSED` | pass |
| C17 | `run unit / SNAP-05 only the home reads rows PASSED` | pass |
| C12 | `walk - CDP depois de cada passada: algum ytm-rich-item-renderer/ytm-rich-section-renderer com getBoundingClien` | pass (Walked) |
| C13 | `walk - passada em /results: para onde a física manda` | pass (Walked) |
| C14 | `walk - passada e arraste lento 250 ms depois: scrollY para e segue o dedo; passada e tap: para, URL igual` | pass (Walked) |
| Build | `./gradlew assembleDebug` | pass |

## Output

`Run unit` - exit 0

```

RowSnapTest > SNAP-05 only the home reads rows PASSED

RowSnapTest > SNAP-07 no snap when the rows cannot be read PASSED

RowSnapTest > edge a row past the page's end stops at the end PASSED

RowSnapTest > SNAP-01 the stop is in surface px at another density PASSED

RowSnapTest > edge no row further down frees the fling PASSED

RowSnapTest > SNAP-04 a strong fling stops at the row nearest where it would stop PASSED

BUILD SUCCESSFUL in 1s
24 actionable tasks: 1 executed, 23 up-to-date
```
