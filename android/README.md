# Porto (Android app)

Offline document viewer for Android. No `INTERNET` permission, no ads, no accounts.
Repository overview: [`../README.md`](../README.md). Current state: [`../HANDOFF.md`](../HANDOFF.md).

## Requirements

- JDK 21
- Android SDK: `compileSdk 37`, `build-tools 36.0.0`, `minSdk 30`
- `android.builtInKotlin=false` (already set in `gradle.properties`)

## Build

```bash
./gradlew :core:model:test
./gradlew :app:assembleDebug     # app/build/outputs/apk/debug/
./gradlew assembleRelease        # app/build/outputs/apk/release/ (signed if signing is configured)
```

## Versioning

`gradle.properties` holds `porto.versionName` / `porto.versionCode` for local builds.
CI overrides them: the version name comes from the tag (`v0.9.1-beta` -> `0.9.1-beta`) and the
version code from the workflow run number. Debug builds use the id suffix `.debug`.

## Signing

Locally: copy `keystore.properties.example` to `keystore.properties` and fill it in.
CI: repository secrets `PORTO_KEYSTORE_B64`, `PORTO_KEYSTORE_PASSWORD`, `PORTO_KEY_ALIAS`,
`PORTO_KEY_PASSWORD`. Create a keystore with `bash scripts/make-keystore.sh`.
Without any of this the release APK is unsigned (it cannot be installed).

## CI

- [`debug.yml`](../.github/workflows/debug.yml) - every push/PR: debug APK; tests, lint, detekt, gates
- [`release.yml`](../.github/workflows/release.yml) - tag `v*`: signed release, gates, GitHub Release

## Gates

```bash
bash scripts/check-permissions.sh app/build/outputs/apk/release/*.apk
bash scripts/check-deps.sh
bash scripts/cjk-check.sh
bash scripts/ui-literals.sh
zipalign -c -P 16 -v 4 app/build/outputs/apk/release/*.apk
```

`INTERNET` is never allowlisted. See [DECISIONS.md](docs/DECISIONS.md) and [BUILD_REPORT.md](docs/BUILD_REPORT.md).

The application id is `com.example.viewer` until you change `porto.applicationId` in `gradle.properties`.
