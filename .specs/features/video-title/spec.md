# Video Title Specification

**Approved**: 2026-11-30 - user: "aprovado, pode seguir"

## Problem Statement

No vídeo em tela cheia no carro, um toque mostra só a barra de progresso e o tempo: nada diz qual vídeo está tocando.
O pedido veio na issue #12: "Seria possível mostrar o título do vídeo atualmente em execução, ao clicar na tela?".
O player do m.youtube.com não tem título nos controles (o `player-top-controls` só traz autoplay, legendas e
configurações, e já fica escondido pela spec player-controls), então o app desenha o seu.

## Goals

- [ ] Com os controles do YouTube à vista no vídeo em tela cheia no carro, o motorista lê o título e o canal do vídeo.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Vídeo fora da tela cheia (opção "tela cheia ao abrir" desligada) | A página já mostra título e canal abaixo do player |
| Capa do "só áudio" | Já mostra o título (spec audio-only) |
| Tocar no título para abrir a descrição ou o canal | Não pedido |
| Mostrar autoplay, legendas e configurações do topo do YouTube | Continuam escondidos (spec player-controls) |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Onde fica | Embaixo, à esquerda, logo acima da linha do tempo ("0:33 / 21:16") | O topo esquerdo é do card de navegação e o direito das barras do Android Auto | y - user: "Embaixo, acima do tempo (Recomendado)" |
| O que mostra | Título e nome do canal | Pedido cita "nome ou outra info do vídeo" | y - user: "Título + canal (Recomendado)" |
| Quando aparece | Junto com os controles do YouTube: o elemento mora dentro de `.player-controls-content`, que aparece e some com a barra | Mesmo toque, mesmo tempo de exibição; sem timer próprio | n - default do agente |
| De onde vêm título e canal | `movie_player.getVideoData()` (`title`, `author`) | Lido por DevTools no DHU: "A ROCKSTAR TENTOU IMPEDIR..." / "UnLock Gamer" | n - default do agente |
| Durante anúncio | Nada aparece: só vale quando `getVideoData().video_id` é o `v` da URL | Durante o anúncio o player devolve os dados do anúncio; o padrão já usado no app para "só o vídeo da URL conta" | n - default do agente |
| Texto longo | Título em uma linha com reticências; canal em uma linha com reticências | Uma área fixa acima do tempo; não empurra a barra | n - default do agente |
| Mostrar sem toque | Também por 5 s no começo de cada vídeo e durante toda a pausa, sem a barra do YouTube | Pedido no meio do build: "seria bom que título e canal aparecessem por alguns segundos quando dá play em um vídeo, e ficasse na tela também enquanto pause fosse acionado" | y - user (mid-build) |
| Começo de cada vídeo | Quando o vídeo da URL começa a tocar pela primeira vez (abrir, próximo/anterior, autoplay, vindo do celular); retomar da pausa não conta | O título acabou de ficar na tela durante a pausa | y - user: "Só no começo de cada vídeo (Recomendado)" |
| Quanto tempo no começo | 5 s | Leitura de relance sem cobrir o vídeo por muito tempo | y - user: "5 segundos (Recomendado)" |
| Como mostrar sem a barra | O YouTube esconde os controles com `visibility:hidden`; o bloco ganha `visibility:visible` (classe `yta-on`) e fica no mesmo lugar | Medido no DHU: pause pela barra do carro não mostra os controles do YouTube | n - default do agente |
| Tamanho do título | Começa em 20 px e desce 1 px por vez até caber; em 14 px (o tamanho dos controles do YouTube), corta com reticências. Canal fixo em 12 px. Valores antes do zoom de texto do carro (130%: 26 px a 18,2 px) | Pedido no meio do build: "conseguimos que essas fontes do título do video fiquem maiores quando o título do vídeo for menor? títulos maiores, diminuir as fontes até truncar, quando de fato não caber na tela" | y - user (mid-build); n - valores 20/14 são default do agente |
| Botões do carro na pausa | As duas barras do Android Auto (topo e lateral) ficam fixas enquanto o vídeo está parado e voltam a sumir sozinhas quando ele volta a tocar | Pedido no meio do build: "enquanto um vídeo fica pausado, os botões de controle deveriam fixar fixos na tela, voltarem a se auto ocultar só quando o vídeo for despausado" | y - user (mid-build) |
| Como fixar | `Action.FLAG_IS_PERSISTENT` em cada ação das duas barras enquanto há vídeo e ele não toca; carros com Car API abaixo de 4 não têm a flag e ficam como hoje | Única API da biblioteca para a barra não sumir; `invalidate()` sozinho não traz a barra de volta (medido no DHU) | n - default do agente |
| Visual | Passa pelo impeccable: texto branco sobre o escurecido que o YouTube já desenha com os controles | Mesmo estilo dos controles do YouTube | n - default do agente |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: Título e canal com os controles ⭐ MVP

