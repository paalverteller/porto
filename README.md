# Porto

A small, fast, offline document viewer for Android. No ads, no accounts, and no network permission at all,
so your files cannot leave the phone.

> **Status: beta (`0.9.0-beta`).** The foundation and the build pipeline are in place; the full reader is still
> being wired up. See [`HANDOFF.md`](HANDOFF.md).

## Formats

TXT, LOG, MD, JSON, XML, CSV, TSV, HTML (as source), PDF, FB2, EPUB.
Text-like files open in the interim viewer; the other formats are being moved onto their own engines.

## Install

Signed APKs are attached to each [GitHub Release](../../releases). Download the `.apk`, compare it with the SHA-256
shown in the release notes, and open it on the phone. Android may ask you to allow installs from your browser or file
manager, and Play Protect may offer to scan the app.

## Build

Requirements: JDK 21, Android SDK (`platforms;android-37.1`, `build-tools;36.0.0`).

```bash
bash android/scripts/setup-android-sdk.sh   # once; Codespaces
cd android
./gradlew :core:model:test
./gradlew :app:assembleDebug                # app/build/outputs/apk/debug/
```

## Workflows (manual)

Both workflows run only when you start them: GitHub > Actions > pick the workflow > Run workflow.

- **Android debug**: debug APK, plus unit tests, lint, detekt and gates (optional checkbox).
- **Android release**: enter a version such as `0.9.1-beta`. It builds and signs the APK, runs the gates, creates the tag
  `v0.9.1-beta` and a GitHub Release with the APK, a `.sha256` file, and the signing fingerprint.
  Version name = the version you enter; version code = the run number.

Signing keys come from repository secrets (see [`docs/SIGNING.md`](docs/SIGNING.md)). Keystores are never committed.

## Repository layout

```
android/        the app (Gradle project)
docs/           SPEC.md, SIGNING.md, PROJECT_INSTRUCTIONS.md
web-preview/    browser prototype of the UI (reference only)
AGENTS.md       rules for AI agents and contributors, patch workflow
HANDOFF.md      current state and next steps
CHANGELOG.md    release notes
```

## License

Third-party notices: [`android/THIRD_PARTY_NOTICES.md`](android/THIRD_PARTY_NOTICES.md).
The project's own license has not been chosen yet.
