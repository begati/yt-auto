# Title With Strips Specification

**Approved**: 2026-11-30 - user: "aprovado, pode seguir"

## Problem Statement

O título e o canal do vídeo (spec video-title) aparecem por regras próprias: com os controles do YouTube, por 5 s no
começo de cada vídeo e durante a pausa. Os botões do Android Auto (as duas barras) têm outro ritmo, então os dois
aparecem e somem em momentos diferentes. O usuário pediu: "seria mais elegante se eles aparecessem e desaparecessem
junto com os botoes de controle.... e quando video pausado, permanecer aparecendo igual os botoes de controle".

## Goals

- [ ] No vídeo em tela cheia no carro, título e canal estão na tela exatamente quando os botões do Android Auto estão.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Mudar posição, tamanho ou estilo do título | Pedido é só sobre quando aparece |
| Mudar quando os botões do Android Auto aparecem | Quem decide é o carro; na pausa já ficam fixos (spec video-title, AC 12) |
| Vista dividida com o card de mídia ao lado | A área visível já encolhe pelo card, e o app não consegue separar o card das barras nela |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Os 5 s no começo de cada vídeo | Saem: o título só aparece com os botões | Escolha do usuário | y - user: "Tirar: só com os botões (Recomendado)" |
| Como o app sabe que os botões estão na tela | A área visível (`onVisibleAreaChanged`) encolhe até a área estável (`onStableAreaChanged`, a parte que as barras nunca cobrem). Barras na tela = área visível dentro da estável e `webViewBounds` ainda igual à superfície inteira (não é card) | Medido no DHU 800x400: sem barras a área é [12,12,788,388] (margem do host, nunca a superfície inteira); com barras [12,88,712,388], igual à estável. A primeira versão (área menor que a superfície) deixava o título sempre na tela | n - default do agente, corrigido no build |
| Como o título segue | O app troca a classe `yta-strips` no `<html>` da página na hora em que a área muda; o título fica visível só com ela | Sem esperar o poll de 500 ms: aparece e some junto | n - default do agente |
| Controles do YouTube sem as barras | O título não aparece só pelos controles do YouTube | "junto com os botões de controle" | n - default do agente |
| Card de mídia estreito (até 1/3 da largura) | Conta como barras: o título aparece com o card | Mesmo limite de `webViewBounds`, que já cobre a página com um card assim; o card do DHU tem 336 de 800 px | n - default do agente |
| Carro com Car API abaixo de 4 | As barras somem na pausa (sem a flag), e o título some junto | "igual os botões de controle" | n - default do agente |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: Título junto com os botões ⭐ MVP

**User Story**: Como motorista, quero ver o título e o canal junto com os botões do carro, aparecendo e sumindo ao mesmo tempo.

**Why P1**: É o pedido.

**Acceptance Criteria**:

1. WHEN os botões do Android Auto aparecem sobre um vídeo `/watch` em tela cheia THEN the app SHALL mostrar título e canal na mesma hora
2. WHEN os botões do Android Auto somem THEN the app SHALL esconder título e canal na mesma hora, mesmo com os controles do YouTube ainda na tela
3. WHILE o vídeo está pausado e os botões fixos the app SHALL manter título e canal na tela
4. WHEN um vídeo começa a tocar sem os botões na tela THEN the app SHALL não mostrar título nem canal
5. The app SHALL considerar os botões na tela quando a área visível está dentro da área estável e o encaixe da página (`webViewBounds`) continua a superfície inteira, e fora disso quando a área visível passa da estável, quando uma das duas não existe ou na vista dividida

**Independent Test**: no DHU, um toque no vídeo: barras e título juntos; ~10 s depois somem juntos; pausa: os dois ficam.

---

## Edge Cases

- IF um anúncio está tocando THEN the app SHALL não mostrar título nem canal, mesmo com os botões (AC 6 da spec video-title continua)
- IF a área chega com o card de mídia ao lado (vista dividida) THEN the app SHALL não mostrar título nem canal (AC 5: o encaixe da página não é a superfície inteira)

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| TWS-01 | P1 (AC 1) | Execute | Verified |
| TWS-02 | P1 (AC 2) | Execute | Verified |
| TWS-03 | P1 (AC 3) | Execute | Verified |
| TWS-04 | P1 (AC 4) | Execute | Verified |
| TWS-05 | P1 (AC 5) | Execute | Verified |