**User Story**: Como motorista assistindo no carro, quero tocar no vídeo e ver qual vídeo é, sem sair da tela cheia.

**Why P1**: É o pedido da issue #12.

**Acceptance Criteria**:

1. WHEN o motorista toca num vídeo `/watch` em tela cheia no carro e os controles do YouTube aparecem THEN the app SHALL mostrar o título do vídeo (`getVideoData().title`) numa linha, à esquerda, logo acima da linha do tempo
2. WHEN o título aparece THEN the app SHALL mostrar o nome do canal (`getVideoData().author`) numa linha, junto do título
3. WHEN os controles do YouTube somem THEN the app SHALL esconder o título e o canal junto com eles, exceto nos casos dos AC 8 e 9
4. IF o título não cabe na largura nem em 14 px, ou o canal não cabe, THEN the app SHALL cortá-los numa linha com reticências, sem cobrir a barra de progresso, o tempo nem as barras do Android Auto à direita
5. WHEN o vídeo muda (próximo, anterior, autoplay, vídeo vindo do celular) THEN the app SHALL mostrar o título e o canal do vídeo novo no próximo toque
6. IF um anúncio está tocando THEN the app SHALL não mostrar título nem canal
7. WHILE a opção "tela cheia ao abrir" está desligada the app SHALL não desenhar título nem canal sobre o player
8. WHEN o vídeo da URL começa a tocar pela primeira vez (abrir, próximo, anterior, autoplay, vindo do celular) THEN the app SHALL mostrar título e canal por 5 s, sem toque e sem a barra do YouTube
9. WHILE o vídeo da URL está pausado the app SHALL mostrar título e canal, sem toque, até ele voltar a tocar
10. WHEN o vídeo volta a tocar depois de uma pausa THEN the app SHALL esconder título e canal (salvo controles à vista ou os 5 s do AC 8)
11. WHEN o título cabe na largura em mais de 14 px THEN the app SHALL usar o maior tamanho inteiro de 14 a 20 px em que ele cabe numa linha
12. WHILE um vídeo `/watch` está aberto e parado (pausado, carregando antes do primeiro play ou terminado) the app SHALL manter fixas as duas barras de botões do Android Auto, sem sumirem sozinhas
13. WHEN o vídeo volta a tocar THEN the app SHALL deixar as barras sumirem sozinhas como antes
14. IF o carro tem Car API abaixo de 4 THEN the app SHALL montar as barras sem a flag, como antes

**Independent Test**: no DHU, vídeo em tela cheia, um toque: título e canal aparecem acima de "m:ss / m:ss"; sem tocar por alguns segundos, somem com a barra.

---

## Edge Cases

- IF o vídeo tem capítulos THEN the app SHALL manter o nome do capítulo do YouTube na linha do tempo, com o título acima dela (AC 1)
- WHEN o card de navegação está na tela THEN the app SHALL manter o título embaixo, sem sobrepor o card (AC 1)

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| VTTL-01 | P1 (AC 1) | Execute | Verified |
| VTTL-02 | P1 (AC 2) | Execute | Verified |
| VTTL-03 | P1 (AC 3) | Execute | Verified |
| VTTL-04 | P1 (AC 4) | Execute | Verified |
| VTTL-05 | P1 (AC 5) | Execute | Verified |
| VTTL-06 | P1 (AC 6) | Execute | Verified |
| VTTL-07 | P1 (AC 7) | Execute | Verified |
| VTTL-08 | P1 (AC 8) | Execute | Verified |
| VTTL-09 | P1 (AC 9) | Execute | Verified |
| VTTL-10 | P1 (AC 10) | Execute | Verified |
| VTTL-11 | P1 (AC 11) | Execute | Verified |
| VTTL-12 | P1 (AC 12) | Execute | Verified |
| VTTL-13 | P1 (AC 13) | Execute | Verified |
| VTTL-14 | P1 (AC 14) | Execute | Verified |

