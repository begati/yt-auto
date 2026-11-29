# Wheel Hold Specification

**Approved**: 2026-11-28 - user: "pode"

## Problem Statement

Issue #8 (GitHub): "Would be nice to longpress on steeringwheel controls to seek forward or backward." Hoje próximo e
anterior do volante só trocam de vídeo. O Android Auto entrega a tecla crua ao app (`KeyEvent` DOWN e UP em
`onMediaButtonEvent`, medido no DHU em 2026-11-28), mas cada central manda o "segurar" de um jeito: DOWN ao apertar e UP
ao soltar, DOWN repetido, DOWN e UP juntos ao soltar (roda da Renault) ou uma tecla própria de avanço
(`KEYCODE_MEDIA_FAST_FORWARD`/`REWIND`), que o app hoje ignora.

## Goals

- [ ] Segurar próximo/anterior no volante avança/volta o vídeo em passos de 10 s, nas centrais que mandam o segurar.
- [ ] Centrais que mandam DOWN e UP juntos (roda da Renault) continuam exatamente como hoje.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Configuração de tempo do passo ou do segurar | Pedido não pede; 10 s é o passo que o app já usa |
| Mudar os botões do card de mídia do Android Auto | Declarar `ACTION_FAST_FORWARD` mudaria o card; as teclas são tratadas sem declarar |
| Segurar no toque da tela (barra lateral, card) | Issue fala do volante |
| Validar em carro real | Usuário não tem central com segurar; prova no emulador e no DHU |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Quando o toque curto pula | No UP (soltar), não mais no DOWN | Só no UP se sabe que não foi segurar; DOWN e UP juntos (Renault, DHU) pulam no mesmo instante de hoje | y - user: "pode implementar o long press conforme vc sugeriu" |
| Tempo para virar "segurar" | 500 ms com o botão apertado | Proposta aceita pelo usuário | y - user: "pode implementar o long press conforme vc sugeriu" |
| Passo e ritmo | 10 s a cada 500 ms, o primeiro ao virar segurar | Mesmo passo do -10/+10 do app; proposta aceita | y - user: "pode implementar o long press conforme vc sugeriu" |
| Repeat da central | DOWN com `repeatCount > 0` ou `FLAG_LONG_PRESS` vira segurar na hora, sem esperar 500 ms | É a central dizendo que está segurando | y - user: "pode implementar o long press conforme vc sugeriu" |
| Trava 1: UP perdido | Para de avançar depois de 3 s sem receber repeat nem UP | Proposta aceita; limita o estrago a 60 s de avanço | y - user: "pode implementar o long press conforme vc sugeriu" |
| Trava 2: central que só manda DOWN | DOWN novo sem UP do anterior: pula na hora e, até a tela do carro fechar, pula no DOWN sem esperar | Proposta aceita. O primeiro toque nessa central ainda avança até a trava 1; só o segundo revela a central | y - user: "pode implementar o long press conforme vc sugeriu" |
| Teclas de avanço da central | `FAST_FORWARD` = +10 s, `REWIND` = -10 s, uma vez por DOWN novo (`repeatCount == 0`) | Repeat do Android chega a cada ~50 ms: avançar em cada um pularia minutos | y - user: "pode implementar o long press conforme vc sugeriu" |
| Fone Bluetooth no celular | Mesma regra | Mesma sessão de mídia recebe as teclas; não há como separar e não há motivo | y - user: "pode implementar o long press conforme vc sugeriu" |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: Segurar próximo/anterior avança/volta o vídeo ⭐ MVP

**User Story**: Como motorista com volante que manda o segurar, quero segurar próximo/anterior para avançar/voltar no vídeo, sem tirar a mão do volante.

**Why P1**: É o pedido da issue #8.

**Acceptance Criteria**:

