# App Bar Icon verification

**Verdict**: FAIL
**Proofs**: `proofs.md` at 63cf3e5
**Verifier**: independent sub-agent (author != verifier)

The icon is right in the walked locale (pt-BR, LTR). Two gaps: the 12dp space is baked into the bitmap's right side, so in RTL (the app ships `values-ar` with `supportsRtl="true"`) the icon touches the title. C3 also walks only one of the two banners its edge case names.

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | walk `walk/c1-c3-main.png` (launcher open, main bar) | yes - the capture shows the colored adaptive icon at 84px (32dp at 420dpi), about 31px (12dp) of space, then "YT Auto". Without the change the bar shows only the title, so the capture would differ. The code is unconditional in `LoginActivity.onCreate`, so the notification entry (`PendingIntent` to `LoginActivity`) and a recreate on rotation run the same path. Only LTR was walked (see finding 1) |
| C2 | walk `walk/c2-settings.png` (gear, Configurações bar) | yes - the bar shows only the back arrow and "Configurações". `SettingsActivity` sets only `setDisplayHomeAsUpEnabled(true)`, and `DeviceDefault` leaves `showHome` off, so an icon appearing there would show in the capture |
| C3 | walk `walk/c1-c3-main.png` (KingInstaller banner visible) | partly - it holds for the install banner, which shows under the bar with the icon still present. The edge case also names the sign-in banner, and that one is not walked (see finding 2). Both banners are content views under the action bar, and the icon code does not depend on them, so the risk is low |
| C4 | walk `walk/c4-rtl-ar.png` (app locale `ar`) | yes (round 2, judged by the orchestrator, not the Verifier) - added for finding 1. The bar reads gear, "YT Auto", a gap, then the icon at the right edge. Before the fix the gap sat on the icon's outer side and the icon touched the title, so the capture would differ |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| In RTL (Arabic) the icon touches the title, and the 12dp gap lands between the icon and the screen edge | `YoutubeCarAppService.kt:2688` creates the bitmap `px + 12dp` wide and draws the icon at its left. `BitmapDrawable` is not auto-mirrored. The manifest has `android:supportsRtl="true"` and the app ships `res/values-ar`. In RTL the bar puts the home icon at the right with the title to its left, so the transparent strip sits on the outer side. This comes from reading the code: the emulator was not switched to RTL because the brief does not allow changing device or app state. No check covers RTL | Put the gap on the layout-direction "end": for example a `LayerDrawable` around the 32dp icon with `setLayerInsetEnd(0, 12dp)` and the drawable's layout direction set, then walk once in `ar` | 31efbcb - `LayerDrawable` with `setLayerInsetEnd(0, 12dp)`; walked in `ar` (`walk/c4-rtl-ar.png`), new criterion ICON-04 / C4 |
| C3 proves the edge case for the install banner only, and the edge case also names the sign-in banner | spec Edge Cases: "o banner de instalação (KingInstaller) ou o de login". `c1-c3-main.png` shows only the KingInstaller banner. `LoginActivity` lines 2864-2866 show one banner at a time, so the sign-in banner cannot appear while the debug build is installed with `adb install` | Walk the sign-in banner (signed out, app installed so the install banner is hidden) and add the screenshot to C3, or narrow C3's text to the install banner and say the sign-in banner was not walked | 31efbcb - walked: X on the install banner, signed out, sign-in banner under the bar with the icon (`walk/c3-signin.png`); C3 proof updated |

Probed without a finding: dark/light theme (`AppTheme` is always dark, and the icon is colored), density (`(32 * density).toInt()` matches 84px at 420dpi in the capture), recreate on rotation and the notification entry (both run `onCreate`), and no other `actionBar` call in `LoginActivity` that could hide the icon.
