# Wheel Hold Tasks

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-spec-driven` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Design**: inline. Máquina de estados pura `WheelKeys` (sem Android: recebe DOWN/UP, código, `repeatCount`, long press; agenda um tick por função injetada; devolve as ações `NEXT`, `PREVIOUS`, `FORWARD`, `BACK`). A tela do carro liga `onMediaButtonEvent` a ela, o tick a um `Handler` e as ações aos scripts que já existem (`JS_NEXT`, `previousJs`, `jsSeekBy`). Nenhuma action nova no `PlaybackState`.
**Status**: Done
**Approved**: 2026-11-28 - user: "sim"
**Build**: `./gradlew assembleDebug`
**Run unit**: `./gradlew testDebugUnitTest --rerun --tests dev.begati.youtubeauto.WheelHoldTest`

---

## Test Coverage Matrix

> Generated from codebase, project guidelines, and spec - confirm before Execute. Guidelines found: `app/build.gradle.kts` (`testLogging`), specs anteriores (só JVM, sem Robolectric).

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Regra pura (`WheelKeys` em `YoutubeCarAppService.kt`) | unit | 1:1 com WH-01..11 e os dois edge cases | `app/src/test/java/dev/begati/youtubeauto/WheelHoldTest.kt` | `./gradlew testDebugUnitTest --rerun` |
| Ligação na sessão de mídia | none (walk) | Walk no emulador e no DHU | - | `./gradlew assembleDebug` |

## Gate Check Commands

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | Tarefas com testes unitários | `./gradlew testDebugUnitTest --rerun` |
| Build | Tarefas de wiring | `./gradlew assembleDebug && ./gradlew testDebugUnitTest --rerun` |

---

## Execution Plan

### Phase 1: Segurar no volante

```
T1 → T2
```

---

## Task Breakdown

### T1: Máquina de estados das teclas do volante

**What**: `internal class WheelKeys(schedule: (Long) -> Unit, cancel: () -> Unit, act: (Wheel) -> Unit)` com `key(down, code, repeat, longPress): Boolean` e `tick()`, e `internal enum class Wheel { NEXT, PREVIOUS, FORWARD, BACK }`; com `WheelHoldTest`.
**Where**: `app/src/main/java/dev/begati/youtubeauto/YoutubeCarAppService.kt`
**Depends on**: None
**Reuses**: constantes `KeyEvent.KEYCODE_MEDIA_*`
**Requirement**: WH-01, WH-02, WH-03, WH-04, WH-05, WH-06, WH-07, WH-08, WH-09, WH-10, WH-11

**Done when**:

- [x] Um teste por AC WH-01..11 e um por edge case, nome começando pelo ID
- [x] Gate check passes: `./gradlew testDebugUnitTest --rerun`
- [x] Test count: 13 testes novos passam, nenhum antigo some

**Tests**: unit
**Gate**: quick

**Commit**: `feat: add the steering-wheel hold rules`

---

### T2: Ligar as teclas do volante na tela do carro

**What**: `onMediaButtonEvent` do callback da tela passa o `KeyEvent` ao `WheelKeys` (tratado = `true`, senão `super`); tick num `Handler` do main looper, cancelado no `onDestroy`; ações para `JS_NEXT`, `previousJs(hasPrevious)`, `jsSeekBy(±10)`.
**Where**: `app/src/main/java/dev/begati/youtubeauto/YoutubeCarAppService.kt`
**Depends on**: T1
**Reuses**: `js()`, `JS_NEXT`, `previousJs`, `jsSeekBy`
**Requirement**: WH-01, WH-03, WH-10, WH-12

**Done when**:

- [x] Gate check passes: `./gradlew assembleDebug && ./gradlew testDebugUnitTest --rerun`
- [x] Walk no emulador e no DHU anotado em `## Handoff`

**Tests**: none
**Gate**: build

**Commit**: `feat: seek the car video while a wheel key is held`

---

## Checks

**C1** - DOWN e UP de próximo sem segurar abrem o próximo vídeo uma vez, sem avançar (WH-01, AC 1)
Proof: run unit | WH-01 a quick next tap skips once and never seeks PASSED

**C2** - DOWN e UP de anterior sem segurar fazem o anterior uma vez (WH-02, AC 2)
Proof: run unit | WH-02 a quick previous tap goes back once PASSED

