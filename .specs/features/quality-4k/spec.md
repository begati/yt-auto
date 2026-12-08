# Quality 4K Specification

**Approved**: 2026-12-07 - user: "aprovo"

## Problem Statement

The video quality setting stops at 1080p. A user asked for higher qualities, up to 4K. YouTube's mobile page in the
WebView offers `hd1440` and `hd2160` on videos that have them. On the emulator (800x400 car screen, 2026-12-07),
`setPlaybackQualityRange('hd2160','hd2160')` played 3840x2160 but dropped 333 of 556 frames. A car screen shows no
difference above 1080p, and these qualities cost data and decoding power. So they are offered, and labelled as not
recommended.

## Goals

- [ ] A user can pick 1440p or 4K in the quality setting, on the phone and in the car.
- [ ] The labels warn that these two qualities are not recommended.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| 8K (`highres`) | Not asked for |
| Changing the default quality (360p) | Not asked for |
| Hiding the options on phones that cannot decode 4K | YouTube already falls back to a quality the video and device have |
| Keeping the car list at six options | User chose the same list in the car and on the phone; the host may cut the last two while driving |

---

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Which qualities | 1440p and 4K, after 1080p | User's request ("até 4k") | y - user: "1440p e 4K (Recomendado)" |
| Where they show | Car and phone settings, the same list | One list for both | y - user: "Carro e celular (Recomendado)" |
| Labels | pt "1440p (não recomendado)" and "2160p 4K (não recomendado)"; en "1440p (not recommended)" and "2160p 4K (not recommended)"; translated in every app language | User asked for "(não recomendado)" in parentheses; `I18nTest` holds every language | n |
| Video without 1440p or 2160p | The app keeps asking for the saved quality; YouTube plays the closest quality the video has | The same thing happens today with 1080p on a 720p video | n |
| 4K reaches the screen a few seconds late | YouTube starts a 4K video at hd1440 and steps up to hd2160 (seen at 11-32 s on the emulator, 2026-12-07) | YouTube's own ramp; the setting stays hd2160 | n |
| A user picking 1440p or 4K in YouTube's own quality menu | Saved as the setting, like the other qualities | `saveQuality` already keeps any option the setting lists | n |

**Open questions:** none - the rows marked `n` are defaults for the user to correct at approval.

---

## User Stories

### P1: Pick 1440p or 4K ⭐ MVP

**User Story**: As a user, I want to pick 1440p or 4K so that videos play at the highest quality YouTube has.

**Why P1**: It is the whole request.

**Acceptance Criteria**:

1. The quality setting SHALL list, in order: Auto, 240p, 360p, 480p, 720p, 1080p, 1440p (not recommended), 2160p 4K (not recommended), with the keys `auto`, `small`, `medium`, `large`, `hd720`, `hd1080`, `hd1440`, `hd2160`
2. The 1440p and 4K labels SHALL read "1440p (não recomendado)" and "2160p 4K (não recomendado)" in Portuguese and "1440p (not recommended)" and "2160p 4K (not recommended)" in English
3. WHEN the user saves `hd1440` or `hd2160` THEN the app SHALL read that value back as the quality setting
4. WHERE the quality setting is `hd2160`, WHEN a video with a 2160p stream opens in the car THEN the player SHALL play it at 3840x2160

**Independent Test**: Pick "2160p 4K (não recomendado)" in the car settings, open a 4K video and read the video's size.

---

## Edge Cases

- IF a video has no stream at the saved quality THEN the player SHALL play the video at a lower quality the video has
- WHILE the quality setting is `hd2160`, WHEN YouTube changes the playing quality on its own THEN the app SHALL keep the setting at `hd2160` (Verifier finding)

---

## Requirement Traceability

