# quality-pick proofs

**HEAD**: 1031434
**Tree**: clean
**Shell**: /bin/sh
**Result**: 3 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `walk - car emulator: quality=hd2160 saved, a video playing; DevTools setPlaybackQualityRange('hd720','hd720');` | pass (Walked) |
| C2 | `walk - car emulator: same video; DevTools clicks the player settings button, "Qualidade", then the 1440p menu ` | pass (Walked) |
| Build | `./gradlew assembleDebug` | pass |
