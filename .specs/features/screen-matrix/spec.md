# Screen Matrix Specification

**Approved**: 2026-11-28 - user: "aprovado, pode seguir"

## Problem Statement

O YT Auto só foi testado na tela padrão do DHU (800x480 a 160 dpi) e no celular do emulador (1080x2400 a 420 dpi).
Centrais reais têm dpi bem menor que o anunciado, pixels não quadrados (sinal 800x480 esticado num painel largo) e
telas HD; celulares de entrada têm tela e densidade pequenas, e usuários usam fonte grande. Esta feature testa todas
as funções do app no carro e no celular, depois repete as telas e sobreposições numa matriz de telas incomuns, e
corrige aqui cada defeito encontrado.

## Goals

- [ ] Cada função listada em FUNC e PHN funciona na tela base, com screenshot como prova.
- [ ] Cada configuração da matriz do carro (M1-M9) e do celular (P1-P5) passa pelos critérios CAR e PHONE.
- [ ] Todo defeito achado tem uma correção commitada, com teste JVM quando a regra for lógica pura, e a mesma
      configuração refeita depois dela.
- [ ] As configurações do DHU ficam no repositório e `scripts/car-emulator.sh` abre o DHU com qualquer uma delas.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Telas ultra largas (3840x1260) e centrais em retrato (720x1280, 1080x1920) | Usuário não escolheu na matriz do carro |
| Tablet e dobrável no celular | Usuário não escolheu na matriz do celular |
| Waze (curva a curva) e comando de voz "Ok Google" | Precisam de app/conta/microfone que o emulador não tem; ficam como roteiro manual no relatório |
| Teste em carro real e no Motorola | CLAUDE.md: carro real só para checagem final; usuário pede emulador |
| Tradução e RTL | Já cobertos pela feature app-bar-icon e pelos testes de i18n; aqui só pt-BR |
| Mudança de design ou de funcionalidade que não corrija um defeito achado | Escopo é testar e corrigir |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| O que fazer com defeito achado | Corrigir nesta feature: uma task por defeito, com teste JVM quando a regra for lógica pura, e refazer a configuração afetada | Resposta do usuário | y - user: "Corrigir aqui (Recommended)" |
| Matriz do carro | M1 800x480@160 (base), M2 800x480@120, M3 800x480@100, M4 800x480@160 `pixelaspectratio = 1.5`, M5 1280x720@160 `pixelaspectratio = 1.33`, M6 1280x720@160 `marginheight = 220` (faixa ~2.5:1), M7 1280x720@160, M8 1920x1080@240, M9 2560x1440@320 | Grupos escolhidos: "Piso + dpi baixo, Esticadas, Grandes / HD" | y - user: "Piso + dpi baixo, Esticadas, Grandes / HD" |
| Matriz do celular | P1 1080x2400@420 retrato (base), P2 P1 em paisagem, P3 720x1280@240, P4 480x854@160, P5 P1 com `font_scale 1.3`, via `wm size`, `wm density`, `settings put system font_scale`, sempre restaurados ao fim | Grupos escolhidos: "Celular pequeno dpi baixo, Padrão + paisagem, Fonte grande" | y - user: "Celular pequeno dpi baixo, Padrão + paisagem, Fonte grande" |
| Funções que dependem de conta e apps externos | Usar a conta já logada no emulador; se não houver, testar deslogado e marcar Inscrições/Histórico/Playlists como "manual" no relatório. Curva a curva com o Google Maps navegando no emulador; modo só áudio com GPS simulado em movimento (`adb emu geo fix` em sequência); botões do volante pelas teclas do DHU | Resposta do usuário | y - user: "Tudo que der no emulador (Recommended)" |
| Onde as configurações do DHU vivem | `scripts/dhu/<nome>.ini`, e `DHU_CONFIG=<nome> scripts/car-emulator.sh` passa `-c` ao DHU | Torna a matriz repetível; menor mudança no script existente | y - user: "aprovado, pode seguir" |
| Funções testadas em toda a matriz vs só na base | Todas as funções (FUNC/PHN) só na base; na matriz, as telas e sobreposições (CAR/PHONE), que é onde tamanho e dpi mudam o resultado | Funções de lógica não dependem da tela; repetir 14x não acha nada novo | y - user: "aprovado, pode seguir" |
| Prova | Walk com screenshot por critério e configuração em `walk/<config>-<tela>.png`; testes JVM para regras de lógica que uma correção mudar | Mesmo padrão das features anteriores (app-bar-icon) | y - user: "aprovado, pode seguir" |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: Todas as funções funcionam na tela base ⭐ MVP

**User Story**: Como motorista, quero que cada função do carro e do celular faça o que o README promete.

