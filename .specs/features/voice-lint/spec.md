# Voice Lint Specification

**Approved**: 2026-12-11 - user: "aprovado, pode implementar os dois"

## Problem Statement

Sugestão aceita pelo usuário (2026-12-11, "pode fazer o 1 e o 2 com tlc"). O `./gradlew lintDebug` falha no master com
dois erros, então o lint não pode ser um gate no CI:

1. `MissingIntentFilterForMediaSearch`: o Android Auto pede uma activity com o intent
   `android.media.action.MEDIA_PLAY_FROM_SEARCH`. O app já trata a voz pela sessão de mídia (`onPlayFromSearch` em
   `YoutubeScreen` e `idleCallback`), mas não tem essa porta de entrada pelo celular ("Ok Google, toca X no YT Auto"
   quando o YT Auto não é a mídia ativa).
2. `NewApi`: `android:windowOptOutEdgeToEdgeEnforcement` (API 35) está no tema base, com minSdk 29.

## Goals

- [ ] Pedido de voz pelo intent de busca toca o primeiro resultado no carro, como a voz pela sessão de mídia.
- [ ] `lintDebug` sem erros, e o CI roda o lint a cada push.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Zerar os 29 avisos do lint | user: "Sim, falha só com erro (Recomendado)" |
| Mudar a busca em si (`searchToPlay`) | Já existe e funciona pela sessão de mídia |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Busca por voz | Implementar a porta de entrada (intent `MEDIA_PLAY_FROM_SEARCH`), não suprimir a regra | Escolha do usuário | y - user: "Implementar busca por voz" |
| Onde fica | Na `ShareActivity` (sem tela, só um aviso curto): o intent manda a busca para a sessão de mídia (`playFromSearch`), que já toca no carro ou guarda para quando a tela do carro abrir | Reusa o caminho do "Compartilhar" e o `searchToPlay` | y - segue "Implementar busca por voz" |
| Aviso no celular | Mudou depois do Verifier: textos próprios e neutros, "Buscando no carro" com o carro tocando e "Busca guardada: ela roda quando você abrir o YT Auto no carro" sem; pedido sem texto e sem carro, nenhum aviso | A busca roda depois do aviso e pode terminar na página de resultados, então "Tocando no carro" podia ser falso | y - achado do Verifier |
| Pedido sem texto | Retoma o vídeo (`playFromSearch` vazio já faz isso na sessão) | Comportamento padrão do Android para busca vazia | y - documentação do Android |
| Tema edge-to-edge | `AppTheme` herda de `Base.AppTheme` em `values/` e em `values-v35/`; o v35 só acrescenta o opt-out. Sem mudança de comportamento (abaixo da API 35 ele já era ignorado) | Corrige o `NewApi`; a herança vem do Verifier, para um item novo no tema base chegar também ao Android 15+ | y - sem efeito visível; achado do Verifier |
| Lint no CI | `./gradlew test lintDebug assembleDebug` no `ci.yml`; falha só com erro | Escolha do usuário | y - user: "Sim, falha só com erro (Recomendado)" |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: Voz pelo celular toca no carro ⭐ MVP

**User Story**: Como motorista, quero pedir "Ok Google, toca X no YT Auto" e ver o vídeo tocar no carro, mesmo que o YT Auto não seja a mídia ativa.

**Why P1**: É a busca por voz que o usuário escolheu.

**Acceptance Criteria**:

1. WHEN o app recebe `MEDIA_PLAY_FROM_SEARCH` com um texto THEN the app SHALL mandar o texto para a sessão de mídia (`playFromSearch`), que toca o primeiro resultado no carro ou o guarda até a tela do carro abrir
2. WHEN o app recebe `MEDIA_PLAY_FROM_SEARCH` sem texto THEN the app SHALL mandar a busca vazia para a sessão, que retoma o vídeo
3. WHEN o app recebe `MEDIA_PLAY_FROM_SEARCH` THEN the app SHALL não abrir tela no celular, só o aviso curto

**Independent Test**: no emulador com o carro aberto, `adb shell am start -a android.media.action.MEDIA_PLAY_FROM_SEARCH --es query "lofi"`: o carro abre um vídeo de lofi.

---

### P2: Lint como gate

**User Story**: Como mantenedor, quero o lint sem erros e rodando no CI, para que um erro novo quebre o build.

**Why P2**: Pedido junto, menor risco.

**Acceptance Criteria**:

4. WHEN `./gradlew lintDebug` roda THEN the build SHALL terminar com 0 erros
5. WHEN há push no master ou pull request THEN the CI SHALL rodar o `lintDebug`
6. WHILE o celular tem Android 15 ou mais the app SHALL manter o conteúdo abaixo da barra de ações, como hoje

**Independent Test**: `./gradlew lintDebug` passa; o tema `values-v35` tem o opt-out (o emulador é Android 14, então a prova é o teste do recurso).

---

## Edge Cases

- WHEN outro app manda o intent com um texto longo ou com símbolos THEN the app SHALL buscar o texto como está (o `searchToPlay` codifica a URL)

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| VOICE-01 | P1 (AC 1) | Execute | Done |
| VOICE-02 | P1 (AC 2) | Execute | Done |
| VOICE-03 | P1 (AC 3) | Execute | Done |
| LINT-01 | P2 (AC 4) | Execute | Done |
| LINT-02 | P2 (AC 5) | Execute | Done |
| LINT-03 | P2 (AC 6) | Execute | Done |

