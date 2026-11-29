# Wheel Hold verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at 97347c2
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `WheelHoldTest.kt` `WH-01 a quick next tap skips once and never seeks` | yes - lista exata `[NEXT]` depois de 10 s, então um seek ou um segundo pulo falha. Pular no DOWN também passaria aqui, mas aí WH-05 falharia (segurar pularia) |
| C2 | `WheelHoldTest.kt` `WH-02 a quick previous tap goes back once` | yes - UP a 499 ms dá `[PREVIOUS]`; um limite de 400 ms viraria `BACK`. O "anterior de hoje" é `Wheel.PREVIOUS -> js(previousJs(hasPrevious))` (YoutubeCarAppService.kt:978), a mesma função do card (:995), camada walk pela matriz |
| C3 | `WheelHoldTest.kt` `WH-03 holding next seeks forward every 500 ms` | yes - nada a 499 ms, `FORWARD` a 500, 2 a 1000, 4 a 2000: prende limite e ritmo. O passo de 10 s fica na ligação (`jsSeekBy(10)`, :979), camada walk |
| C4 | `WheelHoldTest.kt` `WH-04 holding previous seeks back every 500 ms` | yes - `[BACK, BACK]` a 1000 ms; trocar a direção ou o ritmo falha. Limite de 499 ms só testado em next (mesmo código) |
| C5 | `WheelHoldTest.kt` `WH-05 releasing after a hold stops without skipping` | yes - lista exata `[FORWARD, FORWARD]` depois do UP e de mais 10 s: sem `NEXT` e sem seek extra |
| C6 | `WheelHoldTest.kt` `WH-06 a repeat or long-press down starts the hold at once` | yes para o caso testado (repeat/flag depois de um DOWN simples) - ignorar repeat ou flag daria `NEXT`/`PREVIOUS`. Não cobre repeat/flag como primeiro evento, que o código ignora - ver finding 2 |
| C7 | `WheelHoldTest.kt` `WH-07 a hold with no sign of life stops after 3 s` | yes - exatamente 6 seeks em 60 s, e 10 seeks em 5 s com repeats (repeat zera o contador) |
| C8 | `WheelHoldTest.kt` `WH-08 a second down without an up skips at once` | yes só para o segundo DOWN dentro de 3 s - com o segundo DOWN depois da trava 1 o código não pula - ver finding 1 |
| C9 | `WheelHoldTest.kt` `WH-09 a down-only unit skips on every down` | yes para DOWNs seguidos; mesma lacuna do C8 (a central só se revela se o segundo toque vier em menos de 3,5 s) |
| C10 | `WheelHoldTest.kt` `WH-10 the fast-forward key seeks forward once per press` | yes - repeat e flag ignorados, um `FORWARD` por DOWN novo; o +10 s é `jsSeekBy(10)` na ligação (:979) |
| C11 | `WheelHoldTest.kt` `WH-11 the rewind key seeks back once per press` | yes - um `BACK` com repeat ignorado; `jsSeekBy(-10)` na ligação (:980) |
| C12 | walk - DHU: card do painel com play/pausa, anterior e próximo (`**Walked:**` 2026-11-28, emulador `youtube_auto_test` + DHU `m1-base`) | yes - `git diff e314195..97347c2` só adiciona linhas; `playbackState()` e suas ações (:517-530) intocados |
| C13 | `WheelHoldTest.kt` `WH-E1 an up without a down does nothing` | yes - lista vazia, e um toque depois ainda pula (o UP solto não marca a central) |
| C14 | `WheelHoldTest.kt` `WH-E2 other keys are left to the session` | yes - `false` em DOWN e UP de PLAY; a ligação faz `wheel.key(...) \|\| super.onMediaButtonEvent(i)` (:992), então play/pausa seguem para `onPlay`/`onPause` |
| C15 | `WheelHoldTest.kt` `WH-06 a repeat or long-press down with no plain down before starts the hold` | yes - added for finding 2: flag or repeat as the first event gives `[FORWARD]` / `[BACK x3]`, the UP after it adds nothing |
| C16 | `WheelHoldTest.kt` `WH-08 a second down after the 3 s stop still skips at once` | yes - added for finding 1: six `FORWARD` then the second DOWN gives `NEXT` |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| Trava 2 não pega a central que só manda DOWN quando o segundo toque vem depois da trava 1: o segundo DOWN sem UP vira outro segurar de +60 s, em vez de trocar de vídeo (AC 8/9). Nessa central, todo toque espaçado mais de 3,5 s avança 60 s e nunca pula | exemplo do Verifier no HEAD: `down(NEXT); after(5000); down(NEXT); after(5000)` dá `[FORWARD x6]`, esperado `[NEXT]`. `tick()` chama `release()` na trava 1 (YoutubeCarAppService.kt:2520), que zera `pressed`, e o DOWN seguinte cai no `else` (novo segurar), não em `pressed != null` | lembrar que o último DOWN ficou sem UP: na trava 1 parar de avançar sem esquecer o DOWN (ex.: flag `stale = true` mantendo `pressed`, ou tratar `stale` como `pressed != null` no ramo do DOWN), e um teste WH-08 com o segundo DOWN depois de 3,5 s || 69cb50d - C16 |
| DOWN com `repeatCount > 0` ou `FLAG_LONG_PRESS` sem DOWN simples antes é ignorado: não segura, não pula, e o UP também é ignorado (AC 6 diz começar o segurar na hora) | exemplos do Verifier no HEAD: `down(NEXT, long = true)` dá `[]`, esperado `[FORWARD]`; `down(PREVIOUS, repeat = 3); after(1000)` dá `[]`. Ramo `repeated -> if (code == pressed)` (:2501-2503) com `pressed == null`. WH-06 só testa depois de um DOWN simples | no ramo `repeated`, com `pressed == null` e sem `downOnly`, fazer `pressed = code; hold()`; teste com flag/repeat como primeiro evento || 69cb50d - C15 |

Probed without a finding: exemplos do Verifier no HEAD (teste descartável, removido): UP a exatamente 500 ms depois de um `FORWARD` não pula (segurar já começou, conforme spec); `tick()` atrasado depois do UP não faz nada (`pressed == null`); repeats que chegam depois da trava 1 e o UP seguinte são ignorados (sem seek nem pulo extra). Apertar próximo e depois anterior sem soltar marca a central como só-DOWN até a tela fechar (segurar some na sessão) - é a leitura literal do AC 8, não uma quebra. Ligação: `wheelTick`, `wheel` e `ui` são inicializados antes de `session` (ordem de declaração ok); `flags and FLAG_LONG_PRESS != 0` é `(flags and X) != 0` em Kotlin; `teardown()` (:1485) cancela o tick no destroy e na troca de tamanho de surface, e no destroy a sessão volta para `idleCallback`, que não trata teclas (o `super` padrão chamaria `onSkipToNext` vazio) - nenhum tick sobrevive à tela. Um `teardown()` por troca de tamanho no meio de um segurar cancela o tick mas mantém `pressed`; o UP seguinte limpa normalmente. Sem WebView, `js()` é no-op como antes do diff. Retornar `true` para NEXT/PREVIOUS/FF/REWIND impede o `super` de também chamar `onSkipToNext` no DOWN, o que é necessário. O mapeamento `Wheel` -> JS e o passo de 10 s ficam na camada de ligação, que a matriz põe em walk (posição lida em `dumpsys media_session`).
