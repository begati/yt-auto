"""Proofs of spec file-split: the one-file app split into one file per component without changing code.

    python3 scripts/split_check.py sizes      # the mapped files exist, none over 1,250 lines
    python3 scripts/split_check.py same       # same code lines as before the split (private -> internal allowed)
    python3 scripts/split_check.py untouched  # manifest and tests unchanged since before the split
"""
import collections, glob, os, re, subprocess, sys

BASE = "9efa865"  # last commit with everything in YoutubeCarAppService.kt
DIR = "app/src/main/java/dev/begati/youtubeauto/"
FILES = ["PageScripts", "Settings", "YoutubeCarAppService", "Feed", "MediaService", "Gestures", "YoutubeScreen",
         "Offline", "RemoteBar", "CarScreens", "WheelKeys", "InstallCheck", "NavInstruction", "LoginActivity",
         "PhoneActivities"]


def code(text):
    """Non-blank lines that are not package/import, with a top-level private read as internal."""
    return collections.Counter(re.sub(r"^private ", "internal ", l) for l in text.split("\n")
                               if l.strip() and not l.startswith(("package ", "import ")))


mode = sys.argv[1] if len(sys.argv) > 1 else ""
if mode == "sizes":
    found = sorted(os.path.basename(p)[:-3] for p in glob.glob(DIR + "*.kt"))
    assert found == sorted(FILES), f"files differ from the map: {found}"
    big = {f: n for f in FILES if (n := sum(1 for _ in open(DIR + f + ".kt"))) > 1250}
    assert not big, f"over 1,250 lines: {big}"
    print("SIZES OK")
elif mode == "same":
    before = code(subprocess.check_output(["git", "show", f"{BASE}:{DIR}YoutubeCarAppService.kt"], text=True))
    after = code("\n".join(open(DIR + f + ".kt").read() for f in FILES))
    assert before == after, f"only before: {list((before - after).items())[:5]} only after: {list((after - before).items())[:5]}"
    print("SAME CODE")
elif mode == "untouched":
    out = subprocess.run(["git", "diff", "--stat", BASE, "--", "app/src/main/AndroidManifest.xml", "app/src/test"],
                         capture_output=True, text=True).stdout
    assert not out.strip(), out
    print("UNTOUCHED")
else:
    sys.exit(__doc__)
