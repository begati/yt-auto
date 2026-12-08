# Quality Pick Specification

**Approved**: 2026-12-07 - user: "1 pode corrigir"

## Problem Statement

The car page saves every quality change YouTube reports more than 5 s after the app set the quality, as if the user
had picked it (`PageScripts.kt:96-97`). YouTube also changes quality on its own: it steps a 4K video up from hd1440,
drops on a slow decoder, and plays the closest level on a video that lacks the saved one. Reproduced on the emulator
(2026-12-07): with `quality=hd2160` saved, `setPlaybackQualityRange('hd720','hd720')` called by script, with no tap
on any menu, turned the saved setting into `hd720`. Since 1440p and 4K exist (spec quality-4k), this is more likely to
hit.

## Goals

- [ ] The quality setting changes only when the user picks a quality, in the app's settings or in YouTube's quality menu.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Speed changes from YouTube's menu | Already guarded by the video id check; not reported |
| Picking "Auto" in YouTube's menu | Unchanged: the app does not save while its setting is Auto, as today |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| What counts as the user's pick | A tap on an item of YouTube's quality menu (a `[role=menuitem]` whose text holds a resolution like `1440p`), followed by the quality change within 3 s | The menu items are `button[role=menuitem]` with the resolution as text (probed 2026-12-07); a script or YouTube's own switch taps nothing | n |
| The 5 s guard after the app applies the quality | Replaced by the tap rule | The app's own call taps no menu, so the tap rule covers it | n |

**Open questions:** none - the rows marked `n` are defaults for the user to correct.

---

## User Stories

### P1: Only the user's pick is saved ⭐ MVP

**User Story**: As a user who picked a quality, I want it to stay, whatever YouTube does on its own.

**Why P1**: It is the bug.

**Acceptance Criteria**:

1. IF YouTube's playing quality changes with no tap on a quality item of YouTube's quality menu in the 3 s before THEN the app SHALL keep the saved quality setting
2. WHEN the user taps a quality item in YouTube's quality menu and the playing quality changes within 3 s THEN the app SHALL save that quality as the setting

**Independent Test**: With 4K saved, change the quality by script: the setting stays 4K. Pick 1440p in YouTube's menu: the setting becomes 1440p.

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| QPICK-01 | P1 (AC 1) | Execute | Verified |
| QPICK-02 | P1 (AC 2) | Execute | Verified |

**Coverage:** 2 total, 2 mapped to checks, 0 unmapped

---

## Sources

- Verifier finding of spec quality-4k (`.specs/features/quality-4k/verification.md`)
- Emulator repro, 2026-12-07 (Problem Statement)

---

## Success Criteria

- [ ] The repro above leaves `quality=hd2160` in `shared_prefs/settings.xml`

---

## Checks

**Build**: `./gradlew assembleDebug`

**C1** - A quality change with no menu tap leaves the setting (QPICK-01, AC 1)
Proof: walk - car emulator: `quality=hd2160` saved, a video playing; DevTools `setPlaybackQualityRange('hd720','hd720')`; 6 s later `getPlaybackQuality()` = hd720 and `settings.xml` still reads `quality=hd2160`

**C2** - A pick in YouTube's quality menu is saved (QPICK-02, AC 2)
Proof: walk - car emulator: same video; DevTools clicks the player settings button, "Qualidade", then the `1440p` menu item; 3 s later `settings.xml` reads `quality=hd1440`

---

## Handoff

**Walked:** 2026-12-07, orchestrator, AVD `youtube_auto_test` + DHU 800x480, debug build with the fix (`./gradlew installDebug`), signed in, video `LXb3EKWsInQ` playing in the car page. Before the fix, the repro in the Problem Statement turned `quality=hd2160` into `hd720`. With the fix: setting read `hd720` (left over from the repro); DevTools clicked the player settings button, "Qualidade", then the `2160p` menu item: `settings.xml` read `quality=hd2160` 4 s later. C1: 3 s after that, `setPlaybackQualityRange('hd720','hd720')` by script: 6 s later the player was at hd720 and the setting still `hd2160`. C2: menu, "Qualidade", `1440p`: the player at hd1440 and the setting `hd1440` 3 s later.
**Dispatched:** Verifier at HEAD 1031434 (diff 447c268..1031434); no screens sub-agent (no capture)
