# NewTube Picks Specification

**Approved**: 2026-12-06 - user: "sim"

## Problem Statement

O fork do NewTube com Android Auto (github.com/harsha-jayarama/newtube, commit 7261754) trouxe três ideias que servem ao
YT Auto: limitar a qualidade de vídeo ao tamanho da tela do carro, testar com o perfil de uma central real e garantir que o
carro consegue abrir o app sozinho, com o processo frio. A primeira saiu depois de medida (ver Out of Scope): o
"Automático" do m.youtube.com já fica baixo e o player web não aceita um teto adaptativo. Junto, o
usuário pediu que a barra de progresso nativa do YouTube apareça no mesmo momento que o título, o canal e os botões do
carro (spec title-with-strips).

## Goals

- [ ] `DHU_CONFIG=xav-ax8500 scripts/car-emulator.sh` abre o DHU em 1280x720, 145 dpi.
- [ ] Com o processo do app parado, abrir o YT Auto pelo carro mostra a página com a conta e os ajustes salvos.
- [ ] No vídeo em tela cheia, barra de progresso e tempo do YouTube estão na tela exatamente quando título, canal e botões do carro estão.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Limitar a qualidade "Automático" à tela do carro (era P1, NTP-01 a NTP-04) | Medido no emulador em 2026-12-06 com um vídeo 1080p (eRsGyueVLvQ): o "Automático" do m.youtube.com já fica em 360p em 800x400 e em 1190x700; `setPlaybackQualityRange('tiny','hd1080')` trava em 1080p em vez de adaptar, e `('auto','large')` é ignorado. O player web não tem "adaptar até um teto": o único limite seria travar uma qualidade fixa. Retirado pelo usuário: "Tirar o item 1 (Recomendado)" |
| Trocar a WebView por um player nativo (motor do NewTube/SmartTube) | Avaliado e descartado na conversa: custo de manutenção alto |
| DeArrow, Return YouTube Dislike, login por código de TV | Avaliado e descartado na conversa |
| Mudar quando os botões do Android Auto aparecem | Quem decide é o carro (spec title-with-strips) |
| Mudar posição ou estilo da barra de progresso | O pedido é só sobre quando aparece |
| Correção no cold start | Só entra se o teste do cold start (P3) falhar; aí a spec ganha o critério da correção antes de implementar |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Perfil DHU | Adicionar `scripts/dhu/xav-ax8500.ini` (1280x720, 145 dpi) mesmo com o `m7-720p` (1280x720, 160 dpi) existente | Escolha do usuário | y - user: "Adicionar xav-ax8500 (Recomendado)" |
| Barra quando os controles do YouTube estão abertos sem os botões do carro | Escondida: segue só os botões do carro, como o título | Escolha do usuário | y - user: "Só com as barras (Recomendado)" |
| O que aparece junto | A linha de baixo do YouTube inteira: barra de progresso e tempo (0:12 / 10:00) | Escolha do usuário | y - user: "Sim, barra + tempo (Recomendado)" |
| Durante um anúncio | Barra e tempo seguem a mesma regra (o anúncio mostra a barra dele) | O título some no anúncio porque mostraria o vídeo errado; a barra do anúncio está certa | n - default do agente |
| O que é "processo frio" no teste | `am force-stop` no app com o carro conectado, depois abrir o YT Auto pelo launcher do carro sem tocar no celular | É o caso do NewTube: o carro sobe o processo sem nenhuma Activity | n - default do agente |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P2: Perfil DHU de uma central real ⭐ MVP

**User Story**: Como desenvolvedor, quero abrir o DHU com a tela de uma central real (Sony XAV-AX8500) para pegar problemas de layout naquela densidade.

**Why P2**: Teste mais fiel; barato.

**Acceptance Criteria**:

1. WHEN o desenvolvedor roda `DHU_CONFIG=xav-ax8500 scripts/car-emulator.sh` THEN the script SHALL abrir o DHU com resolução 1280x720 e 145 dpi, tela de toque, sem touchpad nem controle

