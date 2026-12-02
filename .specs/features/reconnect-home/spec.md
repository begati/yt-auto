# Reconnect Home Specification

**Approved**: 2026-12-02 - user: "aprovado, pode seguir, faça testes de desligar o carro, ligar o carro, camera ré (se conseguir) pra testar bem o comportamento"

## Problem Statement

O app guarda a última página do carro (`pageUrl`) e a posição do vídeo (`resumeAt`) enquanto o processo vive. Quando
o celular reconecta no Android Auto e o carro reabre o YT Auto sozinho, ele volta no vídeo que estava tocando antes.
Sugestão de um usuário: "Ao conectar novamente no android auto, caso o app abra sozinho, que não reproduza o vídeo que
estava sendo reproduzido anteriormente, mas que vá pra página inicial do YouTube."

## Goals

- [ ] Depois de uma desconexão do Android Auto, o YT Auto abre no carro na página inicial, sem tocar o vídeo anterior.
- [ ] Sem desconexão (tela do carro recriada, ex. câmera de ré), o vídeo continua de onde estava, como hoje.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Opção nas Configurações para retomar o vídeo ao reconectar | Usuário escolheu "Sempre" |
| Distinguir "o app abriu sozinho" de "o motorista abriu o app" | Os dois chegam ao app do mesmo jeito; depois de reconectar, a regra vale para os dois |
| Histórico de voltar do WebView | O WebView é criado de novo a cada tela; não há histórico para limpar |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Sempre ou opção | Sempre, sem opção nova | Decisão do usuário | y - user: "Sempre (Recomendado)" |
| Que página abre | A página inicial escolhida em Configurações (`HOME_PAGE`: Início, Inscrições ou Histórico), a mesma do botão Início | Decisão do usuário | y - user: "Página inicial escolhida (Recomendado)" |
| Tela recriada sem desconectar (câmera de ré) | Continua o vídeo, como hoje | Decisão do usuário | y - user: "Continua o vídeo (Recomendado)" |
| O que conta como desconexão | `CarConnection(context).type` passa a `CONNECTION_TYPE_NOT_CONNECTED` | Sinal oficial da biblioteca do carro (androidx.car.app 1.4.0); a sessão do carro sozinha não serve, porque algumas centrais a encerram com a câmera de ré | n - default do agente |
| Vídeo pedido pelo celular, lista de mídia ou voz sem tela no carro (`pendingUrl`) | Continua abrindo quando a tela do carro abre, também depois de reconectar | É um pedido explícito do motorista, não o vídeo anterior | n - default do agente |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: Página inicial depois de reconectar ⭐ MVP

**User Story**: Como motorista, quero que o YT Auto abra na página inicial quando reconecto no Android Auto, para não ver o vídeo da viagem anterior voltar a tocar.

**Why P1**: É a sugestão.

**Acceptance Criteria**:

1. WHEN o Android Auto informa `CONNECTION_TYPE_NOT_CONNECTED` THEN the app SHALL esquecer a última página do carro e a posição salva do vídeo
2. WHEN a tela do carro abre depois de uma desconexão do Android Auto THEN the app SHALL carregar a página inicial escolhida em Configurações, sem nenhum vídeo tocando
3. WHILE o Android Auto segue conectado, WHEN a tela do carro é recriada THEN the app SHALL reabrir a última página, com o vídeo na posição salva
4. WHEN o Android Auto informa um tipo de conexão diferente de `CONNECTION_TYPE_NOT_CONNECTED` THEN the app SHALL manter a última página e a posição salva
5. WHEN o Android Auto informa `CONNECTION_TYPE_NOT_CONNECTED` THEN the app SHALL tirar o vídeo anterior da sessão de mídia, para o card de mídia do carro e a barra do celular não o mostrarem depois de reconectar (achado no walk: o card mostrava o vídeo anterior com o botão play)

**Independent Test**: no emulador, vídeo tocando no DHU; fechar o DHU e abrir de novo; o YT Auto abre na página inicial.

---

## Edge Cases

