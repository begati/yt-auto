# NewTube Picks Tasks

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-spec-driven` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Design**: none - inline (one CSS block and one config file)
**Status**: Approved
**Approved**: 2026-12-06 - user: "sim"
**Build**: `./gradlew assembleDebug`
**Run unit**: `./gradlew testDebugUnitTest --rerun`

---

## Test Coverage Matrix

> Generated from codebase, project guidelines, and spec - confirm before Execute. Guidelines found: none - strong defaults applied; style from `app/src/test/.../TitleWithStripsTest.kt` and the earlier features' `## Checks`.

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Page scripts (`PageScripts.kt` strings, `ScreenRules.kt`) | unit + walk | Each AC's rule asserted on the injected CSS/JS; timing on the DHU by walk | `app/src/test/java/dev/begati/youtubeauto/*Test.kt` | `./gradlew testDebugUnitTest --rerun` |
| DHU profiles (`scripts/dhu/*.ini`) | none | walk: the DHU opens with the profile | `scripts/dhu/*.ini` | build gate only |
| Cold start (no code) | walk | Both ACs walked on the DHU | - | - |

## Gate Check Commands

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | After tasks with unit tests only | `./gradlew testDebugUnitTest --rerun` |
| Build | After config-only tasks and at the end | `./gradlew assembleDebug` |

---

## Execution Plan

### Phase 1: Car screen

```
T1 → T2
```

---

## Task Breakdown

### T1: DHU profile of the Sony XAV-AX8500 ✅

**What**: Add `scripts/dhu/xav-ax8500.ini`: 1280x720, 145 dpi, touch on, touchpad and controller off, 30 fps, the same sensors as the other profiles.
**Where**: `scripts/dhu/xav-ax8500.ini`
**Depends on**: None
**Reuses**: `scripts/dhu/m7-720p.ini` layout; `scripts/car-emulator.sh` already reads `DHU_CONFIG`
**Requirement**: NTP-05

**Done when**:

- [x] `DHU_CONFIG=xav-ax8500 scripts/car-emulator.sh` opens the DHU at 1280x720 and the app shows its page there (walk)
- [x] Gate check passes: `./gradlew assembleDebug`

**Tests**: none
**Gate**: build

**Commit**: `chore(dhu): add the Sony XAV-AX8500 profile`

---

## Checks`.

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Page scripts (`PageScripts.kt` strings, `ScreenRules.kt`) | unit + walk | Each AC's rule asserted on the injected CSS/JS; timing on the DHU by walk | `app/src/test/java/dev/begati/youtubeauto/*Test.kt` | `./gradlew testDebugUnitTest --rerun` |
| DHU profiles (`scripts/dhu/*.ini`) | none | walk: the DHU opens with the profile | `scripts/dhu/*.ini` | build gate only |
| Cold start (no code) | walk | Both ACs walked on the DHU | - | - |

## Gate Check Commands

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | After tasks with unit tests only | `./gradlew testDebugUnitTest --rerun` |
| Build | After config-only tasks and at the end | `./gradlew assembleDebug` |

---

## Execution Plan

### Phase 1: Car screen

```
T1 → T2
```

---

## Task Breakdown

### T1: DHU profile of the Sony XAV-AX8500 ✅

**What**: Add `scripts/dhu/xav-ax8500.ini`: 1280x720, 145 dpi, touch on, touchpad and controller off, 30 fps, the same sensors as the other profiles.
**Where**: `scripts/dhu/xav-ax8500.ini`
**Depends on**: None
**Reuses**: `scripts/dhu/m7-720p.ini` layout; `scripts/car-emulator.sh` already reads `DHU_CONFIG`
**Requirement**: NTP-05

**Done when**:

- [x] `DHU_CONFIG=xav-ax8500 scripts/car-emulator.sh` opens the DHU at 1280x720 and the app shows its page there (walk)
- [x] Gate check passes: `./gradlew assembleDebug`

**Tests**: none
**Gate**: build

**Commit**: `chore(dhu): add the Sony XAV-AX8500 profile`

---

### T2: YouTube's bottom row (progress bar and time) with the car's strips ✅

**What**: In the page CSS, show YouTube's progress bar and time row on a fullscreen `/watch` exactly while `yta-strips` is on `<html>`, over YouTube's own hiding of its controls, and keep them hidden without it, even with YouTube's controls up.
**Where**: `app/src/main/java/dev/begati/youtubeauto/PageScripts.kt` (modify `PAGE_JS`), test `app/src/test/java/dev/begati/youtubeauto/ProgressWithStripsTest.kt`
**Depends on**: T1
**Reuses**: `yta-strips` (spec title-with-strips), the `.yta-title` rule's pattern; `JS_GEOMETRY` keeps reading the bar's visibility for tap-to-seek
**Requirement**: NTP-08, NTP-09, NTP-10, NTP-11, NTP-12

**Done when**:

- [ ] Unit tests assert the visible rule under `html.yta-watch.yta-strips` and the hidden rule under `html.yta-watch:not(.yta-strips)` for the bar and the time row
- [ ] Walk on the DHU: tap shows strips, title, bar and time together; they leave together; pause keeps them; a tap on the bar seeks
- [ ] Gate check passes: `./gradlew testDebugUnitTest --rerun`
- [ ] Test count: all existing tests plus 2 new pass (no silent deletions)

