#!/usr/bin/env bash
# Creates the Porto release keystore OUTSIDE the repository and prints what to do next.
# Usage:  bash android/scripts/make-keystore.sh
# Optional: PORTO_DNAME="CN=Your Name, O=Porto, C=NO"  PORTO_KEY_ALIAS=porto  PORTO_SIGNING_DIR=~/porto-signing
set -euo pipefail

DIR="${PORTO_SIGNING_DIR:-$HOME/porto-signing}"
KEYSTORE="$DIR/porto-release.jks"
ALIAS="${PORTO_KEY_ALIAS:-porto}"
DNAME="${PORTO_DNAME:-CN=Porto, O=Porto, C=XX}"

command -v keytool >/dev/null || { echo "keytool not found (install JDK 21)" >&2; exit 1; }
command -v openssl >/dev/null || { echo "openssl not found" >&2; exit 1; }
if [ -e "$KEYSTORE" ]; then
  echo "Refusing to overwrite existing $KEYSTORE" >&2
  exit 1
fi

mkdir -p "$DIR"
chmod 700 "$DIR"
PASS="$(openssl rand -base64 36 | tr -d '/+=\n' | cut -c1-24)"

keytool -genkeypair -v \
  -keystore "$KEYSTORE" -storetype PKCS12 \
  -alias "$ALIAS" -keyalg RSA -keysize 4096 -validity 10000 \
  -storepass "$PASS" -keypass "$PASS" -dname "$DNAME" >/dev/null
chmod 600 "$KEYSTORE"
base64 -w0 "$KEYSTORE" > "$KEYSTORE.b64"
chmod 600 "$KEYSTORE.b64"

cat <<EOF

Keystore created: $KEYSTORE
Alias:            $ALIAS
Password (store and key, shown ONCE - save it in a password manager now):

    $PASS

IMPORTANT
  * If you lose this keystore or its password, the app can never be updated under the same identity.
  * Codespaces deletes files outside /workspaces with the codespace. Back the keystore up:
      cp "$KEYSTORE" "\$PWD/porto-release.jks"   # then right-click it in the Explorer > Download, then:
      rm "\$PWD/porto-release.jks"
    (*.jks is git-ignored, but do not leave it in the repo.)

Add the four repository secrets (Settings > Secrets and variables > Actions), or with gh:
    gh secret set PORTO_KEYSTORE_B64      < "$KEYSTORE.b64"
    printf '%s' '$PASS'  | gh secret set PORTO_KEYSTORE_PASSWORD
    printf '%s' '$ALIAS' | gh secret set PORTO_KEY_ALIAS
    printf '%s' '$PASS'  | gh secret set PORTO_KEY_PASSWORD
(The default Codespaces token usually cannot write secrets; use the web UI or 'gh auth login' first.)

Then delete the helper file:  rm "$KEYSTORE.b64"
EOF
