# Порто

Offline document viewer for Android. No `INTERNET` permission, no ads, no accounts.

The phone app lives in this directory. The browser preview at the repository root is the same reading experience (home, viewer, settings, about, beta report) so it can be tried without an Android SDK.

## Requirements

- JDK 21
- Android SDK: `compileSdk 37`, `build-tools 36.0.0`, `minSdk 30`
- `android.builtInKotlin=false` (already set in `gradle.properties`)

## Build

```bash
cd android
./gradlew :core:model:test
./gradlew :app:assembleDebug
./gradlew assembleRelease
```

Release APK: `app/build/outputs/apk/release/`.

## CI

- [`.github/workflows/debug.yml`](../.github/workflows/debug.yml) — unit tests and debug APK
- [`.github/workflows/release.yml`](../.github/workflows/release.yml) — unsigned release, permission gate, dependency denylist, 16 KB ELF alignment
- [`.github/workflows/build.yml`](../.github/workflows/build.yml) — tests, lint, detekt, the same gates

## Gates

```bash
bash scripts/check-permissions.sh app/build/outputs/apk/release/*.apk
bash scripts/check-deps.sh
bash scripts/cjk-check.sh
bash scripts/ui-literals.sh
zipalign -c -P 16 -v 4 app/build/outputs/apk/release/*.apk
```

`INTERNET` is never allowlisted. See [DECISIONS.md](docs/DECISIONS.md) and [BUILD_REPORT.md](docs/BUILD_REPORT.md).

Application id is `com.example.viewer` until you change `porto.applicationId` in `gradle.properties`.
