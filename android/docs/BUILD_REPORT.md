# Build report

Checked on 2026-11-27 in the build environment (JDK 21, no Android SDK).

> Snapshot kept as history. The current state is in `HANDOFF.md`; the human steps below were updated on 2026-12-05.

## Checklist

| Check | Result |
|---|---|
| `:core:model:test` | Pass, 18 tests, 0 failures |
| CJK scan | Pass (`scripts/cjk-check.sh`) |
| UI literals outside designsystem | Pass (`scripts/ui-literals.sh`) |
| Manifest source has no `INTERNET` | Pass. The permission gate on a real APK still needs `assembleRelease` |
| Dependency denylist | Script is in CI. It was not run here: it needs the Android SDK to resolve `releaseRuntimeClasspath` |
| Web preview typecheck / production build | See the command log for this package |
| Reader layout | Toolbar is in the document flow. It no longer covers the text. Desktop and 390px checked, light theme, EN and RU settings |
| Dead code | Removed unused `totalBytes`. Engines, spool, and Room stay: they are the phone implementation, not leftovers |
| Release APK, zipalign, instrumented tests, Roborazzi | Not run. This machine has no Android SDK and no emulator. GitHub Actions installs API 37 and is the place that emits the unsigned APK |

## Not verified here

`:app:assembleRelease` was not produced. Actions installs `platforms;android-37.1` and `build-tools;36.0.0`.

## Human steps before Play

1. Set the final application id in `porto.applicationId` (`android/gradle.properties`). It is still the example `org.yourname.porto`.
2. Create the release keystore (`docs/SIGNING.md`). Without it the release APK is unsigned.
3. Run `scripts/check-permissions.sh` on that APK. `INTERNET` is not allowlisted.
4. Confirm 16 KB alignment with `zipalign -c -P 16 -v 4`.
5. Fill the Play data-safety form from `docs/store/data-safety.md`.
6. Keep the closed test under 1,000 testers until beta feedback is in.

The Compose phone UI is a home shell. The full reader (home, viewer, settings, about, beta report) is the browser preview in this workspace. The phone modules (model, data, text, PDF, rich text) are in this tree for Codespaces to compile.
