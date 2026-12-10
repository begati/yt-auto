# Row Snap Specification

**Approved**: 2026-12-10 - user: "aprovado, só na home e sem ajuste no arraste lento"

## Problem Statement

Pedido do usuário (2026-12-10): "vc consegue na página inicial que a rolagem por inercia role até a próxima linha de
videos?" Hoje a inércia (feature smooth-scroll) para onde a física mandar, muitas vezes com uma linha de vídeos cortada
no meio. Na tela do carro (800x400 no DHU) cabe uma linha por vez (~350 px de altura, grade de 2 colunas, barra de chips
fixa de 48 px no topo), então uma linha cortada esconde título e miniatura.

## Goals

- [ ] Depois de uma passada rápida na home, a página para com uma linha inteira alinhada logo abaixo dos chips.
- [ ] Arrastar devagar, tocar e o resto da inércia continuam como na smooth-scroll.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Ajuste do arraste lento (sem inércia) para a linha | user: "aprovado, só na home e sem ajuste no arraste lento" |
| Outras páginas (playlist, inscrições, busca, vídeo) | user: "aprovado, só na home e sem ajuste no arraste lento" |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Onde a linha para | Topo da linha à mesma distância dos chips que a primeira linha tem com a página no topo (14 px abaixo dos chips) | A página parece igual à abertura, linha inteira à vista | y - user: "aprovado, só na home e sem ajuste no arraste lento" |
| Quantas linhas uma passada anda | A linha mais perto de onde a inércia pararia, e pelo menos uma linha à frente | Passada forte ainda vai longe; passada fraca sempre mostra a próxima linha | y - user: "aprovado, só na home e sem ajuste no arraste lento" |
| O que é uma "linha" | Topo de cada item da grade (`ytm-rich-item-renderer`) e de cada seção (`ytm-rich-section-renderer`, ex. a faixa de Shorts) | São os blocos que a home empilha | y - user: "aprovado, só na home e sem ajuste no arraste lento" |
| Página que ainda carrega mais itens no fim | Para na última linha que existe; se a página termina antes, para no fim | A página não pode rolar além do fim | y - user: "aprovado, só na home e sem ajuste no arraste lento" |
| Como chega à linha | Ao soltar, o app lê as linhas pelo JS (`JS_ROWS`) e então rola até a linha com `OverScroller.startScroll` e desaceleração, na duração que a inércia livre teria (mínimo 250 ms); a regra fica em `rowSnap`, testável | A posição exata da página só existe no JS; esperar a resposta (1-2 frames) evita corrigir a rota no meio | y - decisão técnica |
| Leitura das linhas falha (página mudou de layout) | Inércia normal, sem alinhar | Melhor rolar como hoje que travar | y - user: "aprovado, só na home e sem ajuste no arraste lento" |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: Passada para na próxima linha ⭐ MVP

**User Story**: Como motorista parado, quero que uma passada rápida na home pare com a próxima linha de vídeos inteira à vista, para ler título e ver miniatura sem ajustar com o dedo.

**Why P1**: É o pedido.

**Acceptance Criteria**:

1. WHEN uma passada para cima na home gera inércia THEN the app SHALL parar a página com o topo de uma linha 14 px abaixo da barra de chips
2. WHEN uma passada para baixo na home gera inércia THEN the app SHALL parar a página com o topo de uma linha 14 px abaixo da barra de chips, ou no topo da página
3. WHEN a inércia pararia antes da próxima linha THEN the app SHALL rolar até a próxima linha no sentido da passada
4. WHEN a inércia pararia além da próxima linha THEN the app SHALL parar na linha mais perto de onde ela pararia
5. WHILE a página não é a home the app SHALL fazer a inércia sem alinhar, como na smooth-scroll

**Independent Test**: no DHU, passada rápida na home; ao parar, o topo de uma linha (`ytm-rich-item-renderer` ou seção) está 14 px abaixo dos chips.

---

### P1: O resto continua igual ⭐ MVP

**User Story**: Como motorista, quero que parar a inércia, tocar e arrastar continuem como na smooth-scroll.

**Why P1**: O alinhamento não pode trocar o que já funciona.

**Acceptance Criteria**:

6. WHEN o driver arrasta ou toca durante a rolagem até a linha THEN the app SHALL parar a rolagem como na smooth-scroll
7. IF a leitura das linhas da página falha THEN the app SHALL fazer a inércia sem alinhar

**Independent Test**: no DHU, toque durante a rolagem até a linha a para sem abrir o item.

---

## Edge Cases

