# Autoplay Setting Specification

**Approved**: 2026-12-06 - user: "aprovado, segue"

## Problem Statement

YT Auto follows YouTube's autoplay switch, but in the car's fullscreen player YouTube's top controls (where that switch
lives) are hidden, so a driver cannot turn autoplay on. Autoplay is stored per WebView in YouTube's `PREF` cookie
(`f5`, bit 0x10000 = off; seen 20000 on, 30000 off on 2026-12-06), not in the YouTube account, so having it on in the
YouTube app does not help. With it off, every video ends in the "Back to Home" countdown (issue #14, and a comment on
#13). The workaround (turn fullscreen off, tap the switch half under the pause button, turn fullscreen on) is too
obscure for a new user.

## Goals

- [ ] A new user gets the next video after each video ends without any setup.
- [ ] A user who wants videos to stop at the end can turn that off on the phone.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Changing the end countdown (spec video-end) | It already covers "nothing comes next" |
| Playlists | YouTube moves a playlist on by itself (spec next-video) |
| Showing YouTube's own switch in the fullscreen player | The phone setting replaces it |
| Syncing with the YouTube app or the YouTube account | Autoplay is a per-WebView cookie; the account does not hold it |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Default value | On | YouTube's own default; the request is that a new user does not need the procedure | y - user: "Ligada (Recomendado)" |
| Where the switch lives | Phone settings, Playback group, after "Fullscreen when opening a video" | Car settings hold only what a driver changes while watching | y - user: "Só no celular (Recomendado)" |
| Who wins when YouTube's switch shows the other state | The app setting: the switch is flipped back | One place decides; the switch is hidden in fullscreen anyway | y - user: "A opção do app (Recomendado)" |
| Labels | "Reproduzir o próximo vídeo" / "Toca o próximo vídeo sugerido pelo YouTube quando um vídeo termina" (EN "Autoplay next video" / "Plays YouTube's next pick when a video ends"), in every app language | Driver's words; `I18nTest` | n |
| How the setting reaches YouTube | Written into the `PREF` cookie's `f5` before the car page loads, keeping the cookie's other prefs and bits | YouTube reads the cookie as the page starts; its switch is missing from some pages | y - measured 2026-12-06 |
| Autoplay state when YouTube's switch is not in the page | Always the setting's value, even when the page reported a switch state (Verifier: the page keeps a stale state across videos) | The cookie carries the setting and the page flips the switch to it, so the setting is the truth | n |
| Setting changed on the phone while a video is open in the car | The cookie is rewritten at once (YoutubeScreen's phone-options listener); the page's switch follows on its next tick | Same live behavior as the other phone options | n |

**Open questions:** none - the rows marked `n` are defaults for the user to correct at approval.

---

## User Stories

### P1: Autoplay without setup ⭐ MVP

**User Story**: As a driver, I want the next video to start when one ends, without hunting for YouTube's hidden switch.

**Why P1**: It is the whole request (issue #14).

**Acceptance Criteria**:

1. The app SHALL show a phone setting "Reproduzir o próximo vídeo" in the Playback group, on by default
2. WHEN the car page loads THEN the app SHALL set YouTube's `PREF` cookie autoplay bit to the setting (bit 0x10000 of `f5` cleared when on, set when off) and keep every other pref and bit
3. IF there is no `PREF` cookie THEN the app SHALL write `f5=20000` when the setting is on and `f5=30000` when off
4. WHEN YouTube's autoplay switch is in the page showing the other state than the setting THEN the app SHALL flip it to the setting
5. WHERE the setting is on, WHEN a video outside a playlist ends and YouTube's switch is not in the page THEN the app SHALL start the next video at once
6. WHERE the setting is off, WHEN a fullscreen video ends and YouTube's switch is not in the page THEN the app SHALL start the end countdown at once
7. The setting's title and summary SHALL exist in every app language

**Independent Test**: on the emulator with autoplay off in the cookie and the setting on, open a video in the car, seek to its end: the next video starts and the cookie reads `f5=20000`.

---

## Edge Cases

- IF the `PREF` cookie holds an `f5` that is not hex THEN the app SHALL treat it as `20000` before applying the setting

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| AUTO-01 | P1: Autoplay without setup (AC1) | Execute | Verified |
| AUTO-02 | P1: Autoplay without setup (AC2) | Execute | Verified |
| AUTO-03 | P1: Autoplay without setup (AC3, edge case) | Execute | Verified |
| AUTO-04 | P1: Autoplay without setup (AC4) | Execute | Verified |
| AUTO-05 | P1: Autoplay without setup (AC5) | Execute | Verified |
| AUTO-06 | P1: Autoplay without setup (AC6) | Execute | Verified |
| AUTO-07 | P1: Autoplay without setup (AC7) | Execute | Verified |
| AUTO-08 | P1: Autoplay without setup (AC5-6, stale switch) | Execute | Verified |

**Coverage:** 7 total, 0 mapped to tasks.

## Sources

- GitHub issue #14 "AutoPlay" - the request
- Emulator measurement 2026-12-06 - cookie `PREF f5` 30000 off / 20000 on; YouTube's switch `.ytwAutonavToggleButtonHost` with `aria-pressed`

---

## Success Criteria

- [ ] On a fresh install, a video outside a playlist is followed by the next one with no setup.

---

## Execution Plan

1. ✅ Phone setting and its labels → files: Settings.kt, strings.xml (11 languages), AutoplayTest.kt → verify: run unit → commit: `feat: add the autoplay phone setting`
2. ✅ Setting into YouTube's PREF cookie before the car page loads → files: ScreenRules.kt, YoutubeScreen.kt, AutoplayTest.kt → verify: run unit → commit: `feat: write the autoplay setting into youtube's cookie`
3. ✅ YouTube's switch follows the setting; an unseen switch reads as the setting → files: PageScripts.kt, ScreenRules.kt, YoutubeScreen.kt, AutoplayTest.kt → verify: run unit + walk → commit: `feat: keep youtube's autoplay switch on the phone setting`

## Checks

**Build**: `./gradlew assembleDebug`
**Run unit**: `./gradlew testDebugUnitTest --rerun`

**C1** - The phone's Playback group shows "Reproduzir o próximo vídeo" right after "Tela cheia ao abrir vídeo", on by default (AUTO-01, AC 1)
Proof: run unit | AUTO-01 the autoplay setting follows fullscreen in Playback and is on by default PASSED

**C2** - The cookie's f5 autoplay bit follows the setting and every other pref and bit stays (AUTO-02, AC 2)
Proof: run unit | AUTO-02 the autoplay bit follows the setting and other prefs stay PASSED

**C3** - Without a PREF cookie, or with an f5 that is not hex, the cookie gets f5=20000 when on and f5=30000 when off (AUTO-03, AC 3, edge case)
Proof: run unit | AUTO-03 a missing cookie or a broken f5 gets 20000 on and 30000 off PASSED

**C4** - YouTube's switch showing the other state is flipped to the setting (AUTO-04, AC 4)
Proof: walk - emulator: setting on, YouTube's switch turned off by script on a car video page; within a second the switch reads aria-pressed true and the cookie f5=20000

**C5** - Setting on, switch not in the page: a video that ends outside a playlist starts the next at once (AUTO-05, AC 5)
Proof: run unit | AUTO-05 with the setting on an unseen switch starts the next video at once PASSED

**C6** - Setting off, switch not in the page: a fullscreen video that ends starts the countdown at once (AUTO-06, AC 6)
Proof: run unit | AUTO-06 with the setting off an unseen switch starts the countdown at once PASSED

**C8** - A switch state seen on an earlier video never overrides the setting at a video's end (AUTO-08, AC 5-6, Verifier finding)
Proof: run unit | AUTO-08 a switch state seen on an earlier video never overrides the setting PASSED

**C7** - Title and summary exist in every app language (AUTO-07, AC 7)
Proof: run unit | AUTO-07 the autoplay labels exist in every language PASSED

---

## Handoff

**Settled mid-build:** none
**Dispatched:** Verifier at HEAD ba5542c (diff c6a2ff3..ba5542c), returned FAIL with 2 findings, both closed in 47fa1a0; no screens sub-agent (no capture)
**Walked:** 2026-12-06, orchestrator, AVD `youtube_auto_test` + DHU 800x480, debug build (`./gradlew installDebug`), signed in. C1: phone > gear > Configurações shows "Reproduzir o próximo vídeo" on, under "Tela cheia ao abrir vídeo" (`walk/c1-phone-settings.png`). Cookie: was `f5=30000` before the install; after it the car page reads `PREF=tz=America.Sao_Paulo&f7=100&f6=40000000&f5=20000`. C4: fullscreen on, video opened from the car feed and reloaded until YouTube's switch was in the page (it is absent on most loads); a script click turned it off (`aria-pressed` false, `f5=30000`); 0.5 s later it read true and `f5=20000`. P1 independent test: setting on, fullscreen on, switch absent; seek to 3 s before the end: the next video (`w4yKVmYytgY`) started within ~3 s, no countdown (`walk/p1-next-video.png`). C6 (L-004, the other path): setting turned off on the phone with the car open: cookie `f5=30000` at once; seek to the end: "Voltando para Início" at once (`walk/c6-setting-off-countdown.png`). Setting turned back on afterwards (`f5=20000`).