**Independent Test**: o comando abre o DHU 1280x720 e o app mostra a página nele.

---

### P3: Abrir pelo carro com o processo frio

**User Story**: Como motorista, quero abrir o YT Auto pelo carro sem ter aberto o app no celular, e ver minha conta e meus ajustes.

**Why P3**: Pode já funcionar (cookies da WebView persistem); o teste decide.

**Acceptance Criteria**:

1. WHEN o carro abre o YT Auto com o processo do app parado THEN the app SHALL mostrar a página inicial escolhida nos ajustes com a mesma conta do celular (avatar da conta na página)
2. WHEN o carro abre o YT Auto com o processo do app parado THEN the app SHALL tocar um vídeo aberto no carro com a qualidade e a velocidade salvas

**Independent Test**: `am force-stop`, abrir pelo launcher do DHU, screenshot com a conta; abrir um vídeo e ler qualidade e velocidade pelo DevTools.

---

### P4: Barra de progresso junto com o título e os botões

**User Story**: Como motorista, quero ver a barra de progresso e o tempo do vídeo junto com o título, o canal e os botões do carro, para saber onde o vídeo está quando olho a tela.

**Why P4**: Pedido do usuário; completa a regra da spec title-with-strips.

**Acceptance Criteria**:

1. WHEN os botões do Android Auto aparecem sobre um vídeo `/watch` em tela cheia THEN the app SHALL mostrar a barra de progresso e o tempo do YouTube na mesma hora que o título
2. WHEN os botões do Android Auto somem THEN the app SHALL esconder a barra de progresso e o tempo na mesma hora, mesmo com os controles do YouTube ainda na tela
3. WHILE o vídeo está pausado e os botões fixos the app SHALL manter a barra de progresso e o tempo na tela
4. IF os controles do YouTube abrem sem os botões do carro THEN the app SHALL não mostrar a barra de progresso nem o tempo
5. WHILE a barra de progresso está na tela, WHEN o motorista toca nela THEN the app SHALL levar o vídeo ao ponto tocado (toque-para-pular atual)

**Independent Test**: no DHU, um toque no vídeo: botões, título, barra e tempo juntos; ~10 s depois somem juntos; pausa: ficam.

---

## Edge Cases

- WHEN um anúncio toca com os botões na tela THEN the app SHALL mostrar a barra e o tempo do anúncio (título continua escondido, spec video-title AC 6)
- IF a área chega com o card de mídia ao lado (vista dividida) THEN the app SHALL não mostrar barra nem tempo (mesma regra de `stripsShown`)

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| NTP-05 | P2 (AC 1) | Execute | Verified |
| NTP-06 | P3 (AC 1) | Execute | Verified |
| NTP-07 | P3 (AC 2) | Execute | Verified |
| NTP-08 | P4 (AC 1) | Execute | Verified |
| NTP-09 | P4 (AC 2) | Execute | Verified |
| NTP-10 | P4 (AC 3) | Execute | Verified |
| NTP-11 | P4 (AC 4) | Execute | Verified |
| NTP-12 | P4 (AC 5) | Execute | Verified |

**Coverage:** 8 total (NTP-01 a NTP-04 retirados com o P1), 8 mapped to tasks, 0 unmapped

## Sources

- Pedido do usuário nesta sessão: "faz o 1 e o 2 e testa o 4, se positivo, implementa ... adiciona também pra verificar exibir a barra de progresso do vídeo (nativo do youtube) no mesmo tempo que aparece o título do vídeo + canal e botões de navegação"
- harsha-jayarama/newtube `VideoViewportCap.java`, `CarVideoScreen.java`, `NewTubeCarAppService.java`, `tools/dhu/xav-ax8500.ini`
- spec title-with-strips (`stripsShown`, `yta-strips`), spec video-title, `PageScripts.kt` (`JS_APPLY_QUALITY`, `JS_GEOMETRY`)

## Success Criteria

- [ ] Barra, tempo, título e botões aparecem e somem juntos no walk do DHU
