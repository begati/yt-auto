# smooth-scroll proofs

**HEAD**: cb4bf8b
**Tree**: clean
**Shell**: /bin/sh
**Result**: 26 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `run unit / SS-01 a fast swipe up off a video keeps the page going down at the host's speed PASSED` | pass |
| C2 | `run unit / SS-01 a fast swipe down keeps the page going up PASSED` | pass |
| C3 | `run unit / SS-02 a vertical swipe on the video page flings too PASSED` | pass |
| C4 | `run unit / SS-05 no fling after a drag that sought the video PASSED` | pass |
| C5 | `run unit / SS-06 no fling after a drag that scrolled the chips PASSED` | pass |
| C6 | `run unit / edge no fling when the drag never moved the page vertically PASSED` | pass |
| C13 | `run unit / SS-01 a drag that turns back flings the way the finger went last PASSED` | pass |
| C14 | `run unit / edge no fling after a mostly sideways drag with a little vertical jitter PASSED` | pass |
| C16 | `run unit / SS-01 a small jitter as the finger lifts does not flip the fling PASSED` | pass |
| C17 | `run unit / no onFling the drag's last 100 ms give its speed PASSED` | pass |
| C18 | `run unit / no onFling a finger that slowed down before lifting gives a slow fling PASSED` | pass |
| C19 | `run unit / no onFling one event or none gives no speed PASSED` | pass |
| C21 | `run unit / no onFling a burst of two events a few ms apart does not read as a huge speed PASSED` | pass |
| C23 | `run unit / no onFling a steady drag lifts after a short wait, not 100 ms PASSED` | pass |
| C24 | `run unit / no onFling a host that delivers in bursts waits past its gaps PASSED` | pass |
| C25 | `run unit / no onFling a drag of fewer than three events waits the full 100 ms PASSED` | pass |
| C22 | `walk - input motionevent DOWN, MOVEs rápidos, pausa de 150 ms, MOVEs: log mostra a inércia começar e parar no ` | pass (Walked) |
| C20 | `walk - log de onFling e da velocidade própria: passadas de 45 ms rolam mesmo sem onFling; arrastes de 1500 ms ` | pass (Walked) |
| C15 | `walk - scrollTo(0,400), passada rápida para baixo e tap 0,5 s depois: a inércia para no topo e a URL vira /wat` | pass (Walked) |
| C7 | `walk - scrollY a cada 50 ms via CDP depois de input -d <display> swipe rápido: continua mudando após o fim do ` | pass (Walked) |
| C8 | `walk - mesma medição em /watch` | pass (Walked) |
| C9 | `walk - swipe de 600 ms: scrollY para no fim do arraste` | pass (Walked) |
| C10 | `walk - passada rápida para cima e, 250 ms depois, arraste lento para baixo: scrollY para de crescer e passa a ` | pass (Walked) |
| C11 | `walk - /watch, swipe rápido de lado no player: scrollY igual antes e depois, tempo do vídeo mudou` | pass (Walked) |
| C12 | `walk - tap no fifo durante a inércia: scrollY para e a URL continua a mesma` | pass (Walked) |
| Build | `./gradlew assembleDebug` | pass |

## Output

`Run unit` - exit 0

```

SmoothScrollTest > no onFling a finger that slowed down before lifting gives a slow fling PASSED

SmoothScrollTest > edge no fling when the drag never moved the page vertically PASSED

SmoothScrollTest > SS-01 a small jitter as the finger lifts does not flip the fling PASSED

SmoothScrollTest > SS-06 no fling after a drag that scrolled the chips PASSED

SmoothScrollTest > SS-01 a fast swipe down keeps the page going up PASSED

SmoothScrollTest > no onFling the drag's last 100 ms give its speed PASSED

BUILD SUCCESSFUL in 1s
24 actionable tasks: 1 executed, 23 up-to-date
```