**C3** - Próximo apertado 500 ms avança 10 s e repete a cada 500 ms (WH-03, AC 3)
Proof: run unit | WH-03 holding next seeks forward every 500 ms PASSED

**C4** - Anterior apertado 500 ms volta 10 s e repete a cada 500 ms (WH-04, AC 4)
Proof: run unit | WH-04 holding previous seeks back every 500 ms PASSED

**C5** - UP depois do segurar para e não troca de vídeo (WH-05, AC 5)
Proof: run unit | WH-05 releasing after a hold stops without skipping PASSED

**C6** - DOWN repetido ou com long press começa o segurar na hora (WH-06, AC 6)
Proof: run unit | WH-06 a repeat or long-press down starts the hold at once PASSED

**C7** - Segurar para depois de 3 s sem repeat nem UP (WH-07, AC 7)
Proof: run unit | WH-07 a hold with no sign of life stops after 3 s PASSED

**C8** - DOWN novo sem UP troca de vídeo na hora (WH-08, AC 8)
Proof: run unit | WH-08 a second down without an up skips at once PASSED

**C9** - Depois disso, cada DOWN troca na hora, sem segurar (WH-09, AC 9)
Proof: run unit | WH-09 a down-only unit skips on every down PASSED

**C10** - `FAST_FORWARD` avança 10 s uma vez por toque (WH-10, AC 10)
Proof: run unit | WH-10 the fast-forward key seeks forward once per press PASSED

**C11** - `REWIND` volta 10 s uma vez por toque (WH-11, AC 11)
Proof: run unit | WH-11 the rewind key seeks back once per press PASSED

**C12** - O card de mídia do Android Auto mostra os mesmos botões de antes (WH-12, AC 12)
Proof: walk - DHU: card do painel mostra play/pausa, anterior e próximo como antes; o diff não toca em `playbackState()` (o card completo de mídia o DHU não abre)

**C13** - UP sem DOWN é ignorado (edge case)
Proof: run unit | WH-E1 an up without a down does nothing PASSED

**C14** - Play e pausa seguem o caminho de hoje (edge case)
Proof: run unit | WH-E2 other keys are left to the session PASSED

**C15** - Um DOWN repetido ou com long press sem DOWN simples antes também começa o segurar (WH-06, AC 6; achado do Verifier)
Proof: run unit | WH-06 a repeat or long-press down with no plain down before starts the hold PASSED

**C16** - Um DOWN novo depois da trava de 3 s, sem UP, ainda troca de vídeo na hora (WH-08, AC 8; achado do Verifier)
Proof: run unit | WH-08 a second down after the 3 s stop still skips at once PASSED

---

## Handoff

**Settled mid-build:** user: "no final, se tudo ocorrer certo nos testes, pode lançar a versão nova no github, responder a issue também"
**Dispatched:** Verifier at 97347c2 (no screens sub-agent: no capture) - returned
**Walked:** 2026-11-28, emulador `youtube_auto_test` + DHU `m1-base`, posição lida em `dumpsys media_session` (sessão yt-auto).
- Vídeo "RTX 5070 Ti vs RX 9070 XT" aberto no DHU (toque 200,170 no Início).
- `input keyevent --longpress KEYCODE_MEDIA_NEXT` (DOWN, DOWN repetido com long press, UP): 11 s para 22 s, depois 34 s; mesmo vídeo. `--longpress KEYCODE_MEDIA_PREVIOUS`: 34 s para 26 s; mesmo vídeo.
- `input keyevent KEYCODE_MEDIA_FAST_FORWARD`: 30 s para 42 s; `--longpress KEYCODE_MEDIA_FAST_FORWARD`: 42 s para 53 s (um passo só); `KEYCODE_MEDIA_REWIND`: 53 s para 45 s.
- DHU `keycode media_next` (DOWN e UP juntos, como a roda Renault): trocou para "Hillsong Worship Station". Toque curto do emulador `KEYCODE_MEDIA_PREVIOUS` nessa live sem anterior: ficou no mesmo vídeo (reinício, sem efeito visível numa live).
- `KEYCODE_MEDIA_PAUSE`: PLAYING para PAUSED (caminho de hoje).
- Card do painel do DHU (toque 44,440): play, anterior, próximo, como antes.