1. WHEN a central manda DOWN e UP de próximo sem segurar 500 ms THEN the app SHALL abrir o próximo vídeo uma vez e não avançar o vídeo atual
2. WHEN a central manda DOWN e UP de anterior sem segurar 500 ms THEN the app SHALL fazer o anterior de hoje (vídeo anterior, ou início do vídeo sem anterior) uma vez
3. WHEN próximo fica apertado 500 ms THEN the app SHALL avançar o vídeo 10 s e repetir +10 s a cada 500 ms enquanto continuar apertado
4. WHEN anterior fica apertado 500 ms THEN the app SHALL voltar o vídeo 10 s e repetir -10 s a cada 500 ms enquanto continuar apertado
5. WHEN o UP chega depois do segurar THEN the app SHALL parar de avançar e não trocar de vídeo
6. WHEN chega DOWN de próximo/anterior com `repeatCount > 0` ou `FLAG_LONG_PRESS` THEN the app SHALL começar o segurar na hora, sem esperar 500 ms

**Independent Test**: no emulador, `adb shell input keyevent --longpress KEYCODE_MEDIA_NEXT` avança o vídeo e não troca; no DHU, `keycode media_next` troca de vídeo.

---

### P1: Travas para centrais estranhas ⭐ MVP

**User Story**: Como motorista com qualquer central, quero que o segurar nunca deixe o vídeo correndo sozinho nem estrague o pular.

**Why P1**: Sem carro para testar, as travas são o que protege quem já usa o app.

**Acceptance Criteria**:

7. IF o segurar passa 3 s sem receber repeat nem UP THEN the app SHALL parar de avançar
8. IF chega DOWN novo de próximo/anterior sem UP do DOWN anterior THEN the app SHALL trocar de vídeo na hora
9. WHILE a central já mandou um DOWN sem UP nesta tela do carro the app SHALL trocar de vídeo no DOWN, sem esperar o UP nem segurar

---

### P2: Teclas de avanço da central

**User Story**: Como motorista cuja central manda avançar/retroceder como tecla própria, quero que essas teclas avancem/voltem o vídeo.

**Why P2**: Barato e cobre outro jeito de "segurar"; não é o pedido literal.

**Acceptance Criteria**:

10. WHEN chega DOWN novo de `KEYCODE_MEDIA_FAST_FORWARD` THEN the app SHALL avançar o vídeo 10 s
11. WHEN chega DOWN novo de `KEYCODE_MEDIA_REWIND` THEN the app SHALL voltar o vídeo 10 s
12. The app SHALL manter os botões do card de mídia do Android Auto como estão (anterior, -10 s, play/pausa, +10 s, próximo)

---

## Edge Cases

- IF chega UP sem DOWN antes THEN the app SHALL ignorar
- WHEN outra tecla (play, pausa) chega THEN the app SHALL tratar como hoje

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| WH-01 | P1 segurar (AC 1) | Tasks | Pending |
| WH-02 | P1 segurar (AC 2) | Tasks | Pending |
| WH-03 | P1 segurar (AC 3) | Tasks | Pending |
| WH-04 | P1 segurar (AC 4) | Tasks | Pending |
| WH-05 | P1 segurar (AC 5) | Tasks | Pending |
| WH-06 | P1 segurar (AC 6) | Tasks | Pending |
| WH-07 | P1 travas (AC 7) | Tasks | Pending |
| WH-08 | P1 travas (AC 8) | Tasks | Pending |
| WH-09 | P1 travas (AC 9) | Tasks | Pending |
| WH-10 | P2 teclas (AC 10) | Tasks | Pending |
| WH-11 | P2 teclas (AC 11) | Tasks | Pending |
| WH-12 | P2 teclas (AC 12) | Tasks | Pending |

**Coverage:** 12 total, 0 mapped to tasks, 12 unmapped ⚠️

## Sources

- GitHub issue #8 - o pedido
- Medição no DHU (2026-11-28): `keycode media_next` chega em `onMediaButtonEvent` como DOWN e UP com 1 ms de diferença, `repeatCount=0`

---

## Success Criteria

- [ ] No emulador, `input keyevent --longpress KEYCODE_MEDIA_NEXT` avança o vídeo sem trocar.
- [ ] No DHU, `keycode media_next` troca de vídeo como antes.
