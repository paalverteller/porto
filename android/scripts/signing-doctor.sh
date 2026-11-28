#!/usr/bin/env bash
# Read-only checklist: what is still missing before the first signed release.
# Usage: bash android/scripts/signing-doctor.sh
cd "$(dirname "$0")/.."
DIR="${PORTO_SIGNING_DIR:-$HOME/porto-signing}"
ok()   { printf '  [ok]   %s\n' "$*"; }
todo() { printf '  [TODO] %s\n' "$*"; }

APP_ID="$(grep '^porto.applicationId=' gradle.properties | cut -d= -f2)"
case "$APP_ID" in
  com.example.*) todo "application id is the placeholder '$APP_ID': edit porto.applicationId in android/gradle.properties" ;;
  *)             ok   "application id: $APP_ID" ;;
esac
ok "version: $(grep '^porto.versionName=' gradle.properties | cut -d= -f2) (CI sets the real one from the tag)"

if [ -f "$DIR/porto-release.jks" ]; then ok "keystore exists: $DIR/porto-release.jks (is it backed up?)"
else todo "no keystore at $DIR: run bash android/scripts/make-keystore.sh"; fi

if git ls-files 2>/dev/null | grep -Eq '\.(jks|keystore|p12|pfx)$|(^|/)keystore\.properties$'; then
  todo "a signing file is tracked by git: remove it (git rm --cached) and treat the key as compromised"
else ok "no signing files tracked by git"; fi

if command -v gh >/dev/null && SECRETS="$(gh secret list 2>/dev/null)"; then
  for s in PORTO_KEYSTORE_B64 PORTO_KEYSTORE_PASSWORD PORTO_KEY_ALIAS PORTO_KEY_PASSWORD; do
    if grep -q "^$s" <<<"$SECRETS"; then ok "secret $s is set"; else todo "secret $s is missing"; fi
  done
else
  todo "cannot read repository secrets from here; check Settings > Secrets and variables > Actions for the four PORTO_* secrets"
fi

APK="$(ls app/build/outputs/apk/release/*.apk 2>/dev/null | head -n1 || true)"
if [ -n "$APK" ] && command -v apksigner >/dev/null; then
  apksigner verify --print-certs "$APK" | grep -E 'Signer #1 certificate (DN|SHA-256)' || todo "release APK at $APK is not signed"
else
  ok "after the first tagged release, the certificate SHA-256 is in the workflow run summary"
fi
echo
echo "Then: register '$APP_ID' + that SHA-256 fingerprint in the Android Developer Console (see docs/SIGNING.md)."