**Why P1**: É o pedido "teste todas as funções"; a matriz só faz sentido sobre uma base que funciona.

**Acceptance Criteria** (DHU M1 e celular P1):

1. WHEN o motorista abre o YT Auto na grade de apps THEN o app SHALL mostrar a página inicial configurada preenchendo a área do app (FUNC-01)
2. WHEN o motorista toca na página THEN o app SHALL mostrar a barra superior (voltar, início, tocar/pausar, busca) e a lateral (Ir para, configurações; num vídeo, anterior/próximo/configurações) e escondê-las sozinho depois (FUNC-02)
3. WHEN o motorista usa cada botão da barra superior THEN o app SHALL voltar uma página, ir à página inicial, alternar tocar/pausar e abrir a busca, respectivamente (FUNC-03)
4. WHEN o motorista pesquisa pelo teclado do carro THEN o app SHALL abrir os resultados do YouTube e guardar o termo nas buscas recentes mostradas na próxima busca (FUNC-04)
5. WHEN o motorista escolhe Início, Inscrições, Histórico ou Playlists em "Ir para" THEN o app SHALL abrir a página correspondente (FUNC-05)
6. WHEN o motorista abre um vídeo THEN o app SHALL tocar em tela cheia, sem anúncio antes do vídeo (FUNC-06)
7. WHEN o motorista toca duas vezes na metade direita ou esquerda do vídeo THEN o app SHALL avançar ou voltar 10 s e mostrar a meia-lua com os segundos (FUNC-07)
8. WHEN o motorista arrasta para o lado sobre o vídeo e solta THEN o app SHALL mostrar o tempo de destino durante o arraste e pular para ele ao soltar (FUNC-08)
9. WHEN o motorista toca na barra de progresso do YouTube THEN o app SHALL ir àquele ponto do vídeo (FUNC-09)
10. WHEN o motorista usa anterior e próximo na lateral THEN o app SHALL ir ao vídeo anterior (ou ao início do atual) e ao próximo (FUNC-10)
11. WHEN o motorista muda cada opção das configurações do carro (qualidade, velocidade, proporção, legendas, tela cheia, página inicial, tamanho do texto, pular anúncios, SponsorBlock, só áudio em movimento, navegação na tela, segundo plano) THEN o app SHALL salvar a opção e aplicá-la ao vídeo ou à página (FUNC-11)
12. WHEN o motorista abre Gestos nas configurações THEN o app SHALL listar os três gestos com texto (FUNC-12)
13. WHEN um vídeo termina sem próximo THEN o app SHALL mostrar a contagem de 5 s e voltar à página inicial (FUNC-13)
14. WHILE o Google Maps navega no emulador com a navegação na tela ligada, the app SHALL mostrar a próxima curva no canto superior esquerdo sobre o vídeo (FUNC-14)
15. WHILE o GPS simulado indica movimento acima de 2 m/s com "só áudio em movimento" ligado, the app SHALL cobrir o vídeo com o aviso de só áudio e continuar o som (FUNC-15)
16. IF a rede cai THEN o app SHALL mostrar a tela offline no carro e recarregar a página quando a rede volta (FUNC-16)
17. WHEN o motorista usa tocar/pausar, próximo e anterior pelas teclas de mídia do DHU THEN o app SHALL agir no vídeo (FUNC-17)
18. WHEN o vídeo toca THEN o card "tocando agora" do Android Auto SHALL mostrar título, canal e capa (FUNC-18)
19. WHEN o usuário toca num vídeo no celular THEN o vídeo SHALL tocar no carro (PHN-01)
20. WHEN o usuário usa tocar/pausar, próximo, barra de progresso e voltar/avançar 10 s na barra do celular THEN o vídeo no carro SHALL responder (PHN-02)
21. WHEN o usuário compartilha um link do YouTube com o YT Auto THEN o vídeo SHALL tocar no carro (PHN-03)
22. WHEN o usuário abre as configurações no celular THEN cada opção SHALL ser alterável e a mesma no carro (PHN-04)
23. WHILE o app está deslogado, the celular SHALL mostrar o aviso de login no topo, e o X SHALL fechá-lo (PHN-05)
24. WHILE o APK foi instalado sem KingInstaller, the celular SHALL mostrar o aviso de instalação com a ação para o KingInstaller (PHN-06)
25. IF a rede cai THEN o celular SHALL mostrar a tela offline (PHN-07)

**Independent Test**: walk no emulador M1 + P1, um screenshot por critério.

---

### P1: Telas e sobreposições do carro em telas incomuns

**User Story**: Como motorista com uma central de dpi baixo, pixels esticados ou tela HD, quero que tudo apareça inteiro, legível e no lugar do toque.

