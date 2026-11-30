# File Split Specification

**Approved**: 2026-11-30 - user: "aprovado, pode seguir"

## Problem Statement

Todo o código de produção em Kotlin está em `YoutubeCarAppService.kt`: 3.210 linhas, uns 20 tipos e cerca de 150
funções e constantes soltas. Achar uma parte exige rolar o arquivo inteiro, e cada mudança toca o mesmo arquivo. O
usuário pediu para pôr o projeto "em padrões"; a convenção Kotlin é um arquivo por componente.

## Goals

- [ ] Cada componente do app (serviço, tela do carro, telas de lista, atividades do celular, curva a curva, volante,
      aviso de instalação, scripts da página, configurações, feed) mora no próprio arquivo, com o app funcionando
      exatamente igual.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Quebrar a `YoutubeScreen` em várias classes | Escolha do usuário: "Só dividir em arquivos (Recomendado)" |
| Subpacotes (car/, phone/, ...) | Escolha do usuário; exigiria mexer no manifest e nos testes |
| Renomear, reescrever ou "melhorar" código no caminho | Um refatoramento só de mudança de lugar; qualquer outra mudança vira outra tarefa |
| MVVM, injeção de dependência | Sem ganho num app de uma tela, mantido por uma pessoa |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Escopo | Só dividir em arquivos, mesmo pacote `dev.begati.youtubeauto` | Baixo risco | y - user: "Só dividir em arquivos (Recomendado)" |
| Processo | tlc enxuto | Prova de que nada mudou | y - user: "Sim, tlc enxuto (Recomendado)" |
| Visibilidade | `private` de topo usado por outro arquivo vira `internal`; o resto fica como está | `private` de topo vale só no arquivo; `internal` é o menor alcance que atravessa arquivos no mesmo módulo | n - default do agente |
| Imports | Cada arquivo leva só os imports que usa | Arquivos limpos | n - default do agente |
| Limite de linhas | 1.250 (era 1.200 na aprovação) | Medido no build: `YoutubeScreen.kt` tem 1.222 linhas, a classe sozinha ~1.130; o limite de 1.200 era palpite do agente, e quebrar a classe está fora do escopo | n - ajuste do agente no build, avisado ao usuário |
| Mapa de arquivos | Ver tabela abaixo | Um arquivo por componente, com as funções puras que só ele usa | n - default do agente |

| Arquivo | Conteúdo (linhas do arquivo atual) |
| ------- | ---------------------------------- |
| `PageScripts.kt` | Seletores do m.youtube.com e scripts injetados (`PAGE_JS`, `PHONE_JS`, `JS_*`, `JS_GEOMETRY`) |
| `Settings.kt` | `Choice`, `Flag`, listas de configurações, leitura e escrita de preferências, `HOME_MENU` |
| `YoutubeCarAppService.kt` | O serviço, o estado do processo (sessão de mídia, página atual, retomada), URLs de vídeo e busca, estado da sessão de mídia |
| `Feed.kt` | Árvore de navegação de mídia, parsers de feed e playlists, SponsorBlock, ids de vídeo |
| `MediaService.kt` | `ThumbProvider`, `feedNotice`, `MediaService` |
| `Gestures.kt` | Regras puras dos gestos no vídeo (toque duplo, barra, arrastar) |
| `YoutubeScreen.kt` | `YoutubeScreen` e as regras puras só dela (faixas, painéis, fim do vídeo, dica de gestos, movimento) |
| `Offline.kt` | `OfflineRetry`, `offlineView`, `isNetworkError`, `isCarSignIn` |
| `RemoteBar.kt` | `RemoteBar` (barra do celular) |
| `CarScreens.kt` | `SettingsScreen`, `ChoiceScreen`, `HomeMenuScreen`, `GesturesScreen`, `SignInScreen`, `SearchScreen` e buscas recentes |
| `WheelKeys.kt` | `Wheel`, `WheelKeys` |
| `InstallCheck.kt` | Aviso do KingInstaller |
| `NavInstruction.kt` | Curva a curva: `NavInstruction`, `NavFeed`, `NavListener`, `Maneuver` |
| `LoginActivity.kt` | `LoginActivity`, faixa de login, aviso de versão nova |
| `PhoneActivities.kt` | `ShareActivity`, `SettingsActivity`, pedido de localização |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: Um componente por arquivo ⭐ MVP

