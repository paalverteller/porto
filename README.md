# Porto

A small, fast, offline document viewer for Android. No ads, no accounts, and no network
permission at all, so your files cannot leave the phone.

> **Status: beta (`0.9.0-beta`).** The foundation and the build pipeline are in place;
> the full reader is still being wired up. See [`HANDOFF.md`](HANDOFF.md).

## Formats

TXT, LOG, MD, JSON, XML, CSV, TSV, HTML (as source), PDF, FB2, EPUB.
Text-like files already open in the interim viewer; the other formats are being moved onto
their own engines.

## Install

Signed APKs are attached to each [GitHub Release](../../releases). Download the `.apk`, check it
against the `.sha256` file, and open it on the phone. Android may ask you to allow installs from
your browser or file manager, and Play Protect may offer to scan the app.

## Build

Requirements: JDK 21, Android SDK (`platforms;android-37`, `build-tools;36.0.0`).

```bash
cd android
./gradlew :core:model:test
./gradlew :app:assembleDebug        # app/build/outputs/apk/debug/
./gradlew assembleRelease           # unsigned unless signing is configured
```

GitHub Codespaces: the `.devcontainer` installs JDK 21 and the Android SDK on creation
(`android/scripts/setup-android-sdk.sh`); open a new terminal afterwards so `ANDROID_HOME` is set.

## Releases and signing

- Every push and pull request runs `debug.yml`: tests, lint, detekt, gates, debug APK.
- Pushing a tag `v*` runs `release.yml`: checks, signed release APK, GitHub Release.
- Version name = tag (without `v`); version code = workflow run number.
- Signing keys come from repository secrets in CI and from `android/keystore.properties`
  locally (see `android/keystore.properties.example`). Keystores are never committed.
- Step-by-step signing guide: [`docs/SIGNING.md`](docs/SIGNING.md).

## Repository layout

```
android/        the app (Gradle project)
docs/SPEC.md    product specification
web-preview/    browser prototype of the UI (reference only)
AGENTS.md       rules for AI agents and contributors
HANDOFF.md      current state and next steps
CHANGELOG.md    release notes
```

## License

Third-party notices: [`android/THIRD_PARTY_NOTICES.md`](android/THIRD_PARTY_NOTICES.md).
The project's own license has not been chosen yet.
