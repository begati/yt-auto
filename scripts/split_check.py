"""Proofs of spec file-split: the one-file app split into one file per component without changing code.

    python3 scripts/split_check.py sizes      # the mapped files exist, each holds its component, none over 1,250 lines
    python3 scripts/split_check.py same       # each file is whole declarations of the old file in the old order,
                                              # each used once (private -> internal allowed); imports from the old set
    python3 scripts/split_check.py untouched  # manifest and tests unchanged since before the split
"""
import os, re, subprocess, sys

BASE = "9efa865"  # last commit with everything in YoutubeCarAppService.kt
SPLIT = "6700ece"  # the split, as proven; later commits change these files on purpose (spec screen-split)
DIR = "app/src/main/java/dev/begati/youtubeauto/"
# File -> a declaration it must hold (the component the spec's map puts there).
FILES = {
    "PageScripts": "PAGE_JS =", "Settings": "class Choice(", "YoutubeCarAppService": "class YoutubeCarAppService :",
    "Feed": "fun parseFeed(", "MediaService": "class MediaService :", "Gestures": "fun doubleTapSkip(",
    "YoutubeScreen": "class YoutubeScreen(", "Offline": "class OfflineRetry(", "RemoteBar": "class RemoteBar(",
    "CarScreens": "class SearchScreen(", "WheelKeys": "class WheelKeys(", "InstallCheck": "fun installWarning(",
    "NavInstruction": "class NavListener :", "LoginActivity": "class LoginActivity :",
    "PhoneActivities": "class SettingsActivity :",
}


def split(text):
    """(imports, chunks): a chunk is a top-level declaration with its leading comments (a column-0 line after a blank
    line starts one), as a tuple of lines with a top-level private read as internal."""
    lines = text.split("\n")
    imports = [l for l in lines if l.startswith("import ")]
    body = [re.sub(r"^private ", "internal ", l) for l in lines if not l.startswith(("package ", "import "))]
    chunks, cur = [], []
    for k, l in enumerate(body):
        if l and not l[0].isspace() and l[0] not in "})" and (k == 0 or body[k - 1] == "") and cur:
            chunks.append(cur); cur = []
        cur.append(l)
    chunks.append(cur)
    return imports, [tuple(c[:max(i for i, l in enumerate(c) if l) + 1]) for c in chunks if any(c)]


mode = sys.argv[1] if len(sys.argv) > 1 else ""
read = {f: subprocess.check_output(["git", "show", f"{SPLIT}:{DIR}{f}.kt"], text=True) for f in FILES}
if mode == "sizes":
    found = sorted(os.path.basename(p)[:-3] for p in
                   subprocess.check_output(["git", "ls-tree", "--name-only", SPLIT, DIR], text=True).split())
    assert found == sorted(FILES), f"files differ from the map: {found}"
    missing = [f for f, anchor in FILES.items() if anchor not in read[f]]
    assert not missing, f"component not in its file: {missing}"
    big = {f: n for f, t in read.items() if (n := t.count("\n")) > 1250}
    assert not big, f"over 1,250 lines: {big}"
    print("SIZES OK")
elif mode == "same":
    old_imports, old = split(subprocess.check_output(["git", "show", f"{BASE}:{DIR}YoutubeCarAppService.kt"], text=True))
    where = {c: k for k, c in enumerate(old)}
    assert len(where) == len(old), "the old file has two identical declarations"
    used = [0] * len(old)
    for f, text in read.items():
        imports, new = split(text)
        bad = [i for i in imports if i not in old_imports or " as " in i]
        assert not bad, f"{f}: imports not in the old file: {bad}"
        # Every declaration byte-for-byte one of the old file's (private -> internal), in the old order.
        changed = [c[0] for c in new if c not in where]
        assert not changed, f"{f}: declarations changed: {changed[:3]}"
        idx = [where[c] for c in new]
        assert idx == sorted(idx), f"{f}: declarations out of the old order"
        for k in idx: used[k] += 1
    off = [k for k, u in enumerate(used) if u != 1]
    assert not off, f"old declarations not used exactly once, first: {old[off[0]][0]!r} ({used[off[0]]} times)"
    print("SAME CODE")
elif mode == "untouched":
    out = subprocess.run(["git", "diff", "--stat", BASE, SPLIT, "--", "app/src/main/AndroidManifest.xml", "app/src/test"],
                         capture_output=True, text=True).stdout
    assert not out.strip(), out
    print("UNTOUCHED")
else:
    sys.exit(__doc__)
