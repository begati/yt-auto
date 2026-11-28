# app-bar-icon proofs

**HEAD**: 63cf3e5
**Tree**: clean
**Shell**: /bin/sh
**Result**: 4 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `walk - emulador youtube_auto_test: abrir o app pelo launcher, screenshot da barra com o volante vermelho à esq` | pass (Walked) |
| C2 | `walk - emulador: tocar na engrenagem, screenshot da barra só com a seta de voltar e "Configurações" (walk/c2-s` | pass (Walked) |
| C3 | `walk - emulador com o debug instalado por adb install (o banner aparece): screenshot da barra com o ícone acim` | pass (Walked) |
| Build | `./gradlew assembleDebug` | pass |
