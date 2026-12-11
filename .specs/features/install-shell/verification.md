# Install Shell verification

**Verdict**: PASS
**Proofs**: `proofs.md` at 47e1498
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `InstallCheckTest` `SHELL-01 an install requested by the shell warns even with the Play Store as installer` | yes - Play Store installer plus shell requester warns, and installer null too; ignoring the requester fails both |
| C2 | `InstallCheckTest` `SHELL-02 the shell warning has its own title and text over the KingInstaller and Xiaomi ones` | partly - all four king/xiaomi combinations give the shell texts in the pure function; the wiring in `installTextsNow()` is covered by the C7 walk (strip). Every caller (strip, notification, `MediaService.onGetRoot`, the car session) goes through `installWarningNow()`/`installTextsNow()` |
| C3 | `InstallCheckTest` `SHELL-03 the Play Store as installer requested by another app does not warn` | yes - KingInstaller and Play Store as requester give no warning; the rule is a plain `== com.android.shell` |
| C4 | `InstallCheckTest` `SHELL-04 ignoring this install hides the shell warning too` | yes |
| C5 | `InstallCheckTest` `SHELL-05 with no requester known only the installer counts` | partly - the pure function with a null requester; the two real sources of null (`SDK_INT < 30`, `runCatching` around `getInstallSourceInfo`) are read, not tested, and both return null |
| C6 | `I18nTest` `all languages have the same strings as English` | yes - a missing `install_*_shell` key fails it; aapt rejects bad escaping at build, the only apostrophe (tr) is escaped |
| C7 | walk - `adb install -r -i com.android.vending`, `dumpsys` shows `initiatingPackageName=com.android.shell`, the strip shows the shell title and text | yes for the strip; the notification calls the same function |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| Possible false warning after a correct KingInstaller Shizuku install, if Shizuku (uid 2000) left `com.android.shell` as requester; it would also hide the Xiaomi Shizuku text | `InstallCheck.kt` `installWarning`: any `com.android.shell` requester warns and its text wins | No code change; SHELL-03 now pins the package installer as a good requester. KingInstaller's Shizuku method (`ShizukuUtils.kt` `startInstallActivityAsShell`, fetched from github.com/fcaronte/KingInstaller master on 2026-12-11) only starts the system package installer's activity as the shell, with `EXTRA_INSTALLER_PACKAGE_NAME = com.android.vending`; the install session is the package installer's, so it is the requester. KingInstaller's own check (`InstallationUtils.kt:128`) rejects `initiating == "com.android.shell"`, the same rule, and the Xiaomi user in #15 got a working car with it | 19eeadc |

Probed and fine: the API 29 path, exceptions from `getInstallSourceInfo`, every caller of the warning and texts, translations and escaping, Ignore.