- WHEN um vídeo foi pedido pelo celular enquanto não havia tela no carro THEN the app SHALL abrir esse vídeo quando a tela do carro abrir, mesmo depois de uma desconexão, e a barra do celular SHALL manter "abra o carro para tocar" (`pendingUrl`, `waitingForCar()`; RCON-06, achado do Verifier)

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| RCON-01 | P1 (AC 1) | Execute | Implemented |
| RCON-02 | P1 (AC 2) | Execute | Implemented |
| RCON-03 | P1 (AC 3) | Execute | Implemented |
| RCON-04 | P1 (AC 4) | Execute | Implemented |
| RCON-05 | P1 (AC 5) | Execute | Implemented |
| RCON-06 | Edge case | Execute | Implemented |

**Coverage:** 6 total, 6 mapped, 0 unmapped

## Sources

- Sugestão de usuário colada na sessão de 2026-12-02 - o pedido
- `YoutubeCarAppService.kt`: `pageUrl` e `resumeAt` são do processo; `Settings.kt` `startUrl` abre a última página, senão a inicial

## Checks

**Build**: `./gradlew assembleDebug`

**Run reconnect**: `./gradlew testDebugUnitTest --rerun --tests dev.begati.youtubeauto.ReconnectHomeTest`

**C1** - Desconexão esquece página e posição (RCON-01, AC 1)
Proof: run reconnect | ReconnectHomeTest > RCON-01 a disconnect forgets the car page and the saved position PASSED

**C2** - Depois da desconexão, a tela abre na página inicial escolhida (RCON-02, AC 2)
Proof: run reconnect | ReconnectHomeTest > RCON-02 after a disconnect the car opens the chosen home page PASSED

**C3** - Outro tipo de conexão mantém página e posição (RCON-04, AC 4)
Proof: run reconnect | ReconnectHomeTest > RCON-04 a connected type keeps the car page and the saved position PASSED

**C4** - No carro: reconectar abre a inicial; sem desconectar, o vídeo continua (RCON-02, RCON-03; AC 2, 3)
Proof: walk - DHU 800x480 no emulador: vídeo tocando; fechar e reabrir a tela do YT Auto sem desconectar (outro app e volta): mesmo vídeo; fechar o DHU e abrir de novo: YT Auto na página inicial, nenhum vídeo tocando

**C5** - Desconexão tira o vídeo anterior do card de mídia (RCON-05, AC 5)
Proof: walk - DHU 800x480 no emulador: depois de desligar e religar o carro, o card de mídia do painel (botão 44,440) não mostra o vídeo anterior; `dumpsys media_session` sem a descrição dele

**C6** - Vídeo pedido sem tela no carro sobrevive à desconexão (RCON-06, edge case)
Proof: run reconnect | ReconnectHomeTest > RCON-06 a video asked for with no car screen survives a disconnect PASSED

## Handoff

**Walked:** 2026-12-02, orchestrator, DHU 800x480 on the emulator (AVD youtube_auto_test), debug build. Reach: the car opens YT Auto on the feed; a tap on the first card opens the video. "AMD já VIROU a CASACA?" playing at 19 s. Reverse camera (C4, AA stays connected): DHU `focus video off` for 20 s, then `focus video on`: the same video back and playing at 51 s (`walk/reverse-camera.png`); before that, switching to Maps and back also kept the video. Car off (C4, C5): the DHU process killed; the app process stayed alive (pid 17460 before and after), and `dumpsys media_session` showed `metadata: size=0`, state PAUSED, so `NOT_CONNECTED` arrived. Car on: `scripts/car-emulator.sh` again; Android Auto reopened YT Auto by itself in the same process, on the Início feed with nothing playing (`walk/car-on.png`); the dashboard's media card shows YouTube Music, not the previous video (`walk/car-on-media-card.png`). Before the C5 fix, the same path left the card with "PREÇO da GPU CAIU do ESPAÇO" and a play button. Not reached: a real reverse gear; `focus video off` is how a head unit takes the screen for its camera.
**Dispatched:** Verifier at e52d98e (2026-12-02) - returned
