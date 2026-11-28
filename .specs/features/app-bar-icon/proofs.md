# app-bar-icon proofs

**HEAD**: 215beec
**Tree**: clean
**Shell**: /bin/sh
**Result**: 5 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `walk - emulador youtube_auto_test: abrir o app pelo launcher, screenshot da barra com o volante vermelho à esq` | pass (Walked) |
| C2 | `walk - emulador: tocar na engrenagem, screenshot da barra só com a seta de voltar e "Configurações" (walk/c2-s` | pass (Walked) |
| C3 | `walk - emulador com o debug instalado por adb install (o banner do KingInstaller aparece): screenshot da barra` | pass (Walked) |
| C4 | `walk - emulador com cmd locale set-app-locales dev.begati.youtubeauto --locales ar: screenshot da barra (walk/` | pass (Walked) |
| Build | `./gradlew assembleDebug` | pass |
