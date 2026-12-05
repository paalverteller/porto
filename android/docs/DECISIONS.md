# Decisions

## No network

The merged manifest must not contain `android.permission.INTERNET`. `scripts/check-permissions.sh` fails the build if it appears, and if any permission is outside `config/permissions-allowlist.txt`.

There is no HTTP client, Firebase, Play Services, WorkManager, or Coil network artifact. Images inside EPUB/FB2 are decoded from the local archive only.

## `compileSdk 37.1` and PDF

PDF uses `androidx.pdf` 1.0.0-beta01 (the latest release as of 2026-08-26) with `SandboxedPdfLoader`. Compose 1.13 (BOM 2026.11.01) requires `compileSdk 37.1`, set with `porto.compileSdk=37` and `porto.compileSdkMinor=1`. `targetSdk` stays 36. `minSdk` is 30.

In-document PDF search is enabled only when Android 12 extension level is at least 13. Otherwise the search control is hidden. There is no fallback that needs the network.

## Kotlin

`android.builtInKotlin=false` and `org.jetbrains.kotlin.android` are set together, which is what current Android Gradle Plugin requires.

## Storage

Large files are snapshotted into app storage with a hard cap, free-space reserve, and a 14-day TTL. Pins and auto-pins are exempt from TTL. Auto-pin is cleared below 2% and at or above 98% progress, and the auto-pin set is capped at 1.5 GB by dropping the oldest.

Fingerprints are full SHA-256 under 4 MB, a quick size-plus-header fingerprint above that (with a full hash after the snapshot), and a volatile id when the size is unknown so two different files cannot collapse into one history row.

## Identity

`applicationId` comes from `porto.applicationId` in `android/gradle.properties` (never hard-coded elsewhere). It is still the
example `org.yourname.porto`; debug builds add `.debug`. The Kotlin namespace stays `com.example.viewer`. A final id, signing
and the Play listing are human steps. See `docs/BUILD_REPORT.md` and `../docs/SIGNING.md`.

## Beta report

The report is a local JSON file shared through `FileProvider`. It never includes document bytes, titles, paths, or URIs. The share sheet is the user's choice of destination. The app does not upload it.
