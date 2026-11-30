# Screen Split Tasks

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-spec-driven` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Design**: inline. Cada componente vira uma classe `internal` no próprio arquivo, que cria e guarda as suas views (no contexto da tela virtual do carro) e expõe só o que a tela chama. A `YoutubeScreen` cria cada um no `onSurfaceAvailable`, adiciona `view` ao frame na mesma ordem de hoje (a ordem define o que fica por cima) e troca o acesso aos campos por chamadas. Corpo dos métodos copiado sem mudar valores (dp, cores, tempos, textos).
**Status**: Done
**Approved**: 2026-11-30 - user: "sim"
**Build**: `./gradlew assembleDebug`
**Run unit**: `git diff --quiet bac3c20 HEAD -- app/src/test && ./gradlew testDebugUnitTest --rerun`

---

## Test Coverage Matrix

> Generated from codebase and spec - confirm before Execute. Guidelines: specs anteriores (só JVM, sem Robolectric); views do carro só se provam no DHU.

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Classes de painel e serviços (Views, LocationManager, rede) | none (walk) | Walk no DHU de cada painel; os testes JVM existentes não mudam e passam | - | `./gradlew assembleDebug && ./gradlew testDebugUnitTest --rerun` |

## Gate Check Commands

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Build | Toda tarefa (só wiring de views) | `./gradlew assembleDebug && ./gradlew testDebugUnitTest --rerun` |

---

## Execution Plan

### Phase 1: Componentes da tela do carro

```
T1 → T2 → T3 → T4 → T5 → T6 → T7 → T8 → T9
```

Sequencial: todas mexem na `YoutubeScreen`.

---

## Task Breakdown

### T1: Bolha do toque duplo em `SkipBubble`

**What**: Mover `skipView`, `skipMoon`, `skipLabel`, `skipIcon`, `skipText`, `skipTotal`, `skipAt`, `hideSkip`, `skipBubble()`, `showSkip()` para ``SkipBubble(ctx, ui)` com `view` e `show(skip, bounds, area)``; a `YoutubeScreen` passa a chamar a classe.
**Where**: `app/src/main/java/dev/begati/youtubeauto/SkipBubble.kt` (novo; a `YoutubeScreen.kt` só troca as chamadas)
**Depends on**: None
**Reuses**: o código atual da `YoutubeScreen`, copiado
**Requirement**: SCRN-01, SCRN-04

**Done when**:

- [x] Nenhum dos campos movidos sobra na `YoutubeScreen`
- [x] Gate check passes: `./gradlew assembleDebug && ./gradlew testDebugUnitTest --rerun`
- [x] Test count: 144 testes JVM, nenhum muda

**Tests**: none
**Gate**: build

**Commit**: `refactor: move the double-tap bubble to its own class`

---

### T2: Painel de arrastar em `DragPanel`

**What**: Mover `dragView`, `dragTime`, `dragDiff`, `dragFill`, `dragIndicator()`, `showDrag()` (o estado do gesto fica na tela) para ``DragPanel(ctx)` com `view`, `show(target, duration, start)` e `hide()``; a `YoutubeScreen` passa a chamar a classe.
**Where**: `app/src/main/java/dev/begati/youtubeauto/DragPanel.kt` (novo; a `YoutubeScreen.kt` só troca as chamadas)
**Depends on**: T1
**Reuses**: o código atual da `YoutubeScreen`, copiado
**Requirement**: SCRN-01, SCRN-04

**Done when**:

- [x] Nenhum dos campos movidos sobra na `YoutubeScreen`
- [x] Gate check passes: `./gradlew assembleDebug && ./gradlew testDebugUnitTest --rerun`
- [x] Test count: 144 testes JVM, nenhum muda

**Tests**: none
**Gate**: build

**Commit**: `refactor: move the drag seek panel to its own class`

---

### T3: Card de curva em `NavCard`

**What**: Mover `navView`, `navCard`, `navIcon`, `navBadge`, `navDistance`, `navText`, `shownTurn`, `navOverlay()`, `showNav()` para ``NavCard(ctx)` com `view` e `show(instruction?)``; a `YoutubeScreen` passa a chamar a classe.
**Where**: `app/src/main/java/dev/begati/youtubeauto/NavCard.kt` (novo; a `YoutubeScreen.kt` só troca as chamadas)
**Depends on**: T2
**Reuses**: o código atual da `YoutubeScreen`, copiado
**Requirement**: SCRN-01, SCRN-04

**Done when**:

- [x] Nenhum dos campos movidos sobra na `YoutubeScreen`
- [x] Gate check passes: `./gradlew assembleDebug && ./gradlew testDebugUnitTest --rerun`
- [x] Test count: 144 testes JVM, nenhum muda

**Tests**: none
**Gate**: build

**Commit**: `refactor: move the turn card to its own class`

---

### T4: Painel da contagem de fim em `EndPanel`

**What**: Mover `endView`, `endText`, `endPanel`, `endFill`, `endIndicator()`, `placeEnd()` (a regra e o `goHome` ficam na tela) para ``EndPanel(ctx)` com `view`, `start(ms)`, `stop()` e `place(overCover)``; a `YoutubeScreen` passa a chamar a classe.
**Where**: `app/src/main/java/dev/begati/youtubeauto/EndPanel.kt` (novo; a `YoutubeScreen.kt` só troca as chamadas)
**Depends on**: T3
**Reuses**: o código atual da `YoutubeScreen`, copiado
**Requirement**: SCRN-01, SCRN-04

**Done when**:

- [x] Nenhum dos campos movidos sobra na `YoutubeScreen`
- [x] Gate check passes: `./gradlew assembleDebug && ./gradlew testDebugUnitTest --rerun`
- [x] Test count: 144 testes JVM, nenhum muda

**Tests**: none
**Gate**: build

**Commit**: `refactor: move the end countdown panel to its own class`

---

### T5: Dica de gestos em `GestureHint`

**What**: Mover `hintView`, `hideHint`, `gestureHint()`, `showHint()` (o `hintShown` e a regra ficam na tela) para ``GestureHint(ctx, ui)` com `view`, `show()` e `hide()``; a `YoutubeScreen` passa a chamar a classe.
**Where**: `app/src/main/java/dev/begati/youtubeauto/GestureHint.kt` (novo; a `YoutubeScreen.kt` só troca as chamadas)
**Depends on**: T4
**Reuses**: o código atual da `YoutubeScreen`, copiado
**Requirement**: SCRN-01, SCRN-04

**Done when**:

- [x] Nenhum dos campos movidos sobra na `YoutubeScreen`
- [x] Gate check passes: `./gradlew assembleDebug && ./gradlew testDebugUnitTest --rerun`
- [x] Test count: 144 testes JVM, nenhum muda

**Tests**: none
**Gate**: build

**Commit**: `refactor: move the gesture hint to its own class`

---

### T6: Capa do só áudio em `AudioCover`

**What**: Mover `cover`, `coverArt`, `coverTitle`, `audioCover()` e a parte de desenho de `updateCover()` para ``AudioCover(ctx)` com `view`, `visible`, `setMeta(title, art)``; a `YoutubeScreen` passa a chamar a classe.
**Where**: `app/src/main/java/dev/begati/youtubeauto/AudioCover.kt` (novo; a `YoutubeScreen.kt` só troca as chamadas)
**Depends on**: T5
**Reuses**: o código atual da `YoutubeScreen`, copiado
**Requirement**: SCRN-01, SCRN-05

**Done when**:

- [x] Nenhum dos campos movidos sobra na `YoutubeScreen`
- [x] Gate check passes: `./gradlew assembleDebug && ./gradlew testDebugUnitTest --rerun`
- [x] Test count: 144 testes JVM, nenhum muda

**Tests**: none
**Gate**: build

**Commit**: `refactor: move the audio-only cover to its own class`

---

### T7: SponsorBlock em `SponsorSkip`

**What**: Mover `sbId`, `sbSegments`, `sbSkipped`, `skipSponsors()` para ``SponsorSkip(js)` com `onTime(id, seconds)``; a `YoutubeScreen` passa a chamar a classe.
**Where**: `app/src/main/java/dev/begati/youtubeauto/SponsorSkip.kt` (novo; a `YoutubeScreen.kt` só troca as chamadas)
**Depends on**: T6
**Reuses**: o código atual da `YoutubeScreen`, copiado
**Requirement**: SCRN-01, SCRN-04

**Done when**:

- [x] Nenhum dos campos movidos sobra na `YoutubeScreen`
- [x] Gate check passes: `./gradlew assembleDebug && ./gradlew testDebugUnitTest --rerun`
- [x] Test count: 144 testes JVM, nenhum muda

**Tests**: none
**Gate**: build

**Commit**: `refactor: move the SponsorBlock skips to their own class`

---

### T8: GPS do só áudio em `SpeedWatch`

**What**: Mover `moving`, `lastFix`, `speedListener`, `listenSpeed()`, `stopSpeed()` para ``SpeedWatch(ctx, onChange)` com `moving`, `start()` e `stop()``; a `YoutubeScreen` passa a chamar a classe.
**Where**: `app/src/main/java/dev/begati/youtubeauto/SpeedWatch.kt` (novo; a `YoutubeScreen.kt` só troca as chamadas)
**Depends on**: T7
**Reuses**: o código atual da `YoutubeScreen`, copiado
**Requirement**: SCRN-01, SCRN-05

**Done when**:

- [x] Nenhum dos campos movidos sobra na `YoutubeScreen`
- [x] Gate check passes: `./gradlew assembleDebug && ./gradlew testDebugUnitTest --rerun`
- [x] Test count: 144 testes JVM, nenhum muda

**Tests**: none
**Gate**: build

**Commit**: `refactor: move the GPS speed watch to its own class`

---

### T9: Regras puras e constantes fora do arquivo da tela

**What**: Mover `playToggleShown`, `mapStrip`, `stripsPinned`, `previousJs`, `endCountdownDue`, `earlyNextDue` e `GESTURE_HINT_SESSIONS` para `ScreenRules.kt`, `PANEL_*` e `View.dp` para `Panels.kt`, e `Geometry` com a leitura do JSON (`parseGeometry`) para `Gestures.kt`. Achado no build: depois do T8 a `YoutubeScreen.kt` tinha 800 linhas (a classe 707), acima das 750 do AC 2.
**Where**: `app/src/main/java/dev/begati/youtubeauto/ScreenRules.kt` (novo; `Panels.kt` e `Gestures.kt` recebem o resto)
**Depends on**: T8
**Reuses**: o código atual, copiado
**Requirement**: SCRN-02

**Done when**:

- [x] `YoutubeScreen.kt` com no máximo 750 linhas
- [x] Gate check passes: `./gradlew assembleDebug && ./gradlew testDebugUnitTest --rerun`
- [x] Test count: 144 testes JVM, nenhum muda

**Tests**: none
**Gate**: build

**Commit**: `refactor: move the car screen's pure rules out of its file`