**User Story**: Como quem mantém o app, quero achar e mudar cada parte no próprio arquivo, sem rolar 3.000 linhas.

**Why P1**: É o pedido.

**Acceptance Criteria**:

1. The app SHALL ter o código de produção Kotlin dividido nos arquivos do mapa acima, no pacote `dev.begati.youtubeauto`, nenhum com mais de 1.250 linhas
2. The app SHALL manter cada declaração com o mesmo corpo de antes: a única diferença permitida numa linha de código é `private` virar `internal`, além de imports e da linha `package`
3. The app SHALL compilar (`./gradlew assembleDebug`) e passar em todos os testes JVM e JS existentes sem que um arquivo de teste mude
4. The app SHALL manter `AndroidManifest.xml` sem mudança
5. WHEN o app roda no DHU depois da divisão THEN the app SHALL abrir o feed, tocar um vídeo, responder ao toque (controles e título), abrir as configurações do carro e mostrar a curva do Waze/Maps como antes

**Independent Test**: build, testes e uma volta no DHU: feed, vídeo, toque, configurações, curva a curva.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| SPLIT-01 | P1 (AC 1) | Execute | Verified |
| SPLIT-02 | P1 (AC 2) | Execute | Verified |
| SPLIT-03 | P1 (AC 3) | Execute | Verified |
| SPLIT-04 | P1 (AC 4) | Execute | Verified |
| SPLIT-05 | P1 (AC 5) | Execute | Verified |

**Coverage:** 5 total, 5 mapped, 0 unmapped

## Sources

- Pedido do usuário: "toda a parte em kotlin parece estar toda numa classe só, verifique refatoramento do projeto para entrar em padroes"
- Escolhas do usuário nesta sessão (escopo e processo)
- [Kotlin coding conventions - source code organization](https://kotlinlang.org/docs/coding-conventions.html#source-code-organization)

## Checks

**Build**: `./gradlew assembleDebug`

**Run unit**: `./gradlew testDebugUnitTest --rerun`

**Run split**: `python3 scripts/split_check.py sizes; python3 scripts/split_check.py same; python3 scripts/split_check.py untouched`

**Run js**: `node --test app/src/test/js/page_start.test.mjs`

**C1** - Arquivos do mapa, nenhum acima de 1.250 linhas (SPLIT-01, AC 1)
Proof: run split | SIZES OK

**C2** - Mesmas declarações, só `private` -> `internal`, imports e `package` mudam (SPLIT-02, AC 2)
Proof: run split | SAME CODE

**C3** - Todos os testes JVM passam sem mudar testes (SPLIT-03, AC 3)
Proof: run unit | BUILD SUCCESSFUL

**C4** - Teste JS passa (SPLIT-03, AC 3)
Proof: run js | ℹ fail 0

**C5** - Manifest e testes sem mudança desde a base (SPLIT-03, SPLIT-04; AC 3, 4)
Proof: run split | UNTOUCHED

**C6** - O app funciona como antes no DHU (SPLIT-05, AC 5)
Proof: walk - DHU 800x480: feed, um vídeo, um toque (controles e título), configurações do carro, rota no Maps pelo celular com o card de curva

## Handoff

**Walked:** 2026-11-30, orchestrator, DHU 800x480 on the emulator (AVD youtube_auto_test), debug build of the split. C6: the car feed loaded ("A NVIDIA TE ENGANOU?...", "O INCRÍVEL MUNDO ABERTO DE GTA 6"); that video played in fullscreen; a tap showed YouTube's controls, the title "O INCRÍVEL MUNDO ABERTO DE GTA 6" / "Davy Jones GTA 6" above "0:04 / 15:11" and both car strips; a Maps route started on the phone (`google.navigation:` intent) showed the turn card "Iniciando trajeto..." with the Maps badge; the settings button opened "Configurações" (Ir para, Qualidade do vídeo 360p, Velocidade Normal). Build, 144 JVM tests and the 8 JS tests green.
