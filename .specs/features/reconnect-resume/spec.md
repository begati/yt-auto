# Reconnect Resume Specification

**Approved**: 2026-12-02 - user: "aprovado, pode seguir"

## Problem Statement

A spec reconnect-home fez o YT Auto abrir na página inicial depois que o Android Auto reconecta. Quem gostava de
voltar no vídeo da viagem anterior perdeu isso. Pedido do usuário: "rola de ter uma opção de continuar o vídeo?"

## Goals

- [ ] Quem liga a opção volta no vídeo de onde parou ao reconectar, como antes de reconnect-home.
- [ ] Com a opção desligada (padrão), nada muda em relação a reconnect-home.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Lembrar o vídeo depois que o processo do app morre | O app nunca guardou a página fora do processo; não pedido |
| Mudar o que acontece sem desconexão (câmera de ré) | Já continua o vídeo (reconnect-home, RCON-03) |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Padrão | Desligada: reconectar abre a página inicial | Decisão do usuário | y - user: "Desligada (Recomendado)" |
| Onde aparece | Configurações do celular (grupo "No carro") e ajustes do carro | Decisão do usuário | y - user: "Celular e carro" |
| Texto | Título `flag_resume_on_reconnect` "Continuar vídeo ao reconectar"; resumo `summary_resume_on_reconnect` "Ao ligar o carro de novo, volta no vídeo de onde parou. Desligado, abre a página inicial." | Decisão do usuário | y - user: "Continuar vídeo ao reconectar (Recomendado)" |
| Chave e ícone | Chave `resumeOnReconnect`; ícone `ic_history` (já existe) | Mesmo padrão das outras chaves; o ícone de histórico diz "voltar ao que estava" | n - default do agente |
| Posição | Celular: no grupo "No carro", logo depois de "Página inicial". Carro: logo depois de "Navegação na tela" | Ao lado da escolha da página inicial, que é o que ela troca | n - default do agente |
| Idiomas | Os dois textos nos 11 idiomas | `I18nTest` | n - default do agente |
| Ligada | A desconexão não esquece nada: página, posição e card de mídia ficam, como antes de reconnect-home | É o comportamento que o usuário quer de volta | n - default do agente |
| Testes de outras specs | `UiPolishTest` CSET-01, PSET-01, PSET-02, PSET-03 e PSET-04 listam exatamente as opções; ganham a nova chave | A lista muda por esta spec; nenhuma outra asserção muda | n - default do agente |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: Opção de continuar o vídeo ao reconectar ⭐ MVP

**User Story**: Como motorista, quero escolher se o YT Auto volta no vídeo anterior quando reconecto, para continuar a viagem de onde parei.

**Why P1**: É o pedido.

**Acceptance Criteria**:

1. The app SHALL ter a opção `resumeOnReconnect` com padrão desligado
2. WHILE `resumeOnReconnect` está desligada, WHEN o Android Auto informa `CONNECTION_TYPE_NOT_CONNECTED` THEN the app SHALL esquecer a última página e a posição salva, como em reconnect-home
3. WHILE `resumeOnReconnect` está ligada, WHEN o Android Auto informa `CONNECTION_TYPE_NOT_CONNECTED` THEN the app SHALL manter a última página e a posição salva
4. WHILE `resumeOnReconnect` está ligada, WHEN a tela do carro abre depois de uma desconexão THEN the app SHALL abrir o vídeo anterior na posição salva (`&t=`)
5. The app SHALL mostrar a opção nas Configurações do celular, grupo "No carro", logo depois de "Página inicial", com o título "Continuar vídeo ao reconectar", o resumo "Ao ligar o carro de novo, volta no vídeo de onde parou. Desligado, abre a página inicial." e o ícone `ic_history`
6. The app SHALL mostrar a opção nos ajustes do carro, logo depois de "Navegação na tela", com o mesmo título, o ícone `ic_history` e um interruptor
7. WHEN o motorista liga ou desliga a opção no carro ou no celular THEN the app SHALL usar o novo valor na próxima desconexão

**Independent Test**: no emulador, opção ligada no carro; vídeo tocando; fechar e reabrir o DHU; o YT Auto volta no mesmo vídeo.

---

## Edge Cases

- WHILE `resumeOnReconnect` está ligada, WHEN o Android Auto informa `CONNECTION_TYPE_NOT_CONNECTED` THEN the app SHALL deixar o card de mídia com o vídeo anterior (nada é tirado da sessão de mídia; RRES-08, achado do Verifier)

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| RRES-01 | P1 (AC 1) | Execute | Implemented |
| RRES-02 | P1 (AC 2) | Execute | Implemented |
| RRES-03 | P1 (AC 3) | Execute | Implemented |
| RRES-04 | P1 (AC 4) | Execute | Implemented |
| RRES-05 | P1 (AC 5) | Execute | Implemented |
| RRES-06 | P1 (AC 6) | Execute | Implemented |
| RRES-07 | P1 (AC 7) | Execute | Implemented |
| RRES-08 | Edge case | Execute | Implemented |

