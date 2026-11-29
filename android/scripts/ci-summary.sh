#!/usr/bin/env bash
# Usage: ci-summary.sh <gradle log> <title>
# Copies the useful lines of a failed Gradle run into the GitHub Actions run summary.
# Never fails: it only reads the log.
set -uo pipefail
LOG="${1:-}"
TITLE="${2:-Build failure}"
OUT="${GITHUB_STEP_SUMMARY:-/dev/stdout}"
if [ ! -f "$LOG" ]; then
  echo "ci-summary: no log at $LOG"
  exit 0
fi

section() {
  local body
  body="$(cat)"
  [ -n "$body" ] || return 0
  { echo "#### $1"; echo '```'; printf '%s\n' "$body"; echo '```'; } >> "$OUT"
}
strip() { sed -e 's#file:///[^ ]*/android/##g' -e 's#/home/runner/work/porto/porto/android/##g' -e 's#/workspaces/porto/android/##g'; }

echo "### $TITLE" >> "$OUT"
grep -E 'Execution failed for task|^> Task .* FAILED|FAILURE: Build' "$LOG" | sort -u | head -20 | section "Failed tasks"
grep -E '^e: |\[ksp\]|^error: ' "$LOG" | strip | sort -u | head -80 | section "Kotlin / KSP errors"
grep -E '^Caused by: |Internal compiler error|PROCESSING_ERROR' "$LOG" | strip | sort -u | head -30 | section "Compiler crash / cause"
grep -E ' at .*\.kt:[0-9]+:[0-9]+|\.kt:[0-9]+:[0-9]+: ' "$LOG" | grep -vE '^e: |^w: ' | strip | sort -u | head -80 | section "detekt findings"
grep -E ': (Error|Warning): .*\[[A-Za-z0-9]+\]$|Lint found|errors?, [0-9]+ warnings?' "$LOG" | strip | sort -u | head -60 | section "Lint findings"
grep -E 'Resource compilation failed|AAPT|aapt2|Failed to compile values' "$LOG" | strip | sort -u | head -20 | section "Resources"
sed -n '/What went wrong/,/^\* Try/p' "$LOG" | strip | head -80 | section "What went wrong"
exit 0
