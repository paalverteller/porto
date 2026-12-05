# AGENTS.md

Rules for AI coding agents (and humans) working on Porto. Read this first, then `HANDOFF.md` for the
current state. Project instructions for the Claude Project live in `docs/PROJECT_INSTRUCTIONS.md`.

## What this repo is

Porto is an offline document viewer for Android: no `INTERNET` permission, no ads, no accounts.
Product spec: `docs/SPEC.md`. Decisions: `android/docs/DECISIONS.md`.

| Path | What it is |
|---|---|
| `android/` | The app (Gradle project). All Gradle commands run from here. |
| `android/core/*` | `model` (pure JVM, tested), `io-api`, `data` (Room), `designsystem` (theme, fonts) |
| `android/engine/*` | `api`, `code` (text), `pdf`, `richtext` (EPUB/FB2/Markdown blocks) |
| `android/app` | Compose shell, Hilt wiring, manifest, interim viewer |
| `web-preview/` | Browser prototype of the same UI. Design reference only. Not built in CI. |
| `.github/workflows/` | `debug.yml` and `release.yml`. **Both run only when started by hand.** |
| `.github/actions/setup-android` | Composite action (JDK, SDK, Gradle) shared by both workflows |
| `docs/` | `SPEC.md`, `SIGNING.md`, `PROJECT_INSTRUCTIONS.md` |

## Environment

- The owner works **only in GitHub Codespaces** (Linux, bash). Never give PowerShell or Windows commands.
  Use `python3`, not `python`.
- The agent's own sandbox has **no Android SDK and no access to Google Maven**, so the agent cannot compile,
  run Gradle, or run Actions. Verification comes from the owner running things and pasting logs.
- The agent cannot push to the repo. The owner runs the delivered scripts.

## Commands (reference, from `android/`)

```bash
bash scripts/setup-android-sdk.sh   # once per Codespace: SDK platform 37.1, build-tools 36.0.0
./gradlew :core:model:test          # unit tests (pure JVM)
./gradlew :app:assembleDebug        # debug APK
./gradlew lint detekt               # static checks
bash scripts/ui-literals.sh         # no Color(0x..) / .sp outside designsystem
bash scripts/cjk-check.sh           # no CJK characters
bash scripts/check-deps.sh          # dependency denylist (prints offenders and who pulls them in)
```

The owner builds only through `debug.yml`, so these commands are for reference. Ask for the run summary or the
failing step, not for local Gradle output.

## Patch workflow (how changes are delivered)

All changes from the agent arrive as numbered Python scripts, `porto_patch_N.py`. The next number is in `HANDOFF.md`.

1. **Delivery.** The agent attaches the script as a file. The owner saves it in the repo root (Codespaces).
2. **Run.** `python3 porto_patch_N.py --dry-run` to preview, then `python3 porto_patch_N.py`.
3. **Scripts from patch 6 on** apply the change, run checks, commit, push, and delete themselves (and older
   `porto_patch_*.py`) only if everything succeeded. On any failure the script stays, nothing is pushed, and it
   prints what failed. Flags: `--dry-run`, `--build` (also run Gradle), `--no-push`, `--keep`, `--message "..."`.
4. **Rules for writing a patch script:**
   - Python standard library only, ASCII-only source (use escapes for anything else), LF line endings.
   - Idempotent: writes a file only when its content differs (`[ same ]` otherwise); running twice is harmless.
   - Never overwrite a file the owner has edited by hand without a marker check; print `WARN` and skip.
   - New shell scripts are marked executable with `git update-index --chmod=+x`.
   - Support `--dry-run`. Exit non-zero on failure. Print one line per action.
   - One concern per patch. Large work is split into small sequential patches (the owner prefers small parts).
   - Commit only the files the patch changed (`git commit -- <paths>`), never `git add -A`.
   - A patch that needs an earlier one checks for it and stops with a clear message.
   - With `--no-push` or `--keep` the script stays; otherwise it deletes itself and older patch scripts after the push.
   - Do not commit the scripts: `.gitignore` excludes `porto_patch_*.py`. History lives in git and `CHANGELOG.md`.
5. **After each patch** the agent updates `CHANGELOG.md`, and `HANDOFF.md` when the state changed.

## Evidence rules

- Read the actual error before changing anything. If a pasted log is cut off, ask for the whole failing step.
- Never guess a library, SDK or tool version. Check developer.android.com, Maven or the release notes.
- GitHub Actions are pinned to a verified major tag (`@v6`), never `@main` or `@latest`. Read the action's own releases
  page, including its license terms, and note the check date in `HANDOFF.md`.
- Never claim a build, test or lint passed without output. Say "not run" or "UNVERIFIED".
- When docs and code disagree, record it in `HANDOFF.md`; do not silently pick one.

## Packing the repo for the agent (Repomix)

`bash tools/pack.sh` (or `bash tools/pack.sh web`) from anywhere; it switches to the repo root and writes
`repomix-output.xml`, which is git-ignored. Never run `npx repomix` from `~`: the Android SDK is in
`~/android-sdk` and would be packed. Config: `repomix.config.json`, `repomix.web.json`.

## Hard rules for the code

1. **No network.** Never add `INTERNET`, an HTTP client, Firebase, Play Services, WorkManager, analytics, crash
   SDKs, billing or ML Kit. `check-permissions.sh` and `check-deps.sh` enforce this.
2. **No UI literals outside `core:designsystem`.** Colors and text sizes live there. User-visible strings live in
   `strings.xml` (Russian default, `values-en` English); add every new string to both.
3. **No CJK characters** anywhere in the repo.
4. **Never hard-code the application id.** Use `BuildConfig.APPLICATION_ID` or `${applicationId}`. It is set in one
   place: `porto.applicationId` in `android/gradle.properties`.
5. **Inject dispatchers** (`@IoDispatcher`); no inline `Dispatchers.IO`. Do not wrap code that can throw
   `CancellationException` in `runCatching`; use try/catch and rethrow it.
6. **Scope lock.** Build what `docs/SPEC.md` asks for. No dead code, no placeholder enums, no unused strings.
7. **Signing material never enters git.** Keystores, `keystore.properties`, base64 dumps and passwords are ignored.
   If one is ever committed, treat the key as compromised.
8. **LF line endings** (`.gitattributes`). `gradlew` and `scripts/*.sh` stay executable.
9. **compileSdk is 37.1** (Compose 1.13 requires it). Set through `porto.compileSdk` and `porto.compileSdkMinor`.
10. **File names follow the type.** A Kotlin file whose only top-level class, interface or object is `X` is named `X.kt`
    (detekt `MatchingDeclarationName`, seen in debug run #15). Put a type that sits next to helper functions in its own file.

## Definition of done

Unit tests pass, `lint` and `detekt` are clean, the gate scripts pass, a manually started `debug.yml` run is green,
and `CHANGELOG.md` is updated.