**Coverage:** 8 total, 8 mapped, 0 unmapped

## Sources

- Pedido do usuário na sessão de 2026-12-02: "rola de ter uma opção de continuar o vídeo?"
- Spec reconnect-home (`onCarConnection` em `YoutubeCarAppService.kt`); `Settings.kt` (`FLAGS`, `PHONE_GROUPS`, `CAR_SETTINGS`)

## Checks

**Build**: `./gradlew assembleDebug`

**Run resume**: `./gradlew testDebugUnitTest --rerun --tests dev.begati.youtubeauto.ReconnectResumeTest --tests dev.begati.youtubeauto.ReconnectHomeTest --tests dev.begati.youtubeauto.UiPolishTest --tests dev.begati.youtubeauto.I18nTest`

**C1** - Opção existe, desligada por padrão (RRES-01, AC 1)
Proof: run resume | ReconnectResumeTest > RRES-01 the option exists and is off by default PASSED

**C2** - Desligada, a desconexão esquece página e posição (RRES-02, AC 2)
Proof: run resume | ReconnectResumeTest > RRES-02 off, a disconnect forgets the page and the position PASSED

**C3** - Ligada, a desconexão mantém página e posição (RRES-03, AC 3)
Proof: run resume | ReconnectResumeTest > RRES-03 on, a disconnect keeps the page and the position PASSED

**C4** - Ligada, a tela abre o vídeo anterior na posição (RRES-04, AC 4)
Proof: run resume | ReconnectResumeTest > RRES-04 on, the car opens the previous video at its position PASSED

**C5** - Celular: grupo e posição (RRES-05, AC 5)
Proof: run resume | UiPolishTest > PSET-01 phone groups and order PASSED

**C6** - Carro: posição e ícone (RRES-06, AC 6)
Proof: run resume | UiPolishTest > CSET-01 car settings are quality speed captions navigation PASSED

**C7** - Textos nos 11 idiomas (RRES-05, AC 5)
Proof: run resume | I18nTest > all languages have the same strings as English PASSED

**C9** - O valor na hora da desconexão decide (RRES-07, AC 7)
Proof: run resume | ReconnectResumeTest > RRES-07 the value at the disconnect decides PASSED

**C8** - Trocar a opção vale na próxima desconexão; no carro, ligada volta no vídeo, desligada abre a inicial (RRES-04, RRES-06, RRES-07; AC 4, 6, 7)
Proof: walk - DHU 800x480 no emulador: ligar a opção nos ajustes do carro, vídeo tocando, fechar e reabrir o DHU: mesmo vídeo na posição; desligar no carro, repetir: página inicial; a linha aparece nos ajustes do carro com interruptor

**C10** - Celular: ícone `ic_history` (RRES-05, AC 5)
Proof: run resume | UiPolishTest > PSET-02 every phone setting has its icon PASSED

**C11** - Celular: resumo ligado à opção (RRES-05, AC 5)
Proof: run resume | UiPolishTest > PSET-03 every switch has its summary PASSED

**C12** - Título e resumo em português com as palavras da spec (RRES-05, AC 5)
Proof: run resume | ReconnectResumeTest > RRES-05 the phone row reads the spec's words in Portuguese PASSED

**C13** - Ligada, a desconexão deixa o vídeo no card de mídia (RRES-08, edge case)
Proof: walk - DHU 800x480 no emulador: opção ligada, vídeo tocando, DHU fechado: `dumpsys media_session` ainda com a descrição do vídeo

## Handoff

**Walked:** 2026-12-02, orchestrator, DHU 800x480 on the emulator (AVD youtube_auto_test), debug build. Reach: the car's settings button (right strip), list scrolled down twice. C8: the row "Continuar vídeo ao reconectar" with `ic_history` and a switch, off on a fresh install; "Gestos" and "Mais opções no celular" still listed after it (9 rows, nothing cut). Switch on (`resumeOnReconnect=true` in prefs; `walk/car-setting-on.png`); "PREÇO da GPU CAIU do ESPAÇO" playing at 39 s; DHU killed (app process 25141 kept; C13: `dumpsys media_session` still `description=PREÇO da GPU CAIU do ESPAÇO` after the disconnect); DHU started again: Android Auto reopened YT Auto on the same video, playing at 70 s 30 s later, so from the saved position (`walk/on-reconnect-resumes.png`). Switch off in the car (`false` in prefs), DHU killed and started again: Início feed, media session empty (`walk/off-reconnect-home.png`). Phone: Configurações › No carro shows the row after "Página inicial" with the summary and off, the value the car set (`walk/phone-setting.png`).
**Dispatched:** Verifier at 83deb7e (2026-12-02) - returned
