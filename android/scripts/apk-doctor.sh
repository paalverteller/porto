#!/usr/bin/env bash
# Usage: apk-doctor.sh <apk>
# Prints the facts that decide whether Android / Play Protect accepts an APK, as a table (and into the GitHub run
# summary when it runs in CI). It only reports: it exits 0 unless the APK or the tools are missing.
set -uo pipefail

APK="${1:-}"
[ -f "$APK" ] || { echo "apk-doctor: no APK at '$APK'" >&2; exit 1; }
OUT="${GITHUB_STEP_SUMMARY:-/dev/stdout}"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
BT=""
if [ -n "$SDK" ] && [ -d "$SDK/build-tools" ]; then BT="$(ls -d "$SDK"/build-tools/* | sort -V | tail -n1)"; fi
tool() { if [ -n "$BT" ] && [ -x "$BT/$1" ]; then echo "$BT/$1"; elif command -v "$1" >/dev/null 2>&1; then command -v "$1"; fi; }
manifest() { command -v apkanalyzer >/dev/null 2>&1 && apkanalyzer manifest "$1" "$APK" 2>/dev/null || echo "n/a"; }
warn() { echo "::warning::apk-doctor: $1"; WARNINGS+=("$1"); }
WARNINGS=()

APP_ID="$(manifest application-id)"
VERSION="$(manifest version-name) ($(manifest version-code))"
MINSDK="$(manifest min-sdk)"
TARGET="$(manifest target-sdk)"
DEBUGGABLE="$(manifest debuggable)"
PERMS="$(manifest permissions | tr '\n' ' ')"

SIGNER="n/a"; CERT_SHA="n/a"; SCHEMES="n/a"
APKSIGNER="$(tool apksigner || true)"
if [ -n "$APKSIGNER" ]; then
  SIGN_OUT="$("$APKSIGNER" verify --verbose --print-certs "$APK" 2>&1 || true)"
  CERT_SHA="$(printf '%s\n' "$SIGN_OUT" | sed -n 's/.*Signer #1 certificate SHA-256 digest: //p' | head -n1)"
  SIGNER="$(printf '%s\n' "$SIGN_OUT" | sed -n 's/.*Signer #1 certificate DN: //p' | head -n1)"
  SCHEMES="$(printf '%s\n' "$SIGN_OUT" | sed -n 's/^Verified using \(v[0-9.]* scheme[^:]*\): true/\1/p' | tr '\n' ',' | sed 's/,$//')"
  [ -n "$SCHEMES" ] || warn "apksigner could not verify the signature: $(printf '%s\n' "$SIGN_OUT" | head -n1)"
fi

ALIGN="n/a"
ZIPALIGN="$(tool zipalign || true)"
if [ -n "$ZIPALIGN" ]; then
  if "$ZIPALIGN" -c -P 16 4 "$APK" >/dev/null 2>&1; then ALIGN="ok (16 KB)"; else ALIGN="NOT aligned"; warn "APK is not zip-aligned for 16 KB pages"; fi
fi
NATIVE="$(unzip -l "$APK" 2>/dev/null | awk '$4 ~ /\.so$/ {n++} END {print n+0}')"

case "$APP_ID" in
  com.example.*|org.yourname.*|*.yourname.*|*.example.*)
    warn "application id '$APP_ID' is still a placeholder. Set porto.applicationId in android/gradle.properties, then register it with Google." ;;
esac
[ "$DEBUGGABLE" = "true" ] && echo "apk-doctor: debuggable=true (normal for a debug build; a release APK must be false)"
case "$SIGNER" in
  *"Android Debug"*) echo "apk-doctor: signed with the Android debug certificate. If the SHA-256 below changes between runs, set the secret PORTO_DEBUG_KEYSTORE_B64 (android/scripts/make-debug-keystore.sh)." ;;
esac
case " $PERMS " in
  *REQUEST_INSTALL_PACKAGES*|*QUERY_ALL_PACKAGES*|*INTERNET*|*MANAGE_EXTERNAL_STORAGE*) warn "permission that Porto must not request is present: $PERMS" ;;
esac

{
  echo "### APK facts: $(basename "$APK")"
  echo
  echo "| | |"
  echo "|---|---|"
  echo "| Application id | \`$APP_ID\` |"
  echo "| Version | $VERSION |"
  echo "| minSdk / targetSdk | $MINSDK / $TARGET |"
  echo "| Debuggable | $DEBUGGABLE |"
  echo "| Signature schemes | ${SCHEMES:-n/a} |"
  echo "| Signer | ${SIGNER} |"
  echo "| Certificate SHA-256 | \`$CERT_SHA\` |"
  echo "| 16 KB alignment | $ALIGN |"
  echo "| Native libraries | $NATIVE |"
  echo "| Permissions | ${PERMS:-none} |"
  if [ "${#WARNINGS[@]}" -gt 0 ]; then
    echo
    echo "**Warnings**"
    for w in "${WARNINGS[@]}"; do echo "- $w"; done
  fi
  echo
} >> "$OUT"
exit 0