**Why P1**: É o pedido "resoluções e proporções incomuns"; a central de 7" é o piso do produto.

**Acceptance Criteria** (para cada configuração M2-M9):

1. WHEN o app abre THEN a página SHALL ocupar toda a área do app, sem faixa preta nem conteúdo atrás das barras fixas do Android Auto (CAR-01)
2. WHEN o motorista toca num item da página (vídeo, aba, botão do YouTube) THEN o item tocado SHALL ser o que está sob o dedo (CAR-02)
3. The sobreposições desenhadas pelo app (meia-lua do toque duplo, rótulo do arraste, dica de gestos, card de curva, contagem do fim, aviso de só áudio, tela offline) SHALL aparecer inteiras dentro da área do app, com texto sem corte (CAR-03)
4. WHERE a configuração tem `pixelaspectratio`, the meia-lua e os ícones desenhados pelo app SHALL aparecer sem deformação na janela do DHU (círculo continua círculo) (CAR-04)
5. WHEN a proporção é ajustar, preencher ou esticar THEN o vídeo SHALL mostrar o quadro inteiro com barras, cobrir a área cortando as bordas, ou cobrir a área deformando, respectivamente (CAR-05)
6. WHEN o motorista abre configurações, uma escolha, Ir para, Gestos, busca e o aviso de login THEN cada tela SHALL abrir e cada item SHALL responder ao toque (CAR-06)
7. The texto da página do YouTube no tamanho padrão (130%) SHALL caber sem sobrepor elementos nem cortar títulos no meio da linha (CAR-07)
8. WHEN o motorista faz toque duplo e arraste sobre o vídeo THEN os gestos SHALL pular os mesmos 10 s e o mesmo tempo de destino proporcional à largura que em M1 (CAR-08)

**Independent Test**: `DHU_CONFIG=<config> scripts/car-emulator.sh`, um screenshot por critério e configuração.

---

### P1: Celular em telas pequenas, paisagem e fonte grande

**User Story**: Como usuário de celular de entrada ou com fonte grande, quero o controle remoto e as configurações inteiros e usáveis.

**Why P1**: É o pedido para o "app" do celular nas mesmas condições.

**Acceptance Criteria** (para cada configuração P2-P5):

1. The tela principal SHALL mostrar a barra do app, o YouTube e a barra de controle remoto com todos os botões inteiros e tocáveis (PHONE-01)
2. The avisos de login e de instalação SHALL mostrar o texto inteiro e os botões sem corte (PHONE-02)
3. The tela de configurações SHALL rolar até a última opção, com título e resumo de cada opção sem corte (PHONE-03)
4. The tela offline e o diálogo de atualização SHALL caber na tela com os botões visíveis (PHONE-04)

**Independent Test**: `adb shell wm size/density` + screenshots; restaurar `wm size reset`, `wm density reset`, `font_scale 1.0`.

---

### P1: Defeitos corrigidos

**User Story**: Como usuário, quero que o que o teste achar seja corrigido, não só anotado.

**Why P1**: Resposta do usuário: corrigir aqui.

**Acceptance Criteria**:

1. WHEN um critério FUNC, PHN, CAR ou PHONE falha numa configuração THEN o defeito SHALL ganhar uma task própria com a correção e o mesmo critério SHALL passar naquela configuração e em M1/P1 depois dela (FIX-01)
2. WHERE a correção muda uma regra de lógica pura (cálculo de tamanho, área, gesto) the correção SHALL vir com um teste JVM que falha sem ela (FIX-02)
3. WHEN `DHU_CONFIG=<nome>` é passado a `scripts/car-emulator.sh` THEN o DHU SHALL abrir com `scripts/dhu/<nome>.ini` (FIX-03)

---

### P1: Issue #10, página com zoom enorme no carro

**User Story**: Como motorista com o Android System WebView de fábrica (celular recém-formatado), quero a página do carro no mesmo tamanho que com o WebView atualizado.

**Why P1**: Pedido do usuário em 2026-11-28 ("adicione essa issue também nos testes ... é bom conferir o que pode estar causando isso"); issue #10 fechada após o reporter atualizar o WebView.

**Acceptance Criteria**:

1. WHILE o celular usa o WebView de fábrica da imagem do emulador (113) THEN a página do carro SHALL ter o mesmo `devicePixelRatio` e a mesma largura CSS que com o WebView atualizado (158) na mesma configuração do DHU (ISSUE10-01)
2. IF a causa estiver no WebView antigo e o app puder compensar com uma mudança local THEN o app SHALL compensar e a correção SHALL ganhar sua própria task; senão o relatório SHALL registrar a causa e a versão mínima do WebView (ISSUE10-02)

---

## Edge Cases

