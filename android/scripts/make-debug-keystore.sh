#!/usr/bin/env bash
# One-time helper: creates a stable DEBUG signing key and stores it as the repository secret PORTO_DEBUG_KEYSTORE_B64.
# Why: without it every CI run signs the debug APK with a new throw-away key, so Android sees a different "developer"
# each time (no in-place update, no reputation for Play Protect, nothing to register with Google).
# This key is for debug builds only. It is NOT the release key.
set -euo pipefail

DIR="${PORTO_SIGNING_DIR:-$HOME/porto-signing}"
KS="$DIR/porto-debug.keystore"
command -v keytool >/dev/null || { echo "keytool (JDK) not found" >&2; exit 1; }
command -v gh >/dev/null || { echo "gh (GitHub CLI) not found" >&2; exit 1; }

if [ -n "${GITHUB_TOKEN:-}" ]; then
  cat >&2 <<'MSG'
Codespaces sets GITHUB_TOKEN, and that token cannot write Actions secrets. Do this once, then re-run:
    unset GITHUB_TOKEN
    gh auth login
Or add the secret by hand: Settings > Secrets and variables > Actions > New repository secret
(name PORTO_DEBUG_KEYSTORE_B64, value: the output of  base64 -w0 "$HOME/porto-signing/porto-debug.keystore").
MSG
  exit 1
fi

mkdir -p "$DIR"
if [ ! -f "$KS" ]; then
  # Alias and passwords are the Android defaults, which is what the Android Gradle plugin expects for its debug key.
  keytool -genkeypair -keystore "$KS" -storepass android -keypass android -alias androiddebugkey \
    -keyalg RSA -keysize 2048 -validity 36500 -dname "CN=Porto Debug, O=Porto, C=US" >/dev/null 2>&1
  echo "Created $KS"
else
  echo "Using the existing $KS"
fi

echo "Debug certificate SHA-256 (register this with the package name <applicationId>.debug if you need to):"
keytool -list -v -keystore "$KS" -storepass android -alias androiddebugkey 2>/dev/null | sed -n 's/^ *SHA256: */  /p'

REPO="${GH_REPO:-$(gh repo view --json nameWithOwner -q .nameWithOwner)}"
base64 -w0 "$KS" | gh secret set PORTO_DEBUG_KEYSTORE_B64 --repo "$REPO"
echo "Secret PORTO_DEBUG_KEYSTORE_B64 set on $REPO. Back up $KS (outside the repository)."
