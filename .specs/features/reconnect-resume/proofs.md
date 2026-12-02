# reconnect-resume proofs

**HEAD**: 825f5dc
**Tree**: clean
**Shell**: /bin/sh
**Result**: 14 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `run resume / ReconnectResumeTest > RRES-01 the option exists and is off by default PASSED` | pass |
| C2 | `run resume / ReconnectResumeTest > RRES-02 off, a disconnect forgets the page and the position PASSED` | pass |
| C3 | `run resume / ReconnectResumeTest > RRES-03 on, a disconnect keeps the page and the position PASSED` | pass |
| C4 | `run resume / ReconnectResumeTest > RRES-04 on, the car opens the previous video at its position PASSED` | pass |
| C5 | `run resume / UiPolishTest > PSET-01 phone groups and order PASSED` | pass |
| C6 | `run resume / UiPolishTest > CSET-01 car settings are quality speed captions navigation PASSED` | pass |
| C7 | `run resume / I18nTest > all languages have the same strings as English PASSED` | pass |
| C9 | `run resume / ReconnectResumeTest > RRES-07 the value at the disconnect decides PASSED` | pass |
| C8 | `walk - DHU 800x480 no emulador: ligar a opção nos ajustes do carro, vídeo tocando, fechar e reabrir o DHU: mes` | pass (Walked) |
| C10 | `run resume / UiPolishTest > PSET-02 every phone setting has its icon PASSED` | pass |
| C11 | `run resume / UiPolishTest > PSET-03 every switch has its summary PASSED` | pass |
| C12 | `run resume / ReconnectResumeTest > RRES-05 the phone row reads the spec's words in Portuguese PASSED` | pass |
| C13 | `walk - DHU 800x480 no emulador: opção ligada, vídeo tocando, DHU fechado: dumpsys media_session ainda com a de` | pass (Walked) |
| Build | `./gradlew assembleDebug` | pass |

## Output

`Run resume` - exit 0

```

UiPolishTest > PSET-04 keys and defaults unchanged PASSED

UiPolishTest > sideways drag off a video scrolls the chip bar PASSED

UiPolishTest > NAV-06 aspect cycles Ajustar, Preencher, Esticar and saves PASSED

UiPolishTest > SIGN-04 banner shows only while signed out and not closed PASSED

UiPolishTest > CSET-01 car settings are quality speed captions navigation PASSED

UiPolishTest > NAV-03 home menu lists the four pages with icons PASSED

BUILD SUCCESSFUL in 1s
24 actionable tasks: 1 executed, 23 up-to-date
```
