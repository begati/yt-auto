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
3. WHEN os controles do YouTube somem THEN the app SHALL esconder o título e o canal junto com eles
4. IF o título ou o canal não cabem na largura THEN the app SHALL cortá-los numa linha com reticências, sem cobrir a barra de progresso, o tempo nem as barras do Android Auto à direita
5. WHEN o vídeo muda (próximo, anterior, autoplay, vídeo vindo do celular) THEN the app SHALL mostrar o título e o canal do vídeo novo no próximo toque
6. IF um anúncio está tocando THEN the app SHALL não mostrar título nem canal
7. WHILE a opção "tela cheia ao abrir" está desligada the app SHALL não desenhar título nem canal sobre o player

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

**Coverage:** 7 total, 7 mapped, 0 unmapped

## Sources

- Issue #12 (https://github.com/begati/yt-auto/issues/12) - o pedido
- DevTools no DHU (2026-11-30): `player-top-controls` sem título; `.player-controls-content` dentro de `#player-control-overlay` aparece e some com os controles; linha do tempo em y=336-360 numa tela de 400 px; `movie_player.getVideoData()` traz `title` e `author`
- Escolhas do usuário nesta sessão (posição e conteúdo)

## Checks

**Build**: `./gradlew assembleDebug`

**Walked:** 2026-11-30, orchestrator, DHU 800x480 on the emulator (AVD youtube_auto_test), debug build. Reach: a feed video opened in the car, then a tap on the video. C1/C2: "VAZOU A BUILD COMPLETA DO GTA 6 NO PC" / "Davy Jones GTA 6" above "0:06 / 27:27", block at x 12-712, y 282-326, time row at y 336; text equals `getVideoData()` title/author (18.2 px / 15.6 px after the car's 130% text zoom). C3: a few seconds without a tap, the bar and the block are gone. C5: the car's next button opened "HISTÓRIA DA ROCKSTAR: ..." and the next tap showed its title and "Ei Nerd". C4: that title is cut with an ellipsis before the car's buttons (one line, 23.7 px tall, `scrollWidth > clientWidth`). C6: no real ad showed; DevTools forced a `getVideoData()` with another `video_id` and then the `ad-showing` class: block `hidden` / `display:none` both times, back after. C7: "Tela cheia ao abrir" off on the phone: `yta-watch` gone, block `display:none`, a tap shows only YouTube's own controls; switched back on. The block exists only while YouTube's controls are in the DOM (YouTube removes `.player-controls-bottom` when they hide).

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
