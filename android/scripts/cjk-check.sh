#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
python3 - << 'PY'
import os, sys
hits = []
for root, dirs, files in os.walk("."):
    dirs[:] = [d for d in dirs if d not in {"build", ".gradle"}]
    for name in files:
        if not name.endswith((".kt", ".xml", ".md", ".json")):
            continue
        path = os.path.join(root, name)
        try:
            text = open(path, encoding="utf-8").read()
        except UnicodeDecodeError:
            continue
        for index, ch in enumerate(text):
            if "\u3400" <= ch <= "\u9fff":
                hits.append(f"{path}: CJK {ch}")
                break
if hits:
    print("FAIL: CJK characters found", file=sys.stderr)
    print("\n".join(hits), file=sys.stderr)
    sys.exit(1)
print("OK: no CJK")
PY
