# Handoff

State of the project as of 2026-11-28 (version `0.9.0-beta`). Update this file whenever the
state changes. Rules for agents are in `AGENTS.md`.

## Where we are

| Area | State |
|---|---|
| Core modules (model, io-api, data, designsystem) | Written. `:core:model` has 18 unit tests. |
| Engines (text, PDF, rich text) | Written, **not wired to the UI**. |
| App shell | Home screen plus an **interim** viewer (see below). |
| CI | `debug.yml` and `release.yml`. Neither has completed a green run yet. |
| Signing | Wired, **no keystore created yet**. |
| Store listing | Drafts in `android/docs/store/`. |

## Verified vs not verified

- **Verified:** the repo layout and file contents by reading them. The patch scripts that
  restructured the repo were run on a copy and are idempotent.
- **Not verified:** that the project compiles. The original build report says no Android SDK
  was available when the code was generated, so `:app:assembleDebug`, `lint`, `detekt`,
  instrumented tests and `zipalign` have never run. The first CI run will likely surface
  version, lint or detekt problems. Fix them one at a time from the Actions log.

## Known gaps and inconsistencies

1. **The engine-based viewer is not implemented.** Missing: ingest (`DocumentIngestor` has no
   Hilt binding), engine selection, history/recents (Room), reader UI per engine, search,
   appearance settings, settings/about/beta-report screens. `web-preview/` shows the intended UI.
2. **Interim viewer** (`app/.../ui/ViewerViewModel.kt`): shows text-like files as plain source,
   first 2 MB only, no Markdown or HTML rendering. PDF, EPUB and FB2 are handed to another app.
   Delete it when the engine-based viewer lands.
3. **HTML** is not a format in the model/engines. It is shown as source text by the interim viewer.
4. **PDF library version** is `1.0.0-beta01`, the latest release (checked 2026-11-28). `DECISIONS.md` was corrected.
5. **Application id** is the placeholder `com.example.viewer`. Change `porto.applicationId`
   in `android/gradle.properties` before the first signed release (the namespace can stay).
6. **Release build is not minified** (`isMinifyEnabled = false`). Turn on R8 only together with
   a device test of the release APK.
7. **Intent filters** include `application/octet-stream`, so Porto appears for unknown file
   types. That is intentional (messengers send files this way) but worth revisiting.

## Next steps, in order

1. Push, open the Actions tab, get `debug.yml` green. Open failures: the dependency gate
   (`check-deps.sh` now prints the offending coordinates and who pulls them in) and whatever
   `Unit tests` / `Lint and detekt` report on the first full run.
2. Follow `docs/SIGNING.md`: final application id, `make-keystore.sh`, `upload-signing-secrets.sh`,
   `signing-doctor.sh`.
3. Tag `v0.9.1-beta`, install the signed APK on a real device.
4. Register the package name and the SHA-256 fingerprint (workflow run summary) with Google.
5. Wire the engine-based viewer, only after step 1 is green, starting with text and Markdown.

## Release checklist

Repository secrets (Settings > Secrets and variables > Actions):

| Secret | Value |
|---|---|
| `PORTO_KEYSTORE_B64` | base64 of the `.jks` file |
| `PORTO_KEYSTORE_PASSWORD` | keystore password |
| `PORTO_KEY_ALIAS` | key alias (the helper script uses `porto`) |
| `PORTO_KEY_PASSWORD` | key password (same as the store password for PKCS12) |

Release: `git tag v0.9.1-beta && git push origin v0.9.1-beta`. The workflow uses the tag as the
version name and the run number as the version code (it must only ever go up).

**Play Protect and developer verification.** A signed APK installs, but Play Protect can still
show a scan prompt for sideloaded apps, and signing alone does not remove it. Google's developer
verification links a package name and signing key to a developer account; enforcement started
on 2026-09-30 in Brazil, Indonesia, Singapore and Thailand and expands globally in 2027.
Register the app in the Android Developer Console (free hobbyist accounts exist) once the
application id and key are final. Losing the keystore means the app can never be updated under
the same identity, so back it up.

## Gotchas

- `android.builtInKotlin=false` with the `kotlin-android` plugin works but AGP prints a deprecation warning.
  Migrating to built-in Kotlin is a separate task; do it after the build is green.
- `compileSdk` is 37 and `targetSdk` is 36; CI installs `platforms;android-37`.
- Release APKs must pass `zipalign -c -P 16` (16 KB page size).
- `gradlew` must keep LF endings and the executable bit, or Linux CI fails.
