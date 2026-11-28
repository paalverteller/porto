#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
fail=0
while IFS= read -r file; do
  case "$file" in
    *core/designsystem/*) continue ;;
  esac
  if grep -nE 'Color\(0x|\.sp\b' "$file"; then
    echo "FAIL: literal in $file" >&2
    fail=1
  fi
done < <(find . -path './build' -prune -o -name '*.kt' -print)
if [ "$fail" -ne 0 ]; then
  exit 1
fi
echo "OK: no UI literals outside designsystem"
