#!/usr/bin/env bash
# Packs the repository with Repomix into <repo>/repomix-output.xml (git-ignored).
# Always works on the repo, no matter where you call it from.
#   bash tools/pack.sh        # the Android app, docs and CI (default)
#   bash tools/pack.sh web    # also the web-preview/ prototype
set -euo pipefail
cd "$(dirname "$0")/.."
ROOT="$(pwd)"

if [ ! -d .git ] || [ ! -f android/settings.gradle.kts ]; then
  echo "FAIL: $ROOT does not look like the Porto repository" >&2
  exit 1
fi
command -v npx >/dev/null || { echo "FAIL: npx (Node.js) not found" >&2; exit 1; }

CONFIG="repomix.config.json"
[ "${1:-}" = "web" ] && CONFIG="repomix.web.json"

rm -f repomix-output.xml
npx --yes repomix --config "$CONFIG"

SIZE="$(du -h repomix-output.xml | cut -f1)"
echo
echo "Packed: $ROOT/repomix-output.xml ($SIZE), config: $CONFIG"
if [ "$(stat -c %s repomix-output.xml)" -gt 5000000 ]; then
  echo "WARNING: larger than 5 MB. Check the 'Top 5 Files' above and add patterns to $CONFIG." >&2
fi
echo "Download it from the Explorer (repo root) and attach it to the chat. It is not committed."
