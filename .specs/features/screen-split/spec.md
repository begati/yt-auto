# Screen Split Specification

**Approved**: 2026-11-30 - user: "aprovado, pode seguir com tlc"

## Problem Statement

`YoutubeScreen.kt` ficou com 1.222 linhas depois da divisão em arquivos (spec file-split): uma classe só guarda a
WebView, a sessão de mídia, os gestos e seis painéis desenhados por cima do vídeo (bolha do toque duplo, painel de
arrastar, card de curva, contagem de fim, dica de gestos, capa do só áudio), além do SponsorBlock e do GPS. Cada
painel tem de 5 a 10 campos soltos na classe (`skipView`, `skipMoon`, `skipLabel`...), e mudar um painel exige
achar os pedaços espalhados por 1.000 linhas. O usuário pediu: "pode refatorar a youtubescreen tb".

## Goals

- [ ] Cada painel e cada serviço auxiliar da tela do carro mora na própria classe, com seus campos e seu desenho, e a
      `YoutubeScreen` fica com a orquestração (superfície, template, sessão de mídia, gestos), com o app igual.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Mudar o que o motorista vê ou faz | Refatoramento: comportamento igual |
| Subpacotes | Escolha anterior do usuário: mesmo pacote |
| Extrair a sessão de mídia, a superfície ou o template | São o coração da tela e se cruzam com tudo; tirá-los só espalha o estado |
| Reescrever regras puras já testadas (`doubleTapSkip`, `dragTargetMs`, `endCountdownDue`...) | Já estão fora da classe e com testes |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| O que sai da classe | Os seis painéis (cada um com suas views, animações e `show`/`hide`), o SponsorBlock (segmentos e pulos) e o GPS do só áudio (listener e o estado "andando") | São os blocos com estado próprio; a classe passa a chamar métodos em vez de mexer em 5 a 10 campos | n - default do agente |
| Onde moram | `SkipBubble.kt`, `DragPanel.kt`, `NavCard.kt`, `EndPanel.kt`, `GestureHint.kt`, `AudioCover.kt`, `SponsorSkip.kt`, `SpeedWatch.kt`, no pacote `dev.begati.youtubeauto` | Um arquivo por componente, como na spec file-split | n - default do agente |
| O que fica | Estado da reprodução, gestos (`onScale`, `onScroll`, `onClick`), sessão de mídia, superfície, template e a contagem de fim (a regra que leva ao início) | A lógica do gesto e da contagem decide o que fazer; os painéis só desenham | n - default do agente |
| Tamanho alvo | `YoutubeScreen.kt` com no máximo 750 linhas | Hoje ~1.130 só na classe; os painéis e serviços somam ~450 | n - default do agente |
| Valores de desenho | Copiados sem mudar: cores, dp, tempos de animação, textos | Comportamento igual | n - default do agente |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: Tela do carro em partes ⭐ MVP

**User Story**: Como quem mantém o app, quero mudar um painel da tela do carro num arquivo pequeno, sem procurar seus
pedaços na classe inteira.

**Why P1**: É o pedido.

**Acceptance Criteria**:

1. The app SHALL ter cada um dos seis painéis, o SponsorBlock e o GPS do só áudio numa classe própria, no arquivo do mapa, com as views e o estado daquele componente
2. The app SHALL manter `YoutubeScreen.kt` com no máximo 750 linhas
3. The app SHALL compilar e passar em todos os testes JVM e JS sem mudar um teste existente
4. WHEN o motorista dá toque duplo, arrasta no vídeo, chega ao fim de um vídeo, vê a dica de gestos, navega com o Waze/Maps ou passa por um trecho do SponsorBlock no DHU THEN the app SHALL mostrar e fazer o mesmo que antes do refatoramento
5. WHILE o carro anda com "Só áudio" ligado the app SHALL cobrir o vídeo como antes (GPS do celular)

**Independent Test**: no DHU, toque duplo dos dois lados, arrastar para buscar, fim de vídeo com a contagem, dica de
gestos num início, card de curva com rota, um trecho do SponsorBlock pulado; capa do só áudio com velocidade simulada.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| SCRN-01 | P1 (AC 1) | Execute | Verified |
| SCRN-02 | P1 (AC 2) | Execute | Verified |
| SCRN-03 | P1 (AC 3) | Execute | Verified |
| SCRN-04 | P1 (AC 4) | Execute | Verified |
| SCRN-05 | P1 (AC 5) | Execute | Verified |

**Coverage:** 5 total, 5 mapped, 0 unmapped

## Sources

- Pedido do usuário: "pode refatorar a youtubescreen tb"
- `YoutubeScreen.kt` em ff286ff (spec file-split)