**Coverage:** 14 total, 14 mapped, 0 unmapped

## Sources

- Issue #12 (https://github.com/begati/yt-auto/issues/12) - o pedido
- DevTools no DHU (2026-11-30): `player-top-controls` sem título; `.player-controls-content` dentro de `#player-control-overlay` aparece e some com os controles; linha do tempo em y=336-360 numa tela de 400 px; `movie_player.getVideoData()` traz `title` e `author`
- Escolhas do usuário nesta sessão (posição e conteúdo)

## Checks

**Build**: `./gradlew assembleDebug`

**C1** - Um toque no vídeo em tela cheia mostra o título acima do tempo (VTTL-01, AC 1)
Proof: walk - DHU 800x480: screenshot com os controles à vista, título do vídeo acima de "m:ss / m:ss"; DevTools: texto do elemento igual a `movie_player.getVideoData().title`

**C2** - O canal aparece junto do título (VTTL-02, AC 2)
Proof: walk - DHU 800x480: o mesmo screenshot mostra o nome do canal; DevTools: texto igual a `getVideoData().author`

**C3** - Título e canal somem com os controles (VTTL-03, AC 3)
Proof: walk - DHU 800x480: screenshot sem os controles (alguns segundos sem toque) sem título nem canal

**C4** - Título longo cortado numa linha, sem cobrir barra, tempo e barras do Android Auto (VTTL-04, AC 4)
Proof: walk - DHU 800x480: vídeo de título longo; DevTools: altura do título = uma linha e o retângulo do bloco não cruza o da linha do tempo nem passa de x=712; screenshot com reticências

**C5** - Vídeo novo, título novo (VTTL-05, AC 5)
Proof: walk - DHU 800x480: botão próximo do Android Auto, um toque: título do vídeo novo

**C6** - Nada durante anúncio (VTTL-06, AC 6)
Proof: walk - DHU 800x480 com "Bloquear anúncios" desligado até tocar um anúncio: screenshot com os controles e sem título; se nenhum anúncio aparecer, DevTools com um `video_id` diferente do `v` da URL forçado no getter esconde o bloco

**C7** - Sem tela cheia, nada desenhado (VTTL-07, AC 7)
Proof: walk - DHU 800x480: "tela cheia ao abrir" desligada, um toque no player: sem o título do app; opção religada depois

**C8** - 5 s de título no começo de cada vídeo, sem toque (VTTL-08, AC 8)
Proof: walk - DHU 800x480: abrir um vídeo e, depois, o próximo pelo botão do carro, sem tocar no vídeo: screenshot com título e canal sem a barra logo após o início; DevTools: `yta-on` some entre 5 e 5,5 s depois do primeiro `getPlayerState()===1`

**C9** - Título fica durante a pausa (VTTL-09, AC 9)
Proof: walk - DHU 800x480: pausa pelo botão do carro; screenshot 10 s depois com título e canal e sem a barra

**C10** - Retomar esconde o título (VTTL-10, AC 10)
Proof: walk - DHU 800x480: play pelo botão do carro depois da pausa do C9; screenshot 1 s depois sem título

**C11** - Título curto maior, longo desce até 14 px e só então corta (VTTL-11, AC 11; AC 4)
Proof: walk - DHU 800x480: DevTools num título curto: `fontSize` 20 px (26 px com o zoom) e sem reticências; num título longo: 14 px (18,2 px) com `scrollWidth > clientWidth`; num médio: o tamanho em que cabe, e 1 px a mais não cabe

**Run strips**: `./gradlew testDebugUnitTest --rerun --tests dev.begati.youtubeauto.VideoTitleTest`

**C12** - Vídeo parado fixa as barras (VTTL-12, AC 12)
Proof: run strips | VideoTitleTest > VTTL-12 a stopped video pins the car strips PASSED