---

## Checks

**Run unit**: `git diff --quiet bac3c20 HEAD -- app/src/test && ./gradlew testDebugUnitTest --rerun`

**Run js**: `git diff --quiet bac3c20 HEAD -- app/src/test && node --test app/src/test/js/page_start.test.mjs`

**Run sizes**: `for f in SkipBubble DragPanel NavCard EndPanel GestureHint AudioCover SponsorSkip SpeedWatch; do grep -q "internal class $f(" app/src/main/java/dev/begati/youtubeauto/$f.kt || exit 1; done && ! grep -q -e skipView -e dragView -e navView -e endView -e hintView -e coverArt -e sbSegments -e speedListener app/src/main/java/dev/begati/youtubeauto/YoutubeScreen.kt && test $(wc -l < app/src/main/java/dev/begati/youtubeauto/YoutubeScreen.kt) -le 750 && echo "SCREEN SPLIT OK"`

**C1** - Componentes nos arquivos do mapa e a tela com no máximo 750 linhas (SCRN-01, SCRN-02; AC 1, 2)
Proof: run sizes | SCREEN SPLIT OK

**C2** - Testes JVM passam (SCRN-03, AC 3)
Proof: run unit | BUILD SUCCESSFUL

**C3** - Teste JS passa (SCRN-03, AC 3)
Proof: run js | ℹ fail 0