**Coverage:** 6 total, 6 mapped to checks, 0 unmapped

## Sources

- Relatório do lint no master (2026-12-11): `MissingIntentFilterForMediaSearch` em `AndroidManifest.xml:23`, `NewApi` em `values/themes.xml:8`; 2 erros, 29 avisos
- `YoutubeCarAppService.kt` `searchToPlay`, `idleCallback`; `YoutubeScreen.kt` `onPlayFromSearch`; `PhoneActivities.kt` `ShareActivity`
- https://developer.android.com/training/auto/audio/index.html#support_voice

---

## Success Criteria

- [ ] CI verde com `lintDebug`; pedido de voz pelo intent toca no carro.

---

## Checks

**Build**: `./gradlew assembleDebug`
**Run unit**: `./gradlew testDebugUnitTest --rerun --tests dev.begati.youtubeauto.VoiceLintTest`
**Run lint**: `./gradlew -q lintDebug && tail -1 app/build/intermediates/lint_intermediate_text_report/debug/lintReportDebug/lint-results-debug.txt`

Execution plan (tasks implicit): 1. intent-filter na `ShareActivity` e o ramo de busca, `VoiceLintTest` (`AndroidManifest.xml`, `PhoneActivities.kt`) - `feat(phone): take voice searches from the phone's assistant`; 2. tema em `values-v35`, `lintDebug` no `ci.yml`, teste do CI - `build: make lint pass and run it in CI`.

**C1** - O manifesto tem uma activity com `MEDIA_PLAY_FROM_SEARCH` e categoria DEFAULT (VOICE-01, AC 1)
Proof: run unit | VOICE-01 an activity takes the voice search intent PASSED

**C2** - O texto do intent vira a busca da sessão; sem texto, busca vazia (VOICE-01, VOICE-02, AC 1-2)
Proof: run unit | VOICE-02 the intent's query is what the session searches, blank when there is none PASSED

**C3** - No emulador com o carro aberto, o intent com "lofi" abre um vídeo de lofi no carro (VOICE-01, AC 1)
Proof: walk - `adb shell am start -a android.media.action.MEDIA_PLAY_FROM_SEARCH -p dev.begati.youtubeauto --es query lofi` e captura do DHU; sem `--es query`, com o vídeo pausado, ele volta a tocar

**C4** - No emulador, o intent não abre tela no celular, só o aviso curto (VOICE-03, AC 3)
Proof: walk - `dumpsys activity` sem a `ShareActivity` depois do intent, aviso visto na tela do celular

**C5** - `lintDebug` termina com 0 erros (LINT-01, AC 4)
Proof: run lint | 0 errors

**C6** - O CI roda `lintDebug` (LINT-02, AC 5)
Proof: run unit | LINT-02 CI runs lintDebug PASSED

**C7** - O tema do Android 15+ (`values-v35`) mantém o opt-out do edge-to-edge sobre o mesmo tema base (LINT-03, AC 6)
Proof: run unit | LINT-03 the Android 15 theme keeps the edge-to-edge opt-out PASSED

## Handoff

**Settled mid-build:** none
**Dispatched:** Verifier at HEAD 47e1498 (diff 0bc4bcb..47e1498) - returned; no screens sub-agent (no capture)
**Walked:** 2026-12-11, orchestrator, AVD youtube_auto_test (Android 14) + DHU 800x480, debug build of the voice change, YT Auto open in the car on Início. C3: `adb shell am start -a android.media.action.MEDIA_PLAY_FROM_SEARCH -p dev.begati.youtubeauto --es query lofi`: the car opened "lofi hip hop radio 📚 beats to relax/study to" (Lofi Girl), session PLAYING with that title. Without `-p` the phone shows Android's app chooser (YouTube Music takes the intent too); the assistant names the package. C4: after the intent the resumed activity stays Android Auto's settings (no ShareActivity), and the toast "Tocando no carro" shows on the phone. Round 2 (after the Verifier, debug build of the fix): the "lofi" intent shows the toast "Buscando no carro" and the car plays "lofi hip hop radio" (session PLAYING with that title); blank intent (`am start -a android.media.action.MEDIA_PLAY_FROM_SEARCH -p dev.begati.youtubeauto`, no query) after `cmd media_session dispatch pause`: PAUSED -> PLAYING within 3 s, 3 of 3 (a first try right after a pause still read PAUSED after a 10 s poll; not reproduced in 4 more runs); no ShareActivity left in `dumpsys activity`; the phone app on Android 14 looks as before (dark theme, strip, bar). Round 3 (C7 on a real Android 15): new AVD yt_android15 (system-images;android-35;google_apis;x86_64, API 35), debug build of e5aaff0: the action bar sits below the status bar and the install strip shows whole below it. Control build with the opt-out removed from values-v35: the content slides under the action bar, the strip hidden behind it with only a clipped "Get KingInstaller" showing. So the v35 item is what keeps the layout.
