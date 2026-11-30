# File Split verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at 233dcac
**Verifier**: independent sub-agent (author != verifier)

The split itself is correct at HEAD: an order-aware diff (throwaway, below) shows every file is the old code moved
whole and in order. The FAIL is the proof: C2's test compares a multiset of lines, so it passes on code that
reorders statements or initializers, and C1's test does not check what each file holds.

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `scripts/split_check.py sizes` | partly - it asserts the 15 file names and the 1,250 cap, not the map's content. Moving `Gestures.kt`'s body into `Feed.kt` and leaving `Gestures.kt` with only `package` still prints `SIZES OK` and `SAME CODE` (in-memory mutation). Spot-check at HEAD: each file holds what the map says (old ranges below) |
| C2 | `scripts/split_check.py same` | no - `collections.Counter` of lines ignores order and drops every import line. In-memory mutations at HEAD that all still give `SAME CODE`: swapping the `ROUNDABOUT` and `U_TURN` entries of `NAV_WORDS` (NavInstruction.kt:92-93, `firstOrNull` picks the first match, so the icon changes and it compiles); moving `private val WORD_EDGE` (NavInstruction.kt:88) below `KEEP_WORDS` (compiles, `WORD_EDGE` is null during the facade's `<clinit>`, so the first `words()` call throws); `import android.os.SystemClock as Clock`. The code at HEAD passes an order-aware check, so no change slipped through |
| C3 | `./gradlew testDebugUnitTest --rerun` | yes - rerun at HEAD with `assembleDebug`: exit 0, 144 tests, 0 failures (test-results XML). C5 proves the tests are the base's |
| C4 | `node --test app/src/test/js/page_start.test.mjs` | yes - reads `assets/page_start.js`, not Kotlin, so it is a regression run only; 8 pass in proofs.md |
| C5 | `scripts/split_check.py untouched` | yes - `git diff --stat 9efa865 -- AndroidManifest.xml app/src/test` prints any edit, add or delete of a tracked file; the gate's clean tree covers untracked ones |
| C6 | walk - DHU 800x480: feed, video, tap (controls and title), car settings, Maps turn card (`**Walked:**` in tasks Handoff) | yes - each step fails on a broken screen. Not re-walked (emulator off limits for this run); with the code proven moved in order and imports resolving the same, the walk is a smoke test |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| C2's proof passes on reordered code: a statement swap inside a function, a line moved between declarations, or a top-level initializer moved below its users (runtime null) all keep the same multiset | scripts/split_check.py:21-24 (`Counter`, order-blind); mutations in the C2 row print `SAME CODE` | in `same`, run `difflib.SequenceMatcher(None, old, new, autojunk=False)` per file over the normalised code lines and assert every new line is matched, the blocks ascend in the old file, and each old line is used once || 6700ece - each file's declarations (top-level chunks with their comments) must equal the old file's, in the old order, each used once; the Verifier's ROUNDABOUT/U_TURN swap, the WORD_EDGE move and an edited line now fail |
| C1's proof does not check the map: a component in the wrong file passes `sizes` and `same` | scripts/split_check.py:30-34 checks names and line counts only | keep the old line ranges per file in the script (they fall out of the fix above) and assert them, or assert one anchor declaration per file (e.g. `class YoutubeScreen` in YoutubeScreen.kt) || 6700ece - one anchor declaration per file (`FILES` map); Gestures' body in Feed.kt now fails `sizes` |
| No check looks at imports: `same` drops them, so an alias or a different same-named import passes, although in a new file an unqualified name can resolve to a default import or a same-package class instead | scripts/split_check.py:23 (`startswith("import ")` skipped); the alias mutation in the C2 row | assert each file's imports are a subset of the base's, with no ` as ` || 6700ece - imports must be in the old file's set, no ` as `; the Context alias now fails |
| 6 files keep imports they do not use, against the spec's "Cada arquivo leva só os imports que usa" (warnings only, no runtime effect) | LoginActivity.kt:6 `Bitmap` (used qualified at :92), NavInstruction.kt:5 `thread`, Offline.kt:11 `URL` (qualified at :17), PageScripts.kt:3 `URL` (only in a JS string), RemoteBar.kt:7 `SystemClock` (qualified at :185), YoutubeScreen.kt:27 `Session` (only in a comment) | delete the 6 lines || 6700ece - the six imports deleted |

Probed without a finding:
- Order-aware diff (throwaway difflib script) of HEAD against `9efa865`: the 15 files are 26 contiguous runs of old lines 69-3210, each file's runs in old order, every old code line used once (the only ambiguity is identical `}` and `/**` lines at run edges). Map: PageScripts 69-292, Settings 294-416, Service 418-555, Feed 557-711 + 716-730, MediaService 713-714 + 784-867, Gestures 741-782, YoutubeScreen 869-1997 plus its pure rules (732-733, 2258-2260, 2480-2502, 2660-2675, 2704), Offline 1999-2080 + 2263-2307, RemoteBar 735-738 + 2078-2256, CarScreens 2309-2463, WheelKeys 2504-2590, InstallCheck 2592-2658, NavInstruction 2706-2821, LoginActivity 2477-2478 + 2677-2701 + 2821-3101, PhoneActivities 2465-2474 + 3101-3210. `VIDEO_ID` sits in MediaService.kt beside `ThumbProvider`, not in Feed.kt as the map's "ids de vídeo" suggests; `isVideoId` and the URL parsers are in Feed.kt. Fine either way.
- Imports: the union over the 15 files equals the base's set; no alias, no wildcard, no two imports with the same simple name; every imported simple name used in a file's code is imported in that file.
- Visibility: 46 top-level `private` became `internal`, each used in another file (`THUMBS_AUTHORITY` through the template at Feed.kt:114); 24 stayed `private` and compile file-local. The 5 process-state vars (`sharedSession`, `pageUrl`, `pendingUrl`, `resumeAt`, `carLink`) are now `internal` but still one declaration each in YoutubeCarAppService.kt; `appContext` stays `private lateinit`.
- Resolution: no top-level name is declared in two files. The overload pairs `choice`/`setChoice`/`flag`/`setFlag` are all in Settings.kt and were `internal` before. `private fun View.dp` (YoutubeScreen.kt:1185) stays private: RemoteBar has a member `dp` that wins before and after, LoginActivity and Offline use local `val dp`. The 8 `Context`/`Activity` extensions have no member or rival extension with the same name.
- Init order: every top-level initializer reads only literals, `R`, or declarations earlier in the same file (Settings.kt, NavInstruction.kt:88-97 in the old order). No initializer reads another file, so no cross-facade `<clinit>` cycle. `navFeed = NavFeed()` and `idleCallback` only construct.
- Facade names: no `@file:`, `JvmName` or `YoutubeCarAppServiceKt` anywhere; no minify or ProGuard rules; the manifest names classes, all still in `dev.begati.youtubeauto`. Tests read `res` and `assets`, not Kotlin source.
- Old file name: README, docs, CLAUDE.md and scripts have no reference (split_check.py aside). `.specs/*` and `.impeccable/*` line references are history of earlier features.
- Pre-existing, not this feature: an orphan KDoc ("Entre pelo celular") above `GESTURE_ROWS`'s KDoc at CarScreens.kt:107, since ed5cb0e.
