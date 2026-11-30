# video-title proofs

**HEAD**: 035af84
**Tree**: clean
**Shell**: /bin/sh
**Result**: 13 pass, 3 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `walk - DHU 800x480: screenshot com os controles à vista, título do vídeo acima de "m:ss / m:ss"; DevTools: tex` | pass (Walked) |
| C2 | `walk - DHU 800x480: o mesmo screenshot mostra o nome do canal; DevTools: texto igual a getVideoData().author` | pass (Walked) |
| C3 | `walk - DHU 800x480: screenshot sem os controles (alguns segundos sem toque) sem título nem canal` | pass (Walked) |
| C4 | `walk - DHU 800x480: vídeo de título longo; DevTools: altura do título = uma linha e o retângulo do bloco não c` | pass (Walked) |
| C5 | `walk - DHU 800x480: botão próximo do Android Auto, um toque: título do vídeo novo` | pass (Walked) |
| C6 | `walk - DHU 800x480 com "Bloquear anúncios" desligado até tocar um anúncio: screenshot com os controles e sem t` | pass (Walked) |
| C7 | `walk - DHU 800x480: "tela cheia ao abrir" desligada, um toque no player: sem o título do app; opção religada d` | pass (Walked) |
| C8 | `walk - DHU 800x480: abrir um vídeo e, depois, o próximo pelo botão do carro, sem tocar no vídeo: screenshot co` | pass (Walked) |
| C9 | `walk - DHU 800x480: pausa pelo botão do carro; screenshot 10 s depois com título e canal e sem a barra` | pass (Walked) |
| C10 | `walk - DHU 800x480: play pelo botão do carro depois da pausa do C9; screenshot 1 s depois sem título` | pass (Walked) |
| C11 | `walk - DHU 800x480: DevTools num título curto: fontSize 20 px (26 px com o zoom) e sem reticências; num título` | pass (Walked) |
| C12 | `run strips / VideoTitleTest > VTTL-12 a stopped video pins the car strips PASSED` | **no test ran** |
| C13 | `run strips / VideoTitleTest > VTTL-13 a playing video or a page without a video leaves the strips unpinned PAS` | **no test ran** |
| C14 | `run strips / VideoTitleTest > VTTL-14 hosts below car api 4 never get the flag PASSED` | **no test ran** |
| C15 | `walk - DHU 800x480: pausa pelo botão do carro, screenshot 15 s depois com as duas barras; play, screenshot 10 ` | pass (Walked) |
| Build | `./gradlew assembleDebug` | pass |

## Output

`Run strips` - exit 0

```
> Task :app:compileDebugKotlin UP-TO-DATE
> Task :app:javaPreCompileDebug UP-TO-DATE
> Task :app:compileDebugJavaWithJavac NO-SOURCE
> Task :app:bundleDebugClassesToRuntimeJar UP-TO-DATE
> Task :app:bundleDebugClassesToCompileJar UP-TO-DATE
> Task :app:compileDebugUnitTestKotlin UP-TO-DATE
> Task :app:preDebugUnitTestBuild UP-TO-DATE
> Task :app:javaPreCompileDebugUnitTest UP-TO-DATE
> Task :app:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :app:processDebugJavaRes UP-TO-DATE
> Task :app:processDebugUnitTestJavaRes UP-TO-DATE
> Task :app:testDebugUnitTest UP-TO-DATE

BUILD SUCCESSFUL in 904ms
24 actionable tasks: 24 up-to-date
```
