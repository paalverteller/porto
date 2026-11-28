#!/usr/bin/env bash
# Creates the Porto release keystore OUTSIDE the repository.
# Usage:  bash android/scripts/make-keystore.sh
# It asks for your name/organisation and country, or read them from the environment:
#   PORTO_CN="Your Name or Org"  PORTO_C=NO  PORTO_KEY_ALIAS=porto  PORTO_SIGNING_DIR=~/porto-signing
set -euo pipefail

DIR="${PORTO_SIGNING_DIR:-$HOME/porto-signing}"
KEYSTORE="$DIR/porto-release.jks"
ALIAS="${PORTO_KEY_ALIAS:-porto}"

command -v keytool >/dev/null || { echo "keytool not found (install JDK 21)" >&2; exit 1; }
command -v openssl >/dev/null || { echo "openssl not found" >&2; exit 1; }
if [ -e "$KEYSTORE" ]; then
  echo "Refusing to overwrite existing $KEYSTORE" >&2
  exit 1
fi

CN="${PORTO_CN:-}"
C="${PORTO_C:-}"
[ -n "$CN" ] || read -r -p "Your name or organisation (shown in the certificate): " CN
[ -n "$C" ]  || read -r -p "Two-letter country code (for example NO, US, DE): " C
[[ "$C" =~ ^[A-Za-z]{2}$ ]] || { echo "Country must be two letters" >&2; exit 1; }
CN="${CN//,/ }"

mkdir -p "$DIR"
chmod 700 "$DIR"
PASS="$(openssl rand -base64 36 | tr -d '/+=\n' | cut -c1-24)"

keytool -genkeypair -v \
  -keystore "$KEYSTORE" -storetype PKCS12 \
  -alias "$ALIAS" -keyalg RSA -keysize 4096 -validity 10000 \
  -storepass "$PASS" -keypass "$PASS" \
  -dname "CN=$CN, O=Porto, C=${C^^}" >/dev/null
chmod 600 "$KEYSTORE"
base64 -w0 "$KEYSTORE" > "$KEYSTORE.b64"
{
  echo "PORTO_KEYSTORE_PASSWORD='$PASS'"
  echo "PORTO_KEY_ALIAS='$ALIAS'"
  echo "PORTO_KEY_PASSWORD='$PASS'"
} > "$DIR/signing.env"
chmod 600 "$KEYSTORE.b64" "$DIR/signing.env"

cat <<EOF

Keystore created: $KEYSTORE
Alias:            $ALIAS
Password (store and key):   $PASS

SAVE THE PASSWORD AND A COPY OF THE KEYSTORE NOW (password manager, offline backup).
If either is lost the app can never be updated under the same identity.
Codespaces deletes files outside /workspaces together with the codespace. To download the keystore:
    cp "$KEYSTORE" ./porto-release.jks     # right-click it in the Explorer > Download
    rm ./porto-release.jks                 # then delete the copy ( *.jks is git-ignored anyway )

Next:
    bash android/scripts/upload-signing-secrets.sh   # sets the four GitHub secrets, then deletes the helper files
    bash android/scripts/signing-doctor.sh           # shows what is still missing
EOF
