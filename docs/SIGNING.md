# Signing Porto

An APK must be signed to install. Porto signs release builds in CI from four repository secrets and never stores a
key in git. Debug builds are signed automatically with Android's debug key.

## What you edit

| What | Where | Value |
|---|---|---|
| Application id | `android/gradle.properties`, line `porto.applicationId=` | Your final id, for example `org.yourname.porto`. Lowercase, dots, letters, digits. **Choose once**: it cannot change after release. |
| Name and country | prompts of `make-keystore.sh` | Your name or organisation, two-letter country code |
| Passwords | generated for you | Random 24 characters, shown once. Save them in a password manager. |
| Four repository secrets | `upload-signing-secrets.sh` sets them | `PORTO_KEYSTORE_B64`, `PORTO_KEYSTORE_PASSWORD`, `PORTO_KEY_ALIAS`, `PORTO_KEY_PASSWORD` |

## Steps (Codespaces terminal, repo root)

```bash
# 1. Edit the application id and commit it
sed -i 's/^porto.applicationId=.*/porto.applicationId=org.yourname.porto/' android/gradle.properties
git commit -am "chore: final application id" && git push

# 2. Create the keystore (outside the repo). SAVE THE PASSWORD AND BACK UP THE FILE.
bash android/scripts/make-keystore.sh

# 3. Upload the secrets (needs: unset GITHUB_TOKEN; gh auth login. The script explains.)
bash android/scripts/upload-signing-secrets.sh

# 4. Check what is still missing
bash android/scripts/signing-doctor.sh
```

## Release

GitHub > Actions > **Android release** > Run workflow > version (for example `0.9.1-beta`).
Or: `gh workflow run release.yml -f version=0.9.1-beta`.

The run creates tag `v0.9.1-beta` and a Release containing `porto-0.9.1-beta.apk`, its `.sha256`, and a table with the
package name, APK SHA-256 and signing certificate SHA-256.

## Play Protect and developer verification

- Signing makes the APK installable. It does **not** remove the Play Protect scan prompt that Android can show for
  sideloaded apps.
- Google's developer verification ties a package name and signing key to a developer account. Enforcement started on
  2026-09-30 in Brazil, Indonesia, Singapore and Thailand and expands globally in 2027.
- Once the id and key are final: open the Android Developer Console, create a (free) hobbyist/limited-distribution
  account, and register the package name with the certificate SHA-256 from the release notes.
- Keep the same key for every release. A new key is a new app identity.

## Local signed builds (optional)

Copy `android/keystore.properties.example` to `android/keystore.properties` (git-ignored), fill it in, then
`./gradlew assembleRelease`.