- WHEN a linha alvo passaria do fim da página THEN the app SHALL parar no fim da página
- WHEN a página já está alinhada numa linha e a passada é fraca THEN the app SHALL ir para a linha seguinte, nunca ficar parada

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| SNAP-01 | P1 linha (AC 1) | Execute | Implementing |
| SNAP-02 | P1 linha (AC 2) | Execute | Implementing |
| SNAP-03 | P1 linha (AC 3) | Execute | Implementing |
| SNAP-04 | P1 linha (AC 4) | Execute | Implementing |
| SNAP-05 | P1 linha (AC 5) | Execute | Implementing |
| SNAP-06 | P1 resto (AC 6) | Execute | Implementing |
| SNAP-07 | P1 resto (AC 7) | Execute | Implementing |

**Coverage:** 7 total, 7 mapped to checks, 0 unmapped

## Sources

- Pedido do usuário (2026-12-10), citado no Problem Statement
- Medição na home pelo CDP (2026-12-10, DHU 800x400, dpr 1): chips terminam em 48 px; linhas em 62, 412, 761, 1111, faixa de Shorts em 1460, 1806
- `.specs/features/smooth-scroll/spec.md` - a inércia que esta feature alinha

---

## Success Criteria

- [ ] No DHU, passadas rápidas na home sempre param com uma linha inteira logo abaixo dos chips.

---

## Checks

**Build**: `./gradlew assembleDebug`
**Run unit**: `./gradlew testDebugUnitTest --rerun --tests dev.begati.youtubeauto.RowSnapTest`

Execution plan (tasks implicit): 1. `JS_ROWS` + regra pura `rowSnap` + `RowSnapTest` (`PageScripts.kt`, `Gestures.kt`) - `feat(gestures): add the home row snap rule`; 2. `onFling` lê as linhas e rola até a linha, com parada no arraste e no toque (`YoutubeScreen.kt`) - `feat(car): stop the home fling at a row`.

**C1** - Passada para baixo na home para numa linha, na posição da primeira linha (SNAP-01, AC 1)
Proof: run unit | SNAP-01 a fling down the page stops with a row where the first row sits at the top PASSED

**C2** - O alvo sai em px da tela em outra densidade (SNAP-01, AC 1)
Proof: run unit | SNAP-01 the stop is in surface px at another density PASSED

**C3** - Passada para cima para numa linha (SNAP-02, AC 2)
Proof: run unit | SNAP-02 a fling up the page stops at a row PASSED

**C4** - Passada para cima perto do topo para no topo (SNAP-02, AC 2)
Proof: run unit | SNAP-02 a fling up near the top stops at the top of the page PASSED

**C5** - Passada fraca vai até a próxima linha, nos dois sentidos (SNAP-03, AC 3)
Proof: run unit | SNAP-03 a weak fling still goes to the next row PASSED

**C6** - Passada forte para na linha mais perto de onde pararia (SNAP-04, AC 4)
Proof: run unit | SNAP-04 a strong fling stops at the row nearest where it would stop PASSED

**C7** - Fora da home não alinha (SNAP-05, AC 5)
Proof: run unit | SNAP-05 no snap off the home PASSED

**C8** - Leitura das linhas falha: não alinha (SNAP-07, AC 7)
Proof: run unit | SNAP-07 no snap when the rows cannot be read PASSED

**C9** - Linha além do fim da página para no fim (edge case)
Proof: run unit | edge a row past the page's end stops at the end PASSED

**C10** - Já numa linha, passada fraca vai para a seguinte (edge case)
Proof: run unit | edge a weak fling from a row never stays put PASSED

**C11** - Sem linha adiante, a inércia é livre (SNAP-07, AC 7)
Proof: run unit | edge no row further down frees the fling PASSED

**C12** - No DHU, passadas na home param com o topo de uma linha 14 px abaixo dos chips (SNAP-01, SNAP-02)
Proof: walk - CDP depois de cada passada: algum `ytm-rich-item-renderer`/`ytm-rich-section-renderer` com `getBoundingClientRect().top` = 62

**C13** - No DHU, fora da home (inscrições) a inércia não alinha (SNAP-05, AC 5)
Proof: walk - passada em `/feed/subscriptions`: para onde a física manda

**C14** - No DHU, arraste ou toque durante a rolagem até a linha a para (SNAP-06, AC 6)
Proof: walk - passada e arraste lento 250 ms depois: `scrollY` para e segue o dedo; passada e `tap`: para, URL igual

---

## Handoff

**Settled mid-build:** none
**Dispatched:** none
**Walked:** pending
