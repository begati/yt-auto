# Smooth Scroll Specification

**Approved**: 2026-12-10 - user: "aprovado, sem os chips"

## Problem Statement

Pedido do usuário: "faça a tela de rolagem da home, playlist e outras do youtube rolar de forma mais suave, é muito
seco hoje, só rola enquanto meu dedo desliza na tela." Hoje a tela do carro só move a página em `onScroll`
(`webView.scrollBy` a cada movimento do dedo). O app não implementa `SurfaceCallback.onFling`, que o host chama quando
o dedo sai da tela ainda em movimento, então a página para no instante em que o dedo levanta.

## Goals

- [ ] Uma passada rápida na vertical, ao soltar, continua rolando a página e desacelera até parar, como num celular.
- [ ] Arrastar devagar, tocar e o arrastar de busca no vídeo continuam como hoje.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Inércia na faixa de filtros (chips) ao passar de lado | user: "aprovado, sem os chips" |
| Inércia no modo cursor (pan, issue #16) | Cursor ainda não commitado; outra feature |
| Ajuste de física pelo usuário (velocidade, atrito) nas configurações | Pedido não pede; física é a do próprio WebView |
| Rolagem por botão/rotary (dpad) | Pedido fala do dedo deslizando |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Física da inércia | `android.widget.OverScroller` (mesma física das listas do Android) com a velocidade do host, um `scrollBy` por frame | Mudou no build: `WebView.flingScroll` não para com novo arraste, toque sintético nem `scrollTo` em JS (medido no emulador em 2026-12-10), e AC 4 e 7 exigem parar | y - user: "aprovado, sem os chips" |
| Ajuste da força | Um multiplicador de velocidade numa constante, começando em 1, calibrado no DHU | Velocidade do host pode vir fraca ou forte demais na tela de 800x480 | y - user: "aprovado, sem os chips" |
| Host sem `onFling` | Mudou depois do teste no carro: uma pausa nos `onScroll` (1,5 vez o maior intervalo recente, de 40 a 100 ms; antes 100 ms fixos, que o usuário sentiu como travada ao soltar em 2026-12-11) conta como o dedo saindo e a página rola com a velocidade do próprio arraste (`dragVelocity`, 500 a 8000 px/s); o gesto segue aberto, e o dedo que volta a mexer para a inércia e continua o arraste | O carro real do usuário não mandou `onFling` e a inércia não apareceu (2026-12-10); antes a escolha era ficar sem inércia | y - user: "testei no meu celular e não vi nenhuma rolagem por inercia" |
| Toque durante a inércia | Para a rolagem; se o toque também abre o item é o que o WebView decidir (como o Chrome) | Toque já chega ao WebView como DOWN/UP | y - user: "aprovado, sem os chips" |
| Sentido da inércia | Sinal do movimento recente do arraste (`recentDy`: cada `onScroll` vale o dobro do anterior). Antes: soma, que errava numa virada dentro do gesto; depois último `onScroll`, que uma tremida de 2 px ao soltar invertia (achados do Verifier); força = módulo da velocidade do host | No emulador o host mandou sinal trocado para a mesma passada (+2222 e -6562 px/s para cima) | y - medido; força e sentido seguem o pedido |
| Fim do arraste | `onFling` encerra o arraste na hora (antes esperava 300 ms sem `onScroll`), menos na busca, que mantém os 300 ms para o tempo de partida da página chegar (achado do Verifier) | Sem isso um arraste logo após a passada era lido como o mesmo gesto e não parava a inércia | y - medido |
| Página do vídeo | Passada vertical também tem inércia (rola sugestões e comentários) | Mesma página rolável; busca só acontece na passada de lado | y - user: "aprovado, sem os chips" |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: Passada rápida continua rolando ⭐ MVP

**User Story**: Como motorista parado, quero dar uma passada rápida na home, numa playlist ou em qualquer lista do YouTube e ver a lista seguir rolando, para chegar longe sem arrastar várias vezes.

**Why P1**: É o pedido.

**Acceptance Criteria**:

1. WHEN o host manda `onFling` depois de uma passada vertical fora do vídeo THEN the app SHALL rolar a página no mesmo sentido da passada além do ponto onde o dedo saiu, desacelerando até parar
2. WHEN o host manda `onFling` depois de uma passada vertical na página do vídeo THEN the app SHALL rolar a página no mesmo sentido da passada além do ponto onde o dedo saiu
3. WHEN o dedo levanta de um arraste lento (abaixo de 500 px/s) sem o host mandar `onFling` THEN the app SHALL deixar a página onde o dedo parou
4. WHEN o driver arrasta de novo durante a inércia THEN the app SHALL parar a inércia e a página SHALL seguir o dedo

**Independent Test**: no DHU, passada rápida para cima na home; após soltar, duas capturas com 300 ms de diferença mostram a página em posições diferentes e a rolagem final passa da distância do arraste.

---

### P1: O resto continua igual ⭐ MVP

**User Story**: Como motorista, quero que tocar, buscar no vídeo e rolar os chips continuem exatamente como hoje.

**Why P1**: Inércia no lugar errado faz pular o vídeo ou a página sem querer.

**Acceptance Criteria**:

5. IF o arraste que termina em `onFling` estava buscando no vídeo (passada de lado no player) THEN the app SHALL não rolar a página
6. IF o arraste que termina em `onFling` estava rolando os chips THEN the app SHALL não rolar a página
7. WHEN o driver toca a tela durante a inércia THEN the app SHALL parar a rolagem

**Independent Test**: no DHU, passada de lado no vídeo busca e a página não se move depois de soltar.

---

## Edge Cases

- WHEN a inércia chega ao fim ou ao topo da página THEN the app SHALL parar ali, sem passar do limite
- IF a tela do carro fecha durante a inércia THEN the app SHALL não falhar
- IF o host manda `onFling` sem arraste vertical antes THEN the app SHALL não rolar a página
- IF o arraste foi mais de lado que vertical THEN the app SHALL não rolar a página no `onFling`
- WHEN a inércia chega ao topo ou ao fim THEN the app SHALL encerrá-la ali, e um toque logo depois SHALL abrir o item
- IF o host não manda `onFling` (num carro real não mandou) THEN the app SHALL tratar uma pausa de 1,5 vez o maior dos últimos intervalos entre `onScroll` (de 40 a 100 ms) como o dedo saindo e rolar com a velocidade dos últimos 100 ms do arraste (janela de ao menos 30 ms, no máximo 8000 px/s); abaixo de 500 px/s, sem inércia
- WHEN o dedo para no meio do arraste sem o host mandar `onFling` e volta a mexer THEN the app SHALL parar a inércia e continuar o mesmo arraste, sem virar busca no vídeo

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| SS-01 | P1 passada (AC 1) | Execute | Implementing |
| SS-02 | P1 passada (AC 2) | Execute | Implementing |
| SS-03 | P1 passada (AC 3) | Execute | Implementing |
| SS-04 | P1 passada (AC 4) | Execute | Implementing |
| SS-05 | P1 resto (AC 5) | Execute | Implementing |
| SS-06 | P1 resto (AC 6) | Execute | Implementing |
| SS-07 | P1 resto (AC 7) | Execute | Implementing |

**Coverage:** 7 total, 7 mapped to checks, 0 unmapped

## Sources

- Pedido do usuário (2026-12-10), citado no Problem Statement
- `androidx.car.app.SurfaceCallback.onFling(velocityX, velocityY)` - chamado pelo host em Car API >= 2
- `YoutubeScreen.onScroll` - rolagem atual, só durante o arraste

---

## Success Criteria

- [ ] No DHU, passada rápida na home rola mais que o arraste e para sozinha.
- [ ] No DHU, passada de lado no vídeo busca sem mover a página.

---

## Checks

**Build**: `./gradlew assembleDebug`
**Run unit**: `./gradlew testDebugUnitTest --rerun --tests dev.begati.youtubeauto.SmoothScrollTest`

Execution plan (tasks implicit): 1. regra pura `pageFlingY` + `SmoothScrollTest` (`Gestures.kt`) - `feat(gestures): add the page fling rule`; 2. `onFling` com `OverScroller` na tela do carro, parada no arraste e no toque (`YoutubeScreen.kt`) - `feat(car): keep the page scrolling after a swipe`.

**C1** - Passada vertical para cima fora do vídeo rola a página para baixo com a força do host, seja qual for o sinal dele (SS-01, AC 1)
Proof: run unit | SS-01 a fast swipe up off a video keeps the page going down at the host's speed PASSED

**C2** - Passada para baixo rola a página para cima (SS-01, AC 1)
Proof: run unit | SS-01 a fast swipe down keeps the page going up PASSED

**C3** - Passada vertical na página do vídeo não é busca e tem inércia (SS-02, AC 2)
Proof: run unit | SS-02 a vertical swipe on the video page flings too PASSED

**C4** - Arraste que buscava no vídeo não gera inércia (SS-05, AC 5)
Proof: run unit | SS-05 no fling after a drag that sought the video PASSED

**C5** - Arraste nos chips não gera inércia (SS-06, AC 6)
Proof: run unit | SS-06 no fling after a drag that scrolled the chips PASSED

**C6** - `onFling` sem arraste vertical não rola (edge case)
Proof: run unit | edge no fling when the drag never moved the page vertically PASSED

**C13** - Arraste que vira no meio segue o último sentido do dedo (SS-01, AC 1)
Proof: run unit | SS-01 a drag that turns back flings the way the finger went last PASSED

**C14** - Arraste mais de lado, com tremida vertical, não gera inércia (edge case)
Proof: run unit | edge no fling after a mostly sideways drag with a little vertical jitter PASSED

**C16** - Tremida de 2 px ao soltar não inverte a inércia (SS-01, AC 1)
Proof: run unit | SS-01 a small jitter as the finger lifts does not flip the fling PASSED

**C17** - Sem `onFling`, a velocidade vem dos últimos 100 ms do arraste, nos dois sentidos (edge case)
Proof: run unit | no onFling the drag's last 100 ms give its speed PASSED

**C18** - Sem `onFling`, dedo que desacelera antes de soltar dá inércia fraca (edge case)
Proof: run unit | no onFling a finger that slowed down before lifting gives a slow fling PASSED

**C19** - Sem `onFling`, arraste com menos de dois eventos não tem velocidade (edge case)
Proof: run unit | no onFling one event or none gives no speed PASSED

**C21** - Sem `onFling`, dois eventos a poucos ms um do outro não viram velocidade enorme; teto de 8000 px/s (edge case)
Proof: run unit | no onFling a burst of two events a few ms apart does not read as a huge speed PASSED

**C23** - Sem `onFling`, arraste constante a 60 Hz espera só 40 ms até a inércia, não 100 ms (edge case)
Proof: run unit | no onFling a steady drag lifts after a short wait, not 100 ms PASSED

**C24** - Sem `onFling`, host em rajadas espera além dos próprios intervalos (edge case)
Proof: run unit | no onFling a host that delivers in bursts waits past its gaps PASSED

**C25** - Sem `onFling`, arraste com menos de três eventos espera os 100 ms (edge case)
Proof: run unit | no onFling a drag of fewer than three events waits the full 100 ms PASSED

**C22** - No DHU, dedo que para no meio do arraste e volta a mexer para a inércia e segue o mesmo arraste (edge case)
Proof: walk - `input motionevent` DOWN, MOVEs rápidos, pausa de 150 ms, MOVEs: log mostra a inércia começar e parar no MOVE seguinte, sem busca

**C20** - No DHU, sem `onFling` passada rápida rola e arraste lento não (edge case)
Proof: walk - log de `onFling` e da velocidade própria: passadas de 45 ms rolam mesmo sem `onFling`; arrastes de 1500 ms não rolam

**C15** - No DHU, inércia que chega ao topo termina ali e um toque logo depois abre o item (edge case)
Proof: walk - `scrollTo(0,400)`, passada rápida para baixo e `tap` 0,5 s depois: a inércia para no topo e a URL vira `/watch`

**C7** - No DHU, passada rápida na home segue rolando e desacelera depois de soltar (SS-01, AC 1)
Proof: walk - `scrollY` a cada 50 ms via CDP depois de `input -d <display> swipe` rápido: continua mudando após o fim do arraste, em passos cada vez menores

**C8** - No DHU, passada vertical na página do vídeo segue rolando (SS-02, AC 2)
Proof: walk - mesma medição em `/watch`

**C9** - No DHU, arraste lento (abaixo de 500 px/s) para onde o dedo parou (SS-03, AC 3)
Proof: walk - `swipe` de 600 ms: `scrollY` para no fim do arraste

**C10** - No DHU, arraste novo durante a inércia a para e a página segue o dedo (SS-04, AC 4)
Proof: walk - passada rápida para cima e, 250 ms depois, arraste lento para baixo: `scrollY` para de crescer e passa a diminuir

**C11** - No DHU, passada de lado no player busca e a página não se move depois de soltar (SS-05, AC 5)
Proof: walk - `/watch`, swipe rápido de lado no player: `scrollY` igual antes e depois, tempo do vídeo mudou

**C12** - No DHU, toque durante a inércia para a rolagem sem abrir item (SS-07, AC 7)
Proof: walk - `tap` no fifo durante a inércia: `scrollY` para e a URL continua a mesma

---

## Handoff

**Settled mid-build:** none
**Dispatched:** Verifier at HEAD 3b87438 (diff c7cab2f..3b87438) - returned; no screens sub-agent (no capture); Verifier round 3 at HEAD 164722a (diff 6db6131..164722a, the no-onFling fallback C17-C20) - returned, 3 findings fixed in 8dca4c8
**Walked:** 2026-12-10, orchestrator, AVD youtube_auto_test + DHU 800x480, debug build of HEAD 04c9097 (no uncommitted cursor code). Reach: Início with the feed grown to ~5800 px (`scrollTo` bottom 5x over CDP), drags with `adb shell input -d 5 swipe` (display 5 = gearhead/ktb 800x400), taps on the fifo, `scrollY` sampled every 50 ms over CDP. Synthetic swipes of 40-60 ms make the host send `onFling` about half the time; runs without it are discarded. C7: swipe 360->60 in 45 ms, `scrollY` 1500 -> drag ends ~1800 -> keeps going to 3718 in shrinking steps; swipe down goes back to 0 and stops at the top. C9: 600 ms drag, `scrollY` stops at 1681 when the drag ends. C10: fling then a slow drag down 250 ms later: `scrollY` stops growing (3671, 1799, 3180) and decreases with the finger, 3 of 3. C12: fling then `tap 200 200`: `scrollY` stops early (2470, 3108, 3579, 3570 against ~3700 untouched) and the URL stays `/`, 4 of 4; with no fling the same tap opens the video, as before. C8: on `/watch` (video fills the screen, page 2192 px) swipe up 300->60 in 45 ms: `scrollY` 0 -> 260 drag -> 1326. C11: on `/watch` swipe 200->600 sideways in 60 ms: video time 24 s -> 3092 s, `scrollY` stays 0. Round 2 (after the Verifier, build of the fix without the cursor code, plus a log): C15: `scrollTo(0,400)`, swipe 60->360 in 45 ms, `tap 200 150` 0.5 s later: the fling ends after 2-4 frames at the top (`canScrollVertically` false) and the URL becomes `/watch`, 3 of 3 runs that flung; before the fix the same tap did nothing 3 of 3 (the WebView's View `scrollY` went to -1777 while the page sat at 0). C7 again: 1500 -> 5379 and 6013; C10 again: stops and follows the finger 3 of 3; C12 again: stops, URL `/`, 3 of 3. After `recentDy`: swipe up from 2500 goes on to 4378 and 5476 (page end), swipe down to 948. Round 3 (real car showed no inertia; its host sent no onFling): debug build of 3191191 with a log, home: 4 swipes of 45 ms all flung, 1 by onFling and 3 by the drag's own speed (4197-4444 px/s); 2 drags of 1500 ms (~65 px/s) did not fling (C20). Round 4 (after the Verifier, debug build of 8dca4c8 with a log): `adb shell 'input -d 5 motionevent DOWN 400 340; MOVE 400 300; MOVE 400 240; MOVE 400 160; sleep 0.15; MOVE 400 170; MOVE 400 200; MOVE 400 230; sleep 1; UP'`: lift at 3528 px/s flung, the next MOVE (dy -13) stopped it and the same drag went on (`seeking=false`, no new gesture), C22; the 1 s hold then flung at -923 px/s, the known ceiling (ponytail comment in `lift`). C9 holds for slow drags only (AC 3 reworded). Round 5 (user felt a freeze between lifting and the fling in the car, 2026-12-11; debug build of the liftDelay change with a log): `input -d 6 motionevent` DOWN, 10 MOVEs, UP on the home (ktb is display 6 now), events ~33 ms apart: the wait settled at 49-55 ms and the lift fired 52-55 ms after the last scroll (was 100), no lift mid-drag in 2 logged drags.
