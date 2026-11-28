# App Bar Icon Specification

**Approved**: 2026-11-28 - user: "aprovado, pode implementar"

## Problem Statement

No celular, a tela principal do YT Auto é quase toda a página do YouTube dentro de uma WebView. A barra do topo
traz só o texto "YT Auto", e o ícone do app (o volante vermelho do launcher e do carro) não aparece em nenhum lugar
dentro dele. Pedido do usuário: "inclua o ícone do YT Auto no app android, e veja se isso faz sentido".

Avaliação: faz sentido. A barra é a única parte da tela que diferencia o app do site do YouTube, e o volante vermelho
é diferente do logo do YouTube. O risco é ficar redundante, porque o logo vermelho do YouTube aparece logo abaixo.
O usuário escolheu o ícone colorido, só na tela principal.

## Goals

- [ ] A barra da tela principal mostra o ícone do YT Auto ao lado do título.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Ícone na barra da tela de Configurações | Usuário escolheu só a tela principal; lá a barra tem a seta de voltar |
| Ícone do launcher | Já existe (`@mipmap/ic_launcher`) e não muda |
| Versão monocromática do ícone | Usuário escolheu o ícone colorido |
| Teste instrumentado da barra | O projeto testa só na JVM; a barra é provada no walk do emulador |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Estilo do ícone | Colorido, o mesmo `@mipmap/ic_launcher` | Pergunta respondida: "Barra, ícone colorido (Recomendado)" | y |
| Telas com ícone | Só a tela principal (`LoginActivity`) | Pergunta respondida: "Só na tela principal (Recomendado)" | y |
| Tamanho e espaço | 32dp, no lugar do ícone da ActionBar | A opção escolhida descrevia ~32dp; no walk, o tamanho padrão da barra encheu a altura dela e ficou maior que o título | y |

**Open questions:** none - all resolved or logged above.

---

## User Stories

### P1: Ícone na barra ⭐ MVP

**User Story**: Como quem usa o YT Auto no celular, quero ver o ícone do app na barra do topo, para reconhecer que estou no YT Auto e não no site do YouTube.

**Why P1**: É o pedido inteiro.

**Acceptance Criteria**:

1. WHEN o usuário abre o YT Auto pelo launcher THEN o app SHALL mostrar o ícone `@mipmap/ic_launcher`, colorido e com 32dp, à esquerda do título "YT Auto" na barra do topo  <!-- event-driven -->
2. WHEN o usuário abre Configurações pela engrenagem THEN o app SHALL mostrar na barra só a seta de voltar e o título, sem o ícone do app  <!-- event-driven -->

**Independent Test**: Abrir o app no emulador e ver o volante vermelho na barra; tocar na engrenagem e ver a barra de Configurações sem ele.

---

## Edge Cases

- WHEN o banner de instalação (KingInstaller) ou o de login aparece abaixo da barra THEN o app SHALL manter o ícone na barra, sem mudar o banner
- WHILE o idioma do app é da direita para a esquerda (árabe) the app SHALL mostrar o ícone à direita do título, com os 12dp de espaço entre os dois

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| ICON-01 | P1: Ícone na barra | Execute | Verified |
| ICON-02 | P1: Ícone na barra | Execute | Verified |
| ICON-03 | P1: Ícone na barra (edge case) | Execute | Verified |
| ICON-04 | P1: Ícone na barra (edge case, RTL) | Execute | Verified |

**Coverage:** 4 total, 4 mapped, 0 unmapped

---

## Sources

- Pedido do usuário no chat, 2026-11-28 - o que entra
- Respostas às perguntas de estilo e telas, 2026-11-28 - ícone colorido, só a tela principal

---

## Success Criteria

- [ ] No emulador, a barra da tela principal mostra o volante vermelho à esquerda de "YT Auto", e a de Configurações não

---

## Checks

**Build**: `./gradlew assembleDebug`

**C1** - A tela principal mostra o ícone colorido à esquerda de "YT Auto" (ICON-01, AC 1)
Proof: walk - emulador `youtube_auto_test`: abrir o app pelo launcher, screenshot da barra com o volante vermelho à esquerda do título (`walk/c1-c3-main.png`)

**C2** - A barra de Configurações não mostra o ícone (ICON-02, AC 2)
Proof: walk - emulador: tocar na engrenagem, screenshot da barra só com a seta de voltar e "Configurações" (`walk/c2-settings.png`)

**C3** - Com o banner do KingInstaller ou o de login visível, o ícone continua na barra (ICON-03, edge case)
Proof: walk - emulador com o debug instalado por `adb install` (o banner do KingInstaller aparece): screenshot da barra com o ícone acima dele (`walk/c1-c3-main.png`); depois do X nesse banner, sem login, o de login aparece: screenshot com o ícone acima dele (`walk/c3-signin.png`)

**C4** - Em árabe o ícone fica à direita do título, com 12dp entre os dois (ICON-04, edge case)
Proof: walk - emulador com `cmd locale set-app-locales dev.begati.youtubeauto --locales ar`: screenshot da barra (`walk/c4-rtl-ar.png`)

---

## Handoff

**Settled mid-build:** size 32dp with 12dp before the title. The bar's own icon size filled its height and outweighed the title in the walk; the chosen option described ~32dp (spec Assumptions row and AC 1 updated).
**Dispatched:** Verifier at HEAD 63cf3e5 (diff 918dd1c..63cf3e5), returned FAIL with 2 findings, both closed in 31efbcb; no screens sub-agent (no capture)
**Walked:** 2026-11-28, orchestrator, AVD `youtube_auto_test` (1080x2400, pt-BR), debug build installed with `adb install -r`, so the KingInstaller banner shows. C1/C3: opened from the launcher; the bar shows the red steering-wheel icon (32dp), 12dp of space, then "YT Auto", with the gear on the right and the KingInstaller banner below it (`walk/c1-c3-main.png`). C2: the gear opens Configurações; the bar shows only the back arrow and "Configurações" (`walk/c2-settings.png`). Back from Configurações, the main bar still shows the icon. Round 2 (after the Verifier): the gap moved to a `LayerDrawable` end inset. C1 retaken (`walk/c1-c3-main.png`, same look). C3: X on the KingInstaller banner, signed out, so the sign-in banner "Entre para ver suas inscrições no carro" shows under the bar with the icon (`walk/c3-signin.png`). C4: app locale set to `ar`; the bar shows the gear on the left, then "YT Auto", 12dp, and the icon at the right edge (`walk/c4-rtl-ar.png`); app locale reset to the system default afterwards.
