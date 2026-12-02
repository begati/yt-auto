# reconnect-home proofs

**HEAD**: e52d98e
**Tree**: clean
**Shell**: /bin/sh
**Result**: 6 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `run reconnect / ReconnectHomeTest > RCON-01 a disconnect forgets the car page and the saved position PASSED` | pass |
| C2 | `run reconnect / ReconnectHomeTest > RCON-02 after a disconnect the car opens the chosen home page PASSED` | pass |
| C3 | `run reconnect / ReconnectHomeTest > RCON-04 a connected type keeps the car page and the saved position PASSED` | pass |
| C4 | `walk - DHU 800x480 no emulador: vídeo tocando; fechar e reabrir a tela do YT Auto sem desconectar (outro app e` | pass (Walked) |
| C5 | `walk - DHU 800x480 no emulador: depois de desligar e religar o carro, o card de mídia do painel (botão 44,440)` | pass (Walked) |
| Build | `./gradlew assembleDebug` | pass |

## Output

`Run reconnect` - exit 0

```
> Task :app:javaPreCompileDebugUnitTest UP-TO-DATE
> Task :app:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :app:processDebugJavaRes UP-TO-DATE
> Task :app:processDebugUnitTestJavaRes UP-TO-DATE

> Task :app:testDebugUnitTest

ReconnectHomeTest > RCON-01 a disconnect forgets the car page and the saved position PASSED

ReconnectHomeTest > RCON-04 a connected type keeps the car page and the saved position PASSED

ReconnectHomeTest > RCON-02 after a disconnect the car opens the chosen home page PASSED

BUILD SUCCESSFUL in 1s
24 actionable tasks: 1 executed, 23 up-to-date
```
