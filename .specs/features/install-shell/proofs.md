# install-shell proofs

**HEAD**: eb7f32e
**Tree**: clean
**Shell**: /bin/sh
**Result**: 8 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `run unit / SHELL-01 an install requested by the shell warns even with the Play Store as installer PASSED` | pass |
| C2 | `run unit / SHELL-02 the shell warning has its own title and text over the KingInstaller and Xiaomi ones PASSED` | pass |
| C3 | `run unit / SHELL-03 the Play Store as installer requested by another app does not warn PASSED` | pass |
| C4 | `run unit / SHELL-04 ignoring this install hides the shell warning too PASSED` | pass |
| C5 | `run unit / SHELL-05 with no requester known only the installer counts PASSED` | pass |
| C6 | `run unit / all languages have the same strings as English PASSED` | pass |
| C7 | `walk - instalar pelo adb com -i com.android.vending, abrir o app no celular e capturar a faixa` | pass (Walked) |
| Build | `./gradlew assembleDebug` | pass |

## Output

`Run unit` - exit 0

```

InstallCheckTest > INST-06 ignoring hides the warning until the app is installed again PASSED

InstallCheckTest > INST-02 the button opens KingInstaller or its download page PASSED

InstallCheckTest > SHELL-05 with no requester known only the installer counts PASSED

InstallCheckTest > INST-07 a car session notifies on a wrong install, at most once per 10 minutes PASSED

InstallCheckTest > INST-09 on a Xiaomi with KingInstaller the warning names the Shizuku method and the Xiaomi options PASSED

InstallCheckTest > SHELL-04 ignoring this install hides the shell warning too PASSED

BUILD SUCCESSFUL in 1s
24 actionable tasks: 1 executed, 23 up-to-date
```