- IF o DHU recusa uma configuração (ex.: dpi 100 fora do aceito) THEN o relatório SHALL registrar a recusa com a mensagem do DHU e a configuração SHALL sair da matriz
- IF a conta do YouTube não está logada no emulador THEN Inscrições, Histórico, Playlists e o card de mídia com listas SHALL ficar como "manual" no relatório
- WHEN o celular volta da matriz THEN `wm size`, `wm density` e `font_scale` SHALL estar nos valores originais

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| FUNC-01 | P1: Funções na base | Tasks | Pending |
| FUNC-02 | P1: Funções na base | Tasks | Pending |
| FUNC-03 | P1: Funções na base | Tasks | Pending |
| FUNC-04 | P1: Funções na base | Tasks | Pending |
| FUNC-05 | P1: Funções na base | Tasks | Pending |
| FUNC-06 | P1: Funções na base | Tasks | Pending |
| FUNC-07 | P1: Funções na base | Tasks | Pending |
| FUNC-08 | P1: Funções na base | Tasks | Pending |
| FUNC-09 | P1: Funções na base | Tasks | Pending |
| FUNC-10 | P1: Funções na base | Tasks | Pending |
| FUNC-11 | P1: Funções na base | Tasks | Pending |
| FUNC-12 | P1: Funções na base | Tasks | Pending |
| FUNC-13 | P1: Funções na base | Tasks | Pending |
| FUNC-14 | P1: Funções na base | Tasks | Pending |
| FUNC-15 | P1: Funções na base | Tasks | Pending |
| FUNC-16 | P1: Funções na base | Tasks | Pending |
| FUNC-17 | P1: Funções na base | Tasks | Pending |
| FUNC-18 | P1: Funções na base | Tasks | Pending |
| PHN-01 | P1: Funções na base | Tasks | Pending |
| PHN-02 | P1: Funções na base | Tasks | Pending |
| PHN-03 | P1: Funções na base | Tasks | Pending |
| PHN-04 | P1: Funções na base | Tasks | Pending |
| PHN-05 | P1: Funções na base | Tasks | Pending |
| PHN-06 | P1: Funções na base | Tasks | Pending |
| PHN-07 | P1: Funções na base | Tasks | Pending |
| CAR-01 | P1: Carro em telas incomuns | Tasks | Pending |
| CAR-02 | P1: Carro em telas incomuns | Tasks | Pending |
| CAR-03 | P1: Carro em telas incomuns | Tasks | Pending |
| CAR-04 | P1: Carro em telas incomuns | Tasks | Pending |
| CAR-05 | P1: Carro em telas incomuns | Tasks | Pending |
| CAR-06 | P1: Carro em telas incomuns | Tasks | Pending |
| CAR-07 | P1: Carro em telas incomuns | Tasks | Pending |
| CAR-08 | P1: Carro em telas incomuns | Tasks | Pending |
| PHONE-01 | P1: Celular em telas incomuns | Tasks | Pending |
| PHONE-02 | P1: Celular em telas incomuns | Tasks | Pending |
| PHONE-03 | P1: Celular em telas incomuns | Tasks | Pending |
| PHONE-04 | P1: Celular em telas incomuns | Tasks | Pending |
| FIX-01 | P1: Defeitos corrigidos | Tasks | Pending |
| FIX-02 | P1: Defeitos corrigidos | Tasks | Pending |
| FIX-03 | P1: Defeitos corrigidos | Tasks | Pending |
| ISSUE10-01 | P1: Issue #10 | Tasks | Pending |
| ISSUE10-02 | P1: Issue #10 | Tasks | Pending |

**Coverage:** 42 total, 0 mapped to tasks, 40 unmapped (tasks pendentes)

## Sources

- Pedido do usuário, 2026-11-28: "teste todas as funções tanto no app quanto no app do android auto, teste resoluções diferentes e proporções de telas mais incomuns, tem centrais de carro com dpi bem reduzido ou com tela bem esticada"
- Respostas do usuário às perguntas de matriz, defeitos e dependências externas (2026-11-28)
- `README.pt-BR.md` "Recursos" e "Na tela do carro" - lista de funções
- `PRODUCT.md` - central de 7" como piso, alvo de toque de 76 dp
- https://github.com/begati/yt-auto/issues/10 - "Zoom muito alto" depois de formatar o celular; resolvido atualizando o Android System WebView
- DHU 2.0: chaves `resolution`, `dpi`, `marginheight`, `pixelaspectratio` (strings do binário)

---

## Success Criteria

- [ ] Relatório com uma linha por critério e configuração: pass, fail+commit da correção, ou manual com motivo
- [ ] `./gradlew testDebugUnitTest assembleDebug` verde no fim
- [ ] Emulador e DHU de volta à configuração base
