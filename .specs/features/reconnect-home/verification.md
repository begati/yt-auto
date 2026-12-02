# Reconnect Home verification

**Verdict**: PASS
**Proofs**: `proofs.md` at e52d98e
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `ReconnectHomeTest.kt` `RCON-01 a disconnect forgets the car page and the saved position` | yes - asserts `pageUrl` is `""` and `resumeAt` is null after `NOT_CONNECTED` |
| C2 | `ReconnectHomeTest.kt` `RCON-02 after a disconnect the car opens the chosen home page` | yes - non-default home (Inscrições) through `startUrl` + `withResume`, the same path as `YoutubeScreen` init and `loadUrl(withResume(pageUrl, resumeAt))` |
| C3 | `ReconnectHomeTest.kt` `RCON-04 a connected type keeps the car page and the saved position` | yes - PROJECTION and NATIVE both keep page, position and the `&t=95s` resume URL |
| C4 | walk - DHU 800x480: recreate the screen without disconnecting keeps the video; close/reopen the DHU opens the home page | yes - walked per proofs.md; the unit layer of AC 3 is C3 |
| C6 | `ReconnectHomeTest.kt` `RCON-06 a video asked for with no car screen survives a disconnect` | yes - added for finding 1 at 64ba79f; asserts `pendingUrl` kept and the init path opens it |
| C5 | walk - DHU 800x480: after reconnect the media card and `dumpsys media_session` lack the previous video | yes - walked per proofs.md; `sharedSession` is null in unit tests, so the walk is the only layer that can see it |

Own examples run at e52d98e as throwaway tests (deleted): a `pendingUrl` set before a disconnect still opens after it
through the `YoutubeScreen` init order (pass); default home choice with two `NOT_CONNECTED` in a row opens the default
home with no `watch` URL (pass).

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| The spec's Edge Case (a video asked from the phone with no car screen still opens after a disconnect) has no check; `onCarConnection` clearing `pendingUrl` would pass C1-C5 | `## Checks` names no test for it; it holds today only because `onCarConnection` does not touch `pendingUrl` (verifier's throwaway test passed) | add a criterion + check: set `pendingUrl`, call `onCarConnection(NOT_CONNECTED)`, assert `pendingUrl` is kept and the init path opens it | 64ba79f |
| A disconnect while a video waits for the car screen replaces the `waitingForCar()` state (phone bar "open the car to play") with a plain paused state, while `pendingUrl` still opens it later | `YoutubeCarAppService.kt` `onCarConnection`: `sharedSession?.setPlaybackState(playbackState(false))` runs regardless of `pendingUrl`; no check covers it | keep `waitingForCar()` when `pendingUrl != null` (or confirm the plain state is intended and record it in the spec) | 64ba79f |