| Requirement ID | Story | Phase | Status |
| -------------- | ----- | ----- | ------ |
| Q4K-01 | P1: Pick 1440p or 4K (AC 1) | Execute | Verified |
| Q4K-02 | P1: Pick 1440p or 4K (AC 2) | Execute | Verified |
| Q4K-03 | P1: Pick 1440p or 4K (AC 3) | Execute | Verified |
| Q4K-04 | P1: Pick 1440p or 4K (AC 4) | Execute | Verified |
| Q4K-05 | Edge case (lower quality) | Execute | Verified |
| Q4K-06 | Edge case (YouTube's own switch keeps the setting) | Execute | Verified |

**Coverage:** 6 total, 6 mapped to checks, 0 unmapped

---

## Sources

- User request (2026-12-07): "elevar a qualidade até 4k, usuário pediu (botar entre parenteses, nao recomendado)"
- Emulator probe (2026-12-07): `getAvailableQualityLevels()` on video LXb3EKWsInQ returned hd2160, hd1440, hd1080, ...; forced hd2160 played 3840x2160

---

## Success Criteria

- [ ] On the car emulator, "2160p 4K (não recomendado)" picked in the car settings plays a 4K video at 3840x2160

---

## Checks

**Build**: `./gradlew assembleDebug`
**Run unit**: `./gradlew testDebugUnitTest --rerun --tests dev.begati.youtubeauto.Quality4kTest --tests dev.begati.youtubeauto.SettingsTest`

**C1** - The quality list holds the eight options and keys in order (Q4K-01, AC 1)
Proof: run unit | Q4K-01 quality options are the eight keys and labels in order PASSED

**C2** - The 1440p and 4K labels read as the spec says in Portuguese and English, and exist in every app language (Q4K-02, AC 2)
Proof: run unit | Q4K-02 the 1440p and 4K labels say not recommended in every language PASSED

**C3** - A saved hd1440 or hd2160 reads back as the setting (Q4K-03, AC 3)
Proof: run unit | Q4K-03 a saved hd1440 or hd2160 reads back PASSED

**C4** - With 2160p 4K picked in the car settings, a 4K video plays at 3840x2160 (Q4K-04, AC 4)
Proof: walk - car emulator: car settings > Qualidade do vídeo > "2160p 4K (não recomendado)"; open video LXb3EKWsInQ; DevTools, within 35 s of the page load (YouTube starts at hd1440 and steps up): `video.videoWidth`x`videoHeight` = 3840x2160 and `getPlaybackQuality()` = hd2160

**C5** - With 2160p 4K saved, a video without 2160p plays at a lower quality it has (Q4K-05, edge case)
Proof: walk - car emulator: setting hd2160; open a video whose `getAvailableQualityLevels()` has no hd2160; DevTools: `getPlayerState()` = 1 and `videoHeight` > 0, at a level that video lists

**C6** - YouTube switching quality on its own leaves the setting at hd2160 (Q4K-06, edge case, Verifier finding)
Proof: walk - car emulator: setting hd2160; play `dQw4w9WgXcQ` and `LXb3EKWsInQ` 60 s each; every 10 s read `getPlaybackQuality()` and `quality` in `shared_prefs/settings.xml`: the file reads hd2160 at every sample, including samples where the player is below hd2160

---

## Handoff

**Dispatched:** Verifier at HEAD 536e015 (diff c6d698d..536e015), returned FAIL with 1 finding, closed by the C6 walk; no screens sub-agent (no capture)
**Walked:** 2026-12-07, orchestrator, AVD `youtube_auto_test` + DHU 800x480 (touch), debug build at the feature commit (`scripts/car-emulator.sh --install`), signed in. Car settings > Qualidade do vídeo lists Automática, 240p, 360p, 480p, 720p, 1080p, "1440p (não recomendado)", "2160p 4K (não recomendado)" (`walk/car-quality-list.png`). Tapped "2160p 4K (não recomendado)": the settings row reads it (`walk/car-quality-4k-picked.png`) and `shared_prefs/settings.xml` holds `quality=hd2160`. C4: `_ViYFwnX2vM` (4K) went on at hd2160, 3840x2160, state 1. On `LXb3EKWsInQ` the player started at hd1440 (1440 px at 3 s and 7 s), switched to hd2160 at 11 s, and decoded 2160 px from 32 s; the setting stayed hd2160. C5: `jNQXAC9IVRw` lists only small and tiny; it played at small, 320x240. C6: setting hd2160, sampled every 10 s for 60 s per video: `dQw4w9WgXcQ` hd2160 at 2160 px throughout; `LXb3EKWsInQ` played at hd1440 at 15 s (YouTube's own drop after the 5 s window) and was back at hd2160 by 24 s; `settings.xml` read `quality=hd2160` at all 12 samples.
