#!/usr/bin/env bash
# Fails if the release runtime classpath contains a denied library (network, analytics, Play Services...).
# Only real dependency-tree lines are inspected: Gradle also prints warnings and task headers into the same
# output, and those must never match (patch 7: "builtInKotlin" used to match the pattern "tink").
# On failure it prints the offending lines and which dependency pulls each one in.
# A deliberate exception goes into config/deps-allowlist.txt (one group:artifact per line); it needs a human decision.
set -euo pipefail
cd "$(dirname "$0")/.."

OUT="${TMPDIR:-/tmp}/porto-deps.txt"
DENY='okhttp|retrofit|ktor|coil.*network|firebase|play-services|com\.google\.android\.gms|mlkit|billingclient|crashlytics|analytics|androidx\.work|appsearch|com\.google\.crypto\.tink'

./gradlew :app:dependencies --configuration releaseRuntimeClasspath --console=plain > "$OUT"

grep -E '^[| ]*[+\\]---' "$OUT" > "$OUT.deplines" || true
if [ ! -s "$OUT.deplines" ]; then
  echo "FAIL: no dependency lines found in $OUT (Gradle output changed, or the configuration is empty)" >&2
  exit 1
fi

grep -Ei "$DENY" "$OUT.deplines" | sort -u > "$OUT.hits" || true
if [ -f config/deps-allowlist.txt ]; then
  grep -vE '^[[:space:]]*(#|$)' config/deps-allowlist.txt > "$OUT.allow" || true
  if [ -s "$OUT.allow" ] && [ -s "$OUT.hits" ]; then
    grep -vFf "$OUT.allow" "$OUT.hits" > "$OUT.hits2" || true
    mv "$OUT.hits2" "$OUT.hits"
  fi
fi

if [ -s "$OUT.hits" ]; then
  echo "FAIL: denied dependency on releaseRuntimeClasspath. Offending lines:" >&2
  cat "$OUT.hits" >&2
  if [ -n "${GITHUB_STEP_SUMMARY:-}" ]; then
    { echo "### Denied dependencies"; echo '```'; cat "$OUT.hits"; echo '```'; } >> "$GITHUB_STEP_SUMMARY"
  fi
  grep -oE '[A-Za-z0-9_.-]+:[A-Za-z0-9_.-]+' "$OUT.hits" | sort -u | head -5 | while read -r coord; do
    echo >&2
    echo "--- who pulls in $coord ---" >&2
    ./gradlew :app:dependencyInsight --configuration releaseRuntimeClasspath --dependency "$coord" --console=plain 2>&1 | head -40 >&2 || true
  done
  exit 1
fi
echo "OK: releaseRuntimeClasspath has no denied groups ($(wc -l < "$OUT.deplines") dependency lines checked)"
