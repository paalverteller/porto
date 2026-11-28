#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
./gradlew :app:dependencies --configuration releaseRuntimeClasspath > /tmp/porto-deps.txt
if grep -Ei 'okhttp|retrofit|ktor|coil.*network|firebase|play-services|com\.google\.android\.gms|mlkit|billingclient|crashlytics|analytics|androidx\.work|appsearch|tink' /tmp/porto-deps.txt; then
  echo "FAIL: denied dependency on releaseRuntimeClasspath" >&2
  exit 1
fi
echo "OK: releaseRuntimeClasspath has no denied groups"
