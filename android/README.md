# Porto (Android app)

Offline document viewer for Android. No `INTERNET` permission, no ads, no accounts.
Repository overview: [`../README.md`](../README.md). Current state: [`../HANDOFF.md`](../HANDOFF.md).

## Requirements

- JDK 21
- Android SDK: `compileSdk 37.1` (Compose 1.13 needs it), `build-tools 36.0.0`, `minSdk 30`, `targetSdk 36`
- `android.builtInKotlin=false` (already set in `gradle.properties`; AGP prints a deprecation warning)

## Build

```bash
bash scripts/setup-android-sdk.sh     # once, Codespaces
./gradlew :core:model:test
./gradlew :app:assembleDebug          # app/build/outputs/apk/debug/
./gradlew assembleRelease             # signed if signing is configured, otherwise unsigned
```

## Versioning

`gradle.properties` holds `porto.versionName` and `porto.versionCode` for local builds. The release workflow overrides
them: version name = the version you type, version code derived from it (`bash scripts/release-version.sh code 0.9.1-beta`
prints 90131; the formula is in the script header). Debug builds use the id suffix `.debug` and the run number as version code.

## Signing

Locally: copy `keystore.properties.example` to `keystore.properties` and fill it in.
CI: repository secrets `PORTO_KEYSTORE_B64`, `PORTO_KEYSTORE_PASSWORD`, `PORTO_KEY_ALIAS`, `PORTO_KEY_PASSWORD`.
Guide: [`../docs/SIGNING.md`](../docs/SIGNING.md). Without signing, the release APK cannot be installed.

## CI (manual only)

- [`debug.yml`](../.github/workflows/debug.yml): debug APK; optional tests, lint, detekt, gates
- [`release.yml`](../.github/workflows/release.yml): signed release, gates, tag and GitHub Release (`dry_run` input: build and check only)
- [`setup-android`](../.github/actions/setup-android/action.yml): JDK 21, runner SDK, Gradle (open-source `basic` cache provider)
- Helpers: `scripts/release-version.sh`, `scripts/release-notes.sh`, `scripts/apk-doctor.sh`, `scripts/make-debug-keystore.sh`

## Gates

```bash
bash scripts/check-permissions.sh app/build/outputs/apk/release/*.apk
bash scripts/check-deps.sh
bash scripts/cjk-check.sh
bash scripts/ui-literals.sh
bash scripts/apk-doctor.sh app/build/outputs/apk/debug/*.apk   # facts only, never fails
```

`INTERNET` is never allowlisted. See [DECISIONS.md](docs/DECISIONS.md) and [BUILD_REPORT.md](docs/BUILD_REPORT.md).
The application id comes from `porto.applicationId` in `gradle.properties` (now the example `org.yourname.porto`: replace it
with the final id before registering the app with Google). The Kotlin namespace stays `com.example.viewer`.
