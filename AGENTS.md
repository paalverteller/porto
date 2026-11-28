# AGENTS.md

Instructions for AI coding agents (and humans) working on Porto.
Read this file first, then `HANDOFF.md` for the current state.

## What this repo is

Porto is an offline document viewer for Android. No `INTERNET` permission, no ads,
no accounts. The product spec is `docs/SPEC.md`; architectural decisions are in
`android/docs/DECISIONS.md`.

| Path | What it is |
|---|---|
| `android/` | The app. This is the product. All Gradle commands run from here. |
| `android/core/*` | `model` (pure JVM, tested), `io-api`, `data` (Room), `designsystem` (theme, fonts) |
| `android/engine/*` | `api`, `code` (text), `pdf`, `richtext` (EPUB/FB2/Markdown blocks) |
| `android/app` | Compose shell, Hilt wiring, manifest |
| `web-preview/` | Browser prototype of the same UI. Design reference only. Not built in CI, not maintained. |
| `.github/workflows/` | `debug.yml` (every push/PR), `release.yml` (tags `v*`, signed) |

## Commands (from `android/`)

```bash
./gradlew :core:model:test          # unit tests (pure JVM)
./gradlew :app:assembleDebug        # debug APK
./gradlew lint detekt               # static checks
./gradlew assembleRelease           # release APK (signed only if signing is configured)
bash scripts/ui-literals.sh         # no Color(0x..) / .sp outside designsystem
bash scripts/cjk-check.sh           # no CJK characters
bash scripts/check-deps.sh          # dependency denylist (needs Android SDK)
bash scripts/check-permissions.sh app/build/outputs/apk/release/*.apk
```

## Hard rules

1. **No network.** Never add `INTERNET`, an HTTP client, Firebase, Play Services,
   WorkManager, analytics, crash SDKs, billing or ML Kit. `check-permissions.sh` and
   `check-deps.sh` enforce this in CI.
2. **No UI literals outside `core:designsystem`.** Colors and text sizes live there.
   User-visible strings live in `strings.xml` (Russian default, `values-en` for English);
   add every new string to both.
3. **No CJK characters** anywhere in the repo.
4. **Never hard-code the application id.** Use `BuildConfig.APPLICATION_ID` or
   `${applicationId}`. It is set in one place: `porto.applicationId` in `android/gradle.properties`.
5. **Inject dispatchers** (`@IoDispatcher`). No `Dispatchers.IO` inline. Do not wrap code that
   can throw `CancellationException` in `runCatching`; use try/catch and rethrow it.
6. **Scope lock.** Build what `docs/SPEC.md` asks for. No dead code, no placeholder enums, no
   unused strings.
7. **Signing material never enters git.** Keystores, `keystore.properties`, base64 dumps and
   passwords are ignored by `.gitignore`. If one is ever committed, treat the key as compromised.
8. **Line endings are LF** (`.gitattributes`). `gradlew` and `scripts/*.sh` must stay executable.

## Working rules

- **Honesty over speed.** Never state that a build, test or lint run passed unless you have the
  output. Say "not run" or "UNVERIFIED" instead. GitHub Actions is the source of truth when the
  Android SDK is not available locally.
- Do not `git push` unless the owner asked for it in that message.
- Prefer small commits using conventional messages (`fix:`, `feat:`, `chore:`, `docs:`).
- When you change behaviour, update `CHANGELOG.md` (Unreleased) and, if the state of the
  project changed, `HANDOFF.md`.
- When docs and code disagree, say so in `HANDOFF.md` rather than silently picking one.

## Definition of done

A change is done when: unit tests pass, `lint` and `detekt` are clean, the three gate scripts
pass, the debug workflow is green, and `CHANGELOG.md` is updated.
