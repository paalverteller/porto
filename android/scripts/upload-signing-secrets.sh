#!/usr/bin/env bash
# Uploads the four signing secrets to the GitHub repository, then deletes the helper files
# (porto-release.jks.b64 and signing.env). The .jks itself stays.
set -euo pipefail

DIR="${PORTO_SIGNING_DIR:-$HOME/porto-signing}"
B64="$DIR/porto-release.jks.b64"
ENVF="$DIR/signing.env"
[ -f "$B64" ] && [ -f "$ENVF" ] || { echo "Run android/scripts/make-keystore.sh first (or the helper files were already deleted)." >&2; exit 1; }
command -v gh >/dev/null || { echo "gh (GitHub CLI) not found" >&2; exit 1; }

if [ -n "${GITHUB_TOKEN:-}" ]; then
  cat >&2 <<'EOF'
Codespaces sets GITHUB_TOKEN, and that token cannot write Actions secrets. Do this once, then re-run:
    unset GITHUB_TOKEN
    gh auth login          # GitHub.com > HTTPS > paste a token with the 'repo' scope (or log in with the browser)
Or add the secrets by hand: Settings > Secrets and variables > Actions > New repository secret.
EOF
  exit 1
fi

# shellcheck disable=SC1090
source "$ENVF"
REPO="${GH_REPO:-$(gh repo view --json nameWithOwner -q .nameWithOwner)}"
echo "Setting secrets on $REPO"
gh secret set PORTO_KEYSTORE_B64 --repo "$REPO" < "$B64"
printf '%s' "$PORTO_KEYSTORE_PASSWORD" | gh secret set PORTO_KEYSTORE_PASSWORD --repo "$REPO"
printf '%s' "$PORTO_KEY_ALIAS"         | gh secret set PORTO_KEY_ALIAS --repo "$REPO"
printf '%s' "$PORTO_KEY_PASSWORD"      | gh secret set PORTO_KEY_PASSWORD --repo "$REPO"

rm -f "$B64" "$ENVF"
echo "Done. Helper files deleted; the keystore is still in $DIR - back it up."