**Tests**: unit
**Gate**: quick

**Commit**: `feat: show youtube's progress bar and time with the car strips`

---

## Checks

**C1** - `DHU_CONFIG=xav-ax8500` opens the DHU at 1280x720, 145 dpi, and the app's page fills it (NTP-05, P2 AC 1)
Proof: walk - `DHU_CONFIG=xav-ax8500 scripts/car-emulator.sh`: DHU screenshot 1280x720 with the page; `dumpsys display` shows the car display at 145 dpi

**C2** - With the app process stopped, the car opens the start page with the phone's session (NTP-06, P3 AC 1)
Proof: walk - `am force-stop dev.begati.youtubeauto` with the DHU connected; the car brings the app back: screenshot of the start page; DevTools: `ytcfg.get('LOGGED_IN')` and the session cookies the same as before the stop

**C3** - After a cold start, a video plays at the saved quality and speed (NTP-07, P3 AC 2)
Proof: walk - saved speed set to 1.25 in the app's prefs, `am force-stop`, the car brings the app back, open a video: DevTools `getPlaybackQuality()` = saved quality and `getPlaybackRate()` = 1.25

**C4** - Under `yta-strips` the page shows YouTube's progress bar and time row on a fullscreen video (NTP-08, NTP-10; P4 AC 1, 3)
Proof: run unit | ProgressWithStripsTest > NTP-08 the bottom row shows with the car strips PASSED

**C5** - Without `yta-strips` the bar and time row stay hidden, also when YouTube's controls are up (NTP-09, NTP-11; P4 AC 2, 4)
Proof: run unit | ProgressWithStripsTest > NTP-09 without the car strips the bottom row stays hidden PASSED

**C6** - Bar and time appear and leave with the strips and the title, not with YouTube's controls (NTP-08, NTP-09, NTP-11; P4 AC 1, 2, 4)
Proof: walk - DHU 800x480: a tap on the video: screenshot with strips, title, bar and time; DevTools: bar `visibility` visible; ~12 s later: screenshot with none of them; YouTube's controls opened without the strips: bar `hidden`

**C7** - Paused with the strips pinned, bar and time stay (NTP-10, P4 AC 3)
Proof: walk - DHU 800x480: pause from the car's button; screenshot 15 s later with strips, title, bar and time

**C8** - A tap on the bar while it shows moves the video to that point (NTP-12, P4 AC 5)
Proof: walk - DHU 800x480: strips up, tap at ~75% of the bar: DevTools `currentTime` jumps to ~75% of the duration

---

## Handoff

**Settled mid-build:** user removed item 1 (quality cap): "Tirar o item 1 (Recomendado)" - recorded in spec Out of Scope
**Dispatched:** none
**Walked:** C1 (2026-12-06 17:05): `DHU_CONFIG=xav-ax8500 scripts/car-emulator.sh` opened the DHU window 1280x720; screenshot c1 shows the start page filling it; `dumpsys display`: the app's `youtube` virtual display 1186x698 at density 145 (145.0 x 145.0 dpi).
C6 (2026-12-06 17:08, DHU 800x480, build with T2, state read by DevTools every ~0.6 s: `yta-strips`, `visibility` of the bar's drag container, `player-time-display`, `.yta-title` and `.player-controls-content`): Sintel (eRsGyueVLvQ) playing; a tap on the video (`tap 500 240`) at 17:08:15: strips, bar, time and title all visible together (screenshot c6a: title, "Blender", "0:17 / 14:48 Introduction", red bar); YouTube's controls hide at 17:08:17 and bar, time and title stay with the strips until 17:08:24; at 17:08:25 all leave together (screenshot c6b: video only). YouTube's controls opened without the strips (click on `.player-controls-background`, 17:08:33): `ytctl` visible, bar, time and title hidden (screenshot c6c).
C7 (17:08:47): tap on the video, then the car's pause button (`tap 680 45`): state 2; at 17:09:02 strips, bar, time and title still visible (screenshot c7 with the play icon on the strip).
C8 (17:09:10): strips pinned, bar spans page x 30-770; `tap 560 378` (71.6% of the bar): `currentTime` 48 -> 636 of 888 s (71.6%).
C2/C3 (17:11): saved prefs set to speed 1.25 and quality `small` in `shared_prefs/settings.xml`, then `am force-stop dev.begati.youtubeauto` with the DHU connected; Android Auto brought the process back (new pid 31908) and the car showed the start page (screenshot c2). Session cookies (GPS, PREF, VISITOR_INFO1_LIVE, VISITOR_PRIVACY_METADATA, YSC, __Secure-ROLLOUT_TOKEN, __Secure-YNID) identical before and after; `LOGGED_IN` false before and after (the emulator has no account). A tap on a feed card opened xmHi0-SJ5cc: `getPlaybackQuality()` `small`, `getPlaybackRate()` 1.25. Prefs restored to speed 1 and `medium` afterwards.
Cold start probe before the tasks (2026-12-06 16:59, DHU m7-720p): after `am force-stop`, Android Auto restarted the process at once and the car showed the personalized start page (Sintel, watched just before, in the feed). The emulator is signed out (`LOGGED_IN` false), so C2 compares the session cookies.