**C4** - Gestos, painéis, curva e SponsorBlock iguais no DHU (SCRN-04, AC 4)
Proof: walk - DHU 800x480: toque duplo nos dois lados (bolha e pulo de 10 s), arrastar (painel e busca), fim de vídeo (contagem e volta ao início), dica de gestos num primeiro vídeo, card de curva com rota no Maps, um trecho do SponsorBlock pulado; screenshots comparados com os de antes

**C5** - Capa do só áudio com o carro andando (SCRN-05, AC 5)
Proof: walk - DHU 800x480: "Só áudio" ligado, velocidade simulada no emulador acima de 2 m/s: capa com arte e título; parado abaixo de 0,5 m/s: capa some

## Handoff

**Settled mid-build:** agent, not the user: T9 added after T8 left `YoutubeScreen.kt` at 800 lines, over AC 2; told to the user in the report.
**Dispatched:** none
**Walked:** 2026-11-30, orchestrator, DHU 800x480 on the emulator (AVD youtube_auto_test), debug build at 8c3f385 (all 8 tasks), with a Maps route started on the phone (`google.navigation:` intent). C4: the gesture hint showed its three rows at the bottom on the first video after resetting `gestureHints` to 0 (screenshot w_hint), with the turn card "Iniciando trajeto..." top left; a double tap right (`tap` twice in one DHU write) showed the right half-moon with fast-forward and "10 s", a double tap left the left one with rewind (w_dt); `adb shell input -d 5 swipe 300 200 600 205 1800` on the car display showed the drag panel "7:31 / 31:52", "+6:59" and the track (w_drag); a seek to `duration - 2` with autoplay off showed "Voltando para Início" / "Toque para ir agora" with the bar emptying, and the page went to Início ~5 s later (w_end); on "f0KK_4AaqLQ" (SponsorBlock sponsor 49.04-69 s) a seek to 45 s played to 50.2 and jumped to 69.4 with the toast "Patrocínio pulado" (w_sb). C5: location granted, "Só áudio" on, four `adb emu geo fix` fixes at 20 knots covered the video with the art, "I Played GTA VI at 60 FPS" and "Só áudio enquanto dirige..." (w_cov1); four fixes at 0 knots brought the video back (w_cov2). Build and the 144 JVM tests green after every task. After T9 (40c7e4e, `Geometry` moved): a double tap right showed the bubble and "10 s", a drag showed "4:32 / 23:20" / "+4:16" (screenshot g), and a tap at x 400 on the visible bar [30, 356, 770, 400] seeked 457 s -> 701 s of 1400 s (the bar's middle).