**C13** - Tocando, as barras voltam a sumir sozinhas (VTTL-13, AC 13)
Proof: run strips | VideoTitleTest > VTTL-13 a playing video or a page without a video leaves the strips unpinned PASSED

**C14** - Car API abaixo de 4: sem a flag (VTTL-14, AC 14)
Proof: run strips | VideoTitleTest > VTTL-14 hosts below car api 4 never get the flag PASSED

**C15** - No carro, pausado, as barras não somem; ao tocar, somem (VTTL-12, VTTL-13; AC 12, 13)
Proof: walk - DHU 800x480: pausa pelo botão do carro, screenshot 15 s depois com as duas barras; play, screenshot 10 s depois sem as barras

## Handoff

**Walked:** 2026-11-30, orchestrator, DHU 800x480 on the emulator (AVD youtube_auto_test), debug build. Reach: a feed video opened in the car, then a tap on the video. C1/C2: "VAZOU A BUILD COMPLETA DO GTA 6 NO PC" / "Davy Jones GTA 6" above "0:06 / 27:27", block at x 12-712, y 282-326, time row at y 336; text equals `getVideoData()` title/author (18.2 px / 15.6 px after the car's 130% text zoom). C3: a few seconds without a tap, the bar and the block are gone. C5: the car's next button opened "HISTÓRIA DA ROCKSTAR: ..." and the next tap showed its title and "Ei Nerd". C4: that title is cut with an ellipsis before the car's buttons (one line, 23.7 px tall, `scrollWidth > clientWidth`). C6: no real ad showed; DevTools forced a `getVideoData()` with another `video_id` and then the `ad-showing` class: block `hidden` / `display:none` both times, back after. C7: "Tela cheia ao abrir" off on the phone: `yta-watch` gone, block `display:none`, a tap shows only YouTube's own controls; switched back on. YouTube hides its controls with `visibility:hidden` (the groups stay in the DOM), and the block inherits it (Verifier correction).
Round 2 (mid-build additions, same DHU): C8: the car's next button opened "ANTES DE COMPRAR SSD OU HD: ..." and, with no tap, title and channel showed alone over the video (no bar), `yta-on` on from the first `getPlayerState()===1`, still on at 5349 ms, off at 5676 ms (poll every 500 ms). C9: pause by the car's strip button: 11 s later title and channel still on screen (`yta-on`, state 2). C10: play by the car's button: 1 s later `yta-on` off (visible only through the controls shown by the tap), 6 s later hidden with the controls. C11: titles forced through `getVideoData()` in DevTools: "Revisão rápida" at 20 px (26 px on screen), "PLACA MÃE para RYZEN, qual escolher? A320" fits at 20 px, the real "A NVIDIA TE ENGANOU? RTX 4060 vs RTX 5060, a DIFERENÇA REAL!" at 17 px with no ellipsis, the real "ANTES DE COMPRAR SSD OU HD: ..." at 14 px with the ellipsis. RTL finding: "مراجعة سريعة لبطاقات الرسوميات الجديدة" at x 12-411, left above the time row, `direction:rtl` kept (`text-align:left`; `match-parent` still right-aligned it under Chromium's `dir=auto`).
Round 3 (car strips, Verifier round-2 findings, same DHU): C15: pause by the car's strip button: both strips still up 15 s later (screenshot q1, play icon shown); play by the same button: strips still up at ~9 s, gone at ~12 s, the same as after a tap while playing (gone between 12 and 14 s). Buffering in the first 5 s (finding 1): a video opened from the feed, a seek at 1.25 s put the player in state 3 for ~0.5 s and `yta-on` stayed on through it, off at 5.25 s. Same video again (finding 2): on the feed `__ytaTId` reads "", and reopening "A NVIDIA TE ENGANOU?..." (watched earlier) from the feed gave `yta-on` for ~5.6 s from the first play. Not reached: browser history forward into a video does not render YouTube's bottom controls until a tap, so that path shows no title at the start (the car's back button only goes back). Text zoom (finding 3): the fit key now includes the controls' computed font size, which follows the car's text zoom; not walked.
