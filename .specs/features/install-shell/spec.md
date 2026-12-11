# Install Shell Specification

**Approved**: 2026-12-11 - user: "aprovado, pode implementar os dois"

## Problem Statement

Sugestão aceita pelo usuário (2026-12-11, "pode fazer o 1 e o 2 com tlc"). O aviso de instalação (feature install-check)
só confere quem instalou ("Installed by", `installingPackageName`). Quem instala pelo computador com
`adb install -i com.android.vending` fica com "Installed by: com.android.vending" e "Requested by: com.android.shell": o
app diz que está tudo certo, mas o Android Auto 14 ou mais novo recusa essa instalação (guia de solução de problemas,
passo 4). O usuário fica sem aviso e sem saber por que o carro mostra só o player.

## Goals

- [ ] Instalação pedida pelo shell (adb) mostra o aviso, com um texto que diz que o problema é o computador.
- [ ] As instalações certas (KingInstaller, Play Store) continuam sem aviso.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Outros "Requested by" além de `com.android.shell` | Só o shell tem recusa conhecida pelo Android Auto (guia, passo 4) |
| Android 10 (API 29) | `InstallSourceInfo` é do Android 11; no 10 o app continua conferindo só o instalador |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Texto do aviso | Título e texto próprios nos 11 idiomas: "Instalado pelo computador" / "O Android Auto recusa apps instalados pelo adb. Desinstale o YT Auto e reinstale pelo KingInstaller." | Diz a causa, que os textos atuais não dizem | y - user: "Texto próprio (Recomendado)" |
| Qual texto vence | O do shell vence o do KingInstaller e o do Xiaomi | A causa é a mesma em qualquer celular | y - segue a escolha do texto próprio |
| Onde o aviso aparece | Nos mesmos lugares de hoje: faixa no app do celular e notificação quando o carro conecta | Reusa install-check | y - segue a escolha do texto próprio |
| "Ignorar" | Funciona como hoje (vale para esta instalação) | Reusa install-check | y - segue a escolha do texto próprio |
| Quem pediu a instalação | `InstallSourceInfo.initiatingPackageName` (Android 11+) | É o "Requested by" que o KingInstaller mostra | y - documentação do Android |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: Aviso para instalação pelo computador ⭐ MVP

**User Story**: Como usuário que instalou o YT Auto pelo computador, quero que o app me avise que o Android Auto vai
recusar essa instalação, para reinstalar do jeito certo antes de ir para o carro.

**Why P1**: É o pedido.

**Acceptance Criteria**:

1. WHEN a instalação foi pedida por `com.android.shell` THEN the app SHALL mostrar o aviso, mesmo com o instalador `com.android.vending`
2. WHEN o aviso é de instalação pelo shell THEN the app SHALL mostrar o título "Instalado pelo computador" e o texto que manda desinstalar e reinstalar pelo KingInstaller, no lugar dos textos do KingInstaller e do Xiaomi
3. WHEN o instalador é `com.android.vending` e quem pediu não é o shell (KingInstaller, Play Store) THEN the app SHALL não mostrar o aviso
4. WHEN o usuário ignorou o aviso desta instalação THEN the app SHALL não mostrar o aviso, como hoje
5. WHILE o celular tem Android 10 the app SHALL conferir só o instalador, como hoje

**Independent Test**: no emulador, `adb install -i com.android.vending` do APK e abrir o app no celular: a faixa mostra "Instalado pelo computador".

---

## Edge Cases

- IF ler quem pediu a instalação falha THEN the app SHALL conferir só o instalador, como hoje
- WHEN o texto do shell é traduzido THEN every language SHALL ter o título e o texto (I18nTest)

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| SHELL-01 | P1 (AC 1) | Execute | Done |
| SHELL-02 | P1 (AC 2) | Execute | Done |
| SHELL-03 | P1 (AC 3) | Execute | Done |
| SHELL-04 | P1 (AC 4) | Execute | Done |
| SHELL-05 | P1 (AC 5) | Execute | Done |

**Coverage:** 5 total, 5 mapped to checks, 0 unmapped

## Sources

- `docs/troubleshooting.md` passo 4: "Installed by" Play Store com "Requested by" `com.android.shell` é recusado pelo Android Auto 14+
- `.specs/features/install-check/spec.md` - o aviso que esta feature estende
- Android `InstallSourceInfo.getInitiatingPackageName()` (API 30)

---

## Success Criteria

- [ ] Ninguém que instalou pelo adb fica sem aviso no Android 11+.

---

## Checks

**Build**: `./gradlew assembleDebug`
**Run unit**: `./gradlew testDebugUnitTest --rerun --tests dev.begati.youtubeauto.InstallCheckTest --tests dev.begati.youtubeauto.I18nTest`

Execution plan (tasks implicit): 1. `installWarning` e `installTexts` ganham quem pediu a instalação, strings nos 11 idiomas, testes (`InstallCheck.kt`, `strings.xml`, `InstallCheckTest.kt`) - `feat(phone): warn when the install was requested by adb`.

**C1** - Instalação pedida pelo shell avisa, mesmo com instalador Play Store (SHELL-01, AC 1)
Proof: run unit | SHELL-01 an install requested by the shell warns even with the Play Store as installer PASSED

**C2** - Aviso do shell usa título e texto próprios, no lugar do KingInstaller e do Xiaomi (SHELL-02, AC 2)
Proof: run unit | SHELL-02 the shell warning has its own title and text over the KingInstaller and Xiaomi ones PASSED

**C3** - Play Store pedida por outro app que não o shell não avisa (SHELL-03, AC 3)
Proof: run unit | SHELL-03 the Play Store as installer requested by another app does not warn PASSED

**C4** - Ignorar vale também para o aviso do shell (SHELL-04, AC 4)
Proof: run unit | SHELL-04 ignoring this install hides the shell warning too PASSED

**C5** - Sem quem pediu (Android 10 ou leitura falhou), confere só o instalador (SHELL-05, AC 5)
Proof: run unit | SHELL-05 with no requester known only the installer counts PASSED

**C6** - Todos os idiomas têm o texto do shell (edge case)
Proof: run unit | all languages have the same strings as English PASSED

**C7** - No emulador, `adb install -i com.android.vending` mostra a faixa "Instalado pelo computador" (SHELL-01, SHELL-02)
Proof: walk - instalar pelo adb com `-i com.android.vending`, abrir o app no celular e capturar a faixa

## Handoff

**Settled mid-build:** none
**Dispatched:** Verifier at HEAD 47e1498 (diff 0bc4bcb..47e1498) - returned; no screens sub-agent (no capture)
**Walked:** 2026-12-11, orchestrator, AVD youtube_auto_test (Android 14), debug build of the install-shell change. C7: `adb install -r -i com.android.vending app-debug.apk`; `dumpsys package` shows `installerPackageName=com.android.vending`, `initiatingPackageName=com.android.shell`; the phone app's strip reads "Instalado pelo computador" / "O Android Auto recusa apps instalados pelo adb. Desinstale o YT Auto e reinstale pelo KingInstaller." with "Abrir KingInstaller".
