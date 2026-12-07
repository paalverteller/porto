# Porto

A small, fast, offline document viewer for Android. No ads, no accounts, and no network permission at all,
so your files cannot leave the phone.

> **Status: beta (`0.9.0-beta`).** The foundation and the build pipeline are in place; the full reader is still
> being wired up. See [`HANDOFF.md`](HANDOFF.md).

## Formats

TXT, LOG, MD, JSON, XML, CSV, TSV, HTML (as source), PDF, DOCX, ODT, FB2, EPUB.
Text-like files, PDF, DOCX and ODT open inside Porto (interim viewer). EPUB and FB2 are handed to another app for now;
the real engines are being wired in.

## Features

- Opens files from the file picker or from any app's "open with" (also "send to"); the last 10 files are on the home screen.
  Each opened file is copied into `Documents/Porto-files` (visible in your file manager; other apps with storage access can
  read it), so the list keeps working after a restart.
- **Share** button in the top bar (it hides with the bar while you scroll): sends a copy of the open file through
  Android's share sheet. Porto adds no permission for this.
- **Sign a PDF**: draw your signature once in the settings. In a PDF tap the pen in the top bar, drag the signature to the
  place (pinch to resize), tap the check mark and choose whether to save a signed copy. The copy is saved as
  `<name>-signed.pdf` in `Documents/Porto-files`; its pages become images, so its text cannot be selected. The original is
  never changed. This is a picture of a signature, not a digital signature.
- **Settings** (button above Open file): theme from a dropdown (device, light, dark), color scheme (page background of the
  light theme: White Sail, Quiet Harbor, Dockside Sunset, Porto Rooftops), and "Set as default", which guides you through Android's own
  "open with / Always" window, and **Clean up**, which removes Porto's own temporary files and forgotten copies (it cannot
  clean other apps or the system: Android does not allow that). The dark theme is Midnight Indigo.

## Install

Signed APKs are attached to each [GitHub Release](../../releases). Download the `.apk`, compare it with the SHA-256
shown in the release notes, and open it on the phone. Android may ask you to allow installs from your browser or file
manager, and Play Protect may offer to scan the app. On devices where Google's developer verification is enforced
(Brazil, Indonesia, Singapore, Thailand since 2026-09-30; global in 2027) an app from an unregistered developer needs
Android's one-time "advanced flow" or `adb install`; see [`docs/SIGNING.md`](docs/SIGNING.md).
On a public repository you can also check where a download was built: `gh attestation verify porto-<version>.apk -R <owner>/<repo>`.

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

- **Android debug**: debug APK, plus unit tests, lint, detekt and gates (optional checkbox). The run summary shows an
  APK facts table (application id, targetSdk, signer, 16 KB alignment, permissions). With the optional secret
  `PORTO_DEBUG_KEYSTORE_B64` every debug APK has the same signing key.
- **Android release**: enter a version such as `0.9.1-beta`. It builds and signs the APK, runs the gates, creates the tag
  `v0.9.1-beta` and a GitHub Release with the APK, a `.sha256` file, and the signing fingerprint.
  Accepted versions: `1.2.3` and `1.2.3-alpha|beta|rc[.N]`. The version code is derived from the version
  (`0.9.1-beta` = 90131, `1.0.0` = 1000099), so it always grows with the version. Tick `dry_run` to build and check
  without publishing. Run it from the default branch.

Signing keys come from repository secrets (see [`docs/SIGNING.md`](docs/SIGNING.md)). Keystores are never committed.

## Repository layout

```
.github/        manual workflows and the setup-android action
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
