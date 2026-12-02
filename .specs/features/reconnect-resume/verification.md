# Reconnect Resume verification

**Verdict**: PASS
**Proofs**: `proofs.md` at 83deb7e
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `ReconnectResumeTest.kt` `RRES-01 the option exists and is off by default` | yes - asserts the key, the title resource, `default` false and `flag(MemoryPrefs())` false |
| C2 | `ReconnectResumeTest.kt` `RRES-02 off, a disconnect forgets the page and the position` | yes - `pageUrl` `""`, `resumeAt` null and the start URL is the home page |
| C3 | `ReconnectResumeTest.kt` `RRES-03 on, a disconnect keeps the page and the position` | yes - fails if `resume` is ignored; asserts the exact page and `abcdefghijk` to 95 |
| C4 | `ReconnectResumeTest.kt` `RRES-04 on, the car opens the previous video at its position` | yes - non-default home (Inscrições) still yields `watch&t=95s` through `startUrl` + `withResume`, the `YoutubeScreen` init path |
| C5 | `UiPolishTest.kt` `PSET-01 phone groups and order` | no - asserts the group and the position only; icon and summary are held by PSET-02/PSET-03 (run, but no check's proof) and no test holds the Portuguese title/summary text  (finding 1; at e88d634 C5 claims only group and position, which PSET-01 holds; icon, summary and pt text moved to C10-C12) |
| C6 | `UiPolishTest.kt` `CSET-01 car settings are quality speed captions navigation` | yes - exact list: after `navOverlay`, `ic_history`; the switch comes from `SettingsScreen` rendering every FLAG key as a Toggle (and walk C8) |
| C7 | `I18nTest.kt` `all languages have the same strings as English` | yes - both keys present in all 11 `values*` files (key names only, by design) |
| C9 | `ReconnectResumeTest.kt` `RRES-07 the value at the disconnect decides` | yes at the unit layer - on then off on the same prefs flips the outcome; the read in the service observer lambda (`flag(applicationContext, ...)` per event) is only proved by walk C8 |
| C10 | `UiPolishTest.kt` `PSET-02 every phone setting has its icon` | yes - added for finding 1 at e88d634; asserts `resumeOnReconnect` maps to `ic_history` |
| C11 | `UiPolishTest.kt` `PSET-03 every switch has its summary` | yes - added for finding 1 at e88d634; asserts `resumeOnReconnect` maps to `summary_resume_on_reconnect` |
| C12 | `ReconnectResumeTest.kt` `RRES-05 the phone row reads the spec's words in Portuguese` | yes - added for finding 1 at e88d634; asserts the pt title and summary character for character |
| C13 | walk - option on, DHU closed, `dumpsys media_session` still shows the video | yes - added for finding 2 at e88d634; walked per the spec's walk line |
| C8 | walk - DHU 800x480: toggle in car settings, close/reopen DHU: same video at position; off: home page; row with switch | yes - walked per proofs.md; the only layer that sees the observer wiring and the toggle |

Own examples run at 83deb7e as a throwaway test (deleted): option on, two `NOT_CONNECTED` in a row on a feed page
with no saved position open the same feed page (pass); option off with a `pendingUrl` set clears `pageUrl` and keeps
`pendingUrl`, and `PROJECTION` with a 3 s position keeps the plain watch URL (pass).

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| C5 claims group, position, title, summary and icon, but its proof PSET-01 passes with a wrong icon, summary or text | `UiPolishTest.kt` PSET-01 asserts `PHONE_GROUPS` only; `ic_history` and `summary_resume_on_reconnect` are asserted in PSET-02/PSET-03, which no check names; no test reads the pt `flag_resume_on_reconnect` / `summary_resume_on_reconnect` values | name PSET-02 and PSET-03 as C5 proofs (or add a check for them), and assert the pt strings' text against the spec wording | e88d634 |
| The Edge Case (option on: the media card keeps the previous video) has no check; moving `sharedSession?.setMetadata(null)` above the `resume` return passes every proof | `YoutubeCarAppService.kt` `onCarConnection`: holds today only by the early `return`; `## Checks` names nothing for it; `sharedSession` is null in unit tests | add a criterion + check (walk: option on, reconnect, media card / `dumpsys media_session` still shows the previous video) | e88d634 |
