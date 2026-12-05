# Signing Porto

An APK must be signed to install. Porto signs release builds in CI from four repository secrets and never stores a
key in git. Debug builds use a separate, stable debug key (section "Debug key"); it is not the release key.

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
package name, APK SHA-256 and signing certificate SHA-256, then the CHANGELOG section for the version (or `[Unreleased]`)
and the commits since the previous release.

Accepted versions: `1.2.3` and `1.2.3-alpha|beta|rc[.N]`. The version code is derived from the version
(MAJOR*1000000 + MINOR*10000 + PATCH*100 + stage; stable 99, alpha.N = N, beta.N = 30+N, rc.N = 60+N), and the run is
refused if the code is not higher than that of every earlier `v*` tag. Tick `dry_run` to build and check everything
without tagging or publishing. Start it from the default branch. Before a release, move the `[Unreleased]` notes in
`CHANGELOG.md` under a `## [<version>]` heading so the Release shows exactly that section.

On a public repository the run also signs a build provenance attestation. Anyone can check a download with
`gh attestation verify porto-0.9.1-beta.apk -R <owner>/<repo>`.

## Debug key

Without it, every CI run signs the debug APK with a new throw-away key: the new build cannot update the old install
(Android reports a signature mismatch) and there is no stable identity to register with Google. Once:

```bash
unset GITHUB_TOKEN
gh auth login
bash android/scripts/make-debug-keystore.sh
```

The script creates `~/porto-signing/porto-debug.keystore` (Android's default alias and passwords, debug use only) and
stores it as the repository secret `PORTO_DEBUG_KEYSTORE_B64`. The debug workflow restores it automatically.
Uninstall an old debug build once before installing the first one signed with this key.

## Play Protect and developer verification

- Signing makes the APK installable. It does **not** remove the Play Protect scan prompt that Android can show for
  sideloaded apps.
- Google's developer verification ties a package name and signing key to a developer account. Enforcement started on
  2026-09-30 in Brazil, Indonesia, Singapore and Thailand and expands globally in 2027.
- Once the id and key are final: open the Android Developer Console, create a (free) hobbyist/limited-distribution
  account, and register the package name with the certificate SHA-256 from the release notes. A limited-distribution
  account needs no ID check and covers up to 20 devices; a full verified account is for wider distribution.
- Debug builds have their own package name (`<id>.debug`) and key: register that pair too if you install debug builds on
  a device where verification is enforced. A package can carry more than one key.
- Installs through `adb install` do not need registration, and the one-time advanced flow (Developer options, with a
  waiting period) lets an unregistered app be installed. Sources: developer.android.com/developer-verification (FAQ),
  read 2026-12-05; check them again, the rules are still rolling out.
- Every debug and release run prints an APK facts table (`android/scripts/apk-doctor.sh`). Attach it when you report
  a Play Protect or install problem, together with the exact text of the dialog.
- Keep the same key for every release. A new key is a new app identity.

## Local signed builds (optional)

Copy `android/keystore.properties.example` to `android/keystore.properties` (git-ignored), fill it in, then
`./gradlew assembleRelease`.
