#!/usr/bin/env bash
set -euo pipefail
APK="${1:?usage: check-permissions.sh <apk>}"
APP_ID="${APP_ID:-com.example.viewer}"
if ! command -v apkanalyzer >/dev/null 2>&1; then
  echo "FAIL: apkanalyzer not on PATH" >&2
  exit 1
fi
found="$(apkanalyzer manifest permissions "$APK" | sort -u)"
allowed="$(grep -v '^#' config/permissions-allowlist.txt | sed '/^$/d' | sed "s/{APPLICATION_ID}/$APP_ID/" | sort -u)"
if echo "$found" | grep -q 'android.permission.INTERNET'; then
  echo "FAIL: INTERNET present" >&2
  exit 1
fi
extra="$(comm -23 <(echo "$found") <(echo "$allowed") || true)"
if [ -n "$extra" ]; then
  echo "FAIL: permissions outside allowlist:" >&2
  echo "$extra" >&2
  exit 1
fi
echo "OK: $(echo "$found" | wc -l) permission(s), all allowlisted"
