# quality-4k proofs

**HEAD**: cbbcbe7
**Tree**: clean
**Shell**: /bin/sh
**Result**: 7 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `run unit / Q4K-01 quality options are the eight keys and labels in order PASSED` | pass |
| C2 | `run unit / Q4K-02 the 1440p and 4K labels say not recommended in every language PASSED` | pass |
| C3 | `run unit / Q4K-03 a saved hd1440 or hd2160 reads back PASSED` | pass |
| C4 | `walk - car emulator: car settings > Qualidade do vídeo > "2160p 4K (não recomendado)"; open video LXb3EKWsInQ;` | pass (Walked) |
| C5 | `walk - car emulator: setting hd2160; open a video whose getAvailableQualityLevels() has no hd2160; DevTools: g` | pass (Walked) |
| C6 | `walk - car emulator: setting hd2160; play dQw4w9WgXcQ and LXb3EKWsInQ 60 s each; every 10 s read getPlaybackQu` | pass (Walked) |
| Build | `./gradlew assembleDebug` | pass |

## Output

`Run unit` - exit 0

```

SettingsTest > SET-05 a saved valid choice is read back PASSED

SettingsTest > SET-03 invalid stored choice reads as default PASSED

SettingsTest > SET-08 home page and text size options in order PASSED

SettingsTest > SET-07 quality options are exactly the eight labels in order PASSED

SettingsTest > SET-10 captions default off and can be turned on PASSED

SettingsTest > SET-02 flags default to on PASSED

BUILD SUCCESSFUL in 2s
24 actionable tasks: 2 executed, 22 up-to-date
```