**Coverage:** 5 total, 5 mapped, 0 unmapped

## Sources

- Pedido do usuário nesta sessão (citado acima) e a escolha sobre os 5 s
- spec video-title (AC 6, 8 a 10, 12): o que muda e o que fica
- `YoutubeScreen.onVisibleAreaChanged`, `onStableAreaChanged` e `webViewBounds`; áreas medidas no DHU nesta sessão

## Checks

**Build**: `./gradlew assembleDebug`

**Run unit**: `./gradlew testDebugUnitTest --rerun`

**C1** - Área visível dentro da estável com encaixe inteiro = botões na tela; a página recebe o estado (TWS-05, AC 5)
Proof: run unit | TitleWithStripsTest > TWS-05 a visible area inside the stable one means the car strips are up PASSED

**C2** - Área além da estável, sem área ou vista dividida = botões fora (TWS-05, AC 5; edge case da vista dividida)
Proof: run unit | TitleWithStripsTest > TWS-05 an area past the stable one, no area or a split view mean no strips PASSED

**C6** - A página recebe o estado das barras (TWS-01, TWS-02)
Proof: run unit | TitleWithStripsTest > TWS-05 the page hears the strips state PASSED

**C3** - Título aparece e some com os botões, também com os controles do YouTube ainda na tela (TWS-01, TWS-02; AC 1, 2)
Proof: walk - DHU 800x480: um toque no vídeo: screenshot com barras e título; DevTools: `yta-strips` no `<html>` e o título `visible`; ~12 s depois: screenshot sem barras e sem título; um toque só nos controles do YouTube não mostra o título sem as barras

**C4** - Pausa: título fica com as barras fixas (TWS-03, AC 3)
Proof: walk - DHU 800x480: pausa pelo botão do carro, screenshot 15 s depois com barras e título

**C5** - Começo de vídeo sem toque: sem título (TWS-04, AC 4)
Proof: walk - DHU 800x480: próximo vídeo pelo botão do carro e espera as barras sumirem; DevTools nos 5 s seguintes ao primeiro play: título `hidden` enquanto as barras estão fora

## Handoff

**Walked:** 2026-11-30, emulador `youtube_auto_test` + DHU 800x400 (surface), build de 8100e9a, estado lido por DevTools a cada ~1,6 s (`yta-strips` no `<html>`, `visibility` do título, `fadein` dos controles do YouTube, `getPlayerState()`). Áreas do host em log: sem barras visível [12,12,788,388], com barras [12,88,712,388], estável [12,88,712,388]. C3: toque no vídeo às 18:06:03: barras, título e controles do YouTube juntos (screenshot com "PASSO A PASSO COMO RODAR GTA 6 A 60 FPS NO CONSOLE" e o canal); os controles do YouTube somem às 18:06:04 e o título fica com as barras até 18:06:11; às 18:06:13 barras e título somem juntos. Controles do YouTube abertos por clique no overlay sem as barras (18:06:16): `ytctl=true`, título `hidden` (screenshot só com a linha do tempo). C4: toque, depois pausa pelo botão do carro: 15 s depois (18:06:37) state 2, barras fixas e título visível (screenshot com o ícone de play na barra). C5: play e próximo vídeo pelo `media_session dispatch next`, sem toque: de 18:06:52 a 18:07:05 (buffering e os primeiros 6 s tocando) `yta-strips` falso e título `hidden`. Primeira versão da regra (área menor que a superfície) falhou neste walk: o título ficou na tela depois que as barras sumiram; corrigida antes do commit.

Vista dividida (edge case), 2026-11-30 18:11, mesmo DHU: com o vídeo tocando, o botão de vista dividida abriu o card de mídia ao lado (screenshot s1); de 18:11:08 a 18:11:16 `yta-strips` falso e título `hidden`. Um toque no vídeo nesse modo devolve o app à tela cheia, e então barras e título aparecem juntos (18:11:18, screenshot s2).
