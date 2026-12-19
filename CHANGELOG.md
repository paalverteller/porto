# Changelog

All notable changes to Porto are recorded here. Format: [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).
Versions follow [Semantic Versioning](https://semver.org/) with a `-beta` suffix until 1.0.

<!-- porto-patch: 46 -->

## Patch 46 - Reader quality gate repair

- Extracted PDF target-page drawing into drawSignedPage.
- Extracted bounded snapshot hashing into digestSnapshotContent.
- Preserved resource cleanup and exception handling.
- No Detekt suppressions or quality gate changes.

Previous revision af9685f: APK assembled successfully; 99 JVM tests
passed with zero failures, errors or skipped tests. The combined
lint and Detekt job failed on two NestedBlockDepth findings.

Patch 46 CI results are UNVERIFIED.
Device retention acceptance and production visual approval remain pending.
Broad distribution remains on hold.

<!-- porto-patch: 45 -->

## Patch 45 - Product presentation and engineering continuity

### Added

- Premium reader visual proposal with an interactive offline preview.
- Light, warm and dark appearance studies.
- Project implementation and verification status.
- Centralized documentation catalog.
- Quality, device acceptance and release-readiness criteria.
- Product and engineering roadmap.
- Repository maintenance and recovery guidance.

### Changed

- Refreshed the GitHub landing page with project badges, product
  positioning, format boundaries and engineering navigation.
- Connected reader documentation to current verification requirements.
- Updated engineering handoff and next-session priorities.

### Preserved

- Production application source and runtime behavior.
- Application permissions and dependency declarations.
- Existing database schema and security checks.
- Historical engineering records and normative specification.
- Document-retention distribution hold.

The visual study is a review artifact, not a shipped Android redesign.

## [Unreleased]

### Added
- Engineering audit and Sprint 01 plan (patch 42): document-retention
  risks, provider validation, session ownership, snapshot integrity,
  large-file performance, format compatibility and premium reader UX.
  Documentation only; no runtime fixes are claimed.
- `tools/release.sh`: shows the latest release tag, proposes the next version (patch, minor, major, beta, rc, stable),
  checks it against every existing tag and starts the manual release workflow with `gh` (`--dry-run` builds without
  publishing). It refuses a dirty tree and a `main` that is not pushed. Tags are still created only by the workflow.
- EPUB books open inside Porto: the chapters of the reading order as text (headings, paragraphs, bold and italic,
  lists, tables as plain cells). No images, cover, table of contents or styles yet; DRM-protected books show nothing.
  Before, EPUB files were handed to another app.
- Home screen: a "My Files" button (above "Open file") opens the folder `Documents/Porto-files` in the phone's file
  manager, where every opened file and every signed copy is kept. If no file manager can show a folder, the system
  file picker opens inside that folder instead. The label is translated (RU and EN).
- PDF signing: a pen button in the PDF top bar shows the saved signature as a transparent overlay; drag it onto a page, pinch
  to resize, tap the check mark, then answer "Save the signed file?". Yes writes `<name>-signed.pdf` into
  `Documents/Porto-files` and opens it. The copy is built from page images (no text layer); the original is untouched. With
  no saved signature the button offers to create one.
- Settings > Signature: draw a signature with a finger on a white pad; it is saved as a transparent PNG in the app-private
  storage (`filesDir/signature.png`) and can be changed or deleted. It is a picture of a signature, not a digital signature.
- Settings > Storage > Clean up: removes expired managed reader work files only. Public documents are preserved.
- Color scheme Porto Rooftops (terracotta page background `#E2A58B`, dark brown text, brick-red accent). The contrast of
  every pair is checked by `SchemeContrastTest`.
- Porto-files: every opened file is copied into the app-private folder `Porto-files` (`PortoFiles.kt`, up to 100 MB per
  file). The history entry points at the copy. Published copies are preserved when entries leave the history.
- Settings screen (button above Open file): theme from a dropdown (device, light, dark) and color scheme (page
  background of the light theme: White Sail `#FFFFFF`, Quiet Harbor `#8CB2F2`, Dockside Sunset `#FFDECC`). Every scheme
  sets its own text, card and outline colors; `SchemeContrastTest` checks the contrast. New design-system control
  `PortoSelect` (pill button plus card-shaped menu, no dialog).
- The status and navigation bar icons follow the chosen theme.
- `android/scripts/apk-doctor.sh`: a table in every debug and release run summary with the facts Android and Google
  check (application id, version, minSdk/targetSdk, debuggable, signature schemes, signer and its SHA-256, 16 KB
  alignment, permissions), and warnings for a placeholder application id.
- `android/scripts/make-debug-keystore.sh` and the optional secret `PORTO_DEBUG_KEYSTORE_B64`: debug APKs get one
  stable signing key, so a new debug build installs over the old one. Not the release key.
- `android/scripts/release-version.sh` (version check, version code, placeholder check) and
  `android/scripts/release-notes.sh` (CHANGELOG section plus commits grouped by type, with a compare link).
- Release workflow: `dry_run` input (builds and checks, publishes nothing), only from the default branch, build
  provenance attestation for public repositories (`gh attestation verify`), notes from CHANGELOG and commits.
- `.github/actions/setup-android`: one composite action for JDK, SDK and Gradle, used by both workflows.
- New app icon: an orange folder with a document, drawn as vectors for Android's adaptive icon (foreground,
  cream background color, and a monochrome layer for themed icons on Android 13+). The artwork stays inside the
  66 dp safe zone. `android/docs/store/icon-512.png` is the 512 x 512 icon for the Google Play listing.
- Share button on the right of the viewer's top bar (hides and fades with the bar). It opens Android's own share
  sheet with a copy of the opened file under its real name; Porto is left out of the list. The copy lives in the
  app cache (`cache/shared/`, separate bounded workspaces for each share). No new permission.
- "Set as default" button (home screen, above "Open file"): a guided path through Android's own "open with / Always"
  window for PDF, DOCX, ODT, TXT and Markdown, with a shortcut to the settings of the app that currently holds the default.
- Home screen shows the last 10 opened files (name and time); one tap opens a file again, "Clear" empties the list.
  Stored on the device only (address, name, time). Files that cannot be opened any more are removed from the list.
- DOCX and ODT files open inside Porto (headings, paragraphs, bold/italic, bullets, tables as plain cells; no images).
  Works for Google Docs files downloaded as .docx or .odt. Old .doc and Google .gdoc link files are not supported.
- PDF files open inside Porto (platform `PdfRenderer`): pages rendered on demand, zoom 1x / 1.5x / 2x, page counter.
  Password-protected PDFs show a message. Interim viewer: no text selection or search yet.
- `android/scripts/ci-summary.sh`: the debug workflow now writes Kotlin `e:` lines, KSP lines, `Caused by`,
  detekt and lint findings into the run summary, keeps the full Gradle log as an artifact on failure and
  runs the APK build with `--continue` so every failing module is reported.
- `tools/pack.sh`, `repomix.config.json`, `repomix.web.json`; `repomix-output.*` is git-ignored.
- Debug workflow writes the lint/detekt failure text to the run summary.
- Release workflow (manual): enter a version, get the tag `v<version>`, a GitHub Release with the signed APK,
  its SHA-256, the package name and the signing certificate fingerprint. Versions with a `-` are marked pre-release.
- Optional signing configuration (`android/keystore.properties` locally, repository secrets in CI). Without it the
  release APK is built unsigned and the build still succeeds.
- Signing helpers: `make-keystore.sh`, `upload-signing-secrets.sh`, `signing-doctor.sh`, `docs/SIGNING.md`.
- Dependency gate prints offending coordinates and who pulls them in; `config/deps-allowlist.txt` for deliberate exceptions.
- Debug builds install next to release builds (`.debug` id suffix, `-debug` version suffix).
- Interim viewer for text-like files (md, html, xml, txt, json, csv, log and similar) with a file picker and
  "open with" support; other formats are handed to another app.
- `README.md`, `AGENTS.md` (including the patch workflow), `HANDOFF.md`, `CHANGELOG.md`,
  `docs/PROJECT_INSTRUCTIONS.md`, root `.gitignore` and `.gitattributes`.

### Changed
- Reader verification: add synthetic fixtures, JVM and Room instrumentation tests, debug APK permission enforcement and manual CI test totals.
- Clarify active format support. Markdown and HTML display source text; FB2 requires another application pending reader integration.
- Workflows simplified, nothing dropped from the checks: `debug.yml` has no `run_checks` input (the checks job always runs),
  no separate application-id step (`apk-doctor` already reports a placeholder id) and no commit id in the artifact name;
  `release.yml` checks the version once instead of twice.
- Release workflow: the `version` field may be empty; the next version is then chosen from the highest `v*` tag by the
  new `bump` input (default `patch`: 0.9.1-beta -> 0.9.2-beta; also minor, major, beta, rc, stable). An exact version still
  works. New `release-version.sh next [bump]`; `tools/release.sh` uses it.
- Workflows: `checkout@v7`, `setup-java@v6`, `upload-artifact@v7` (`setup-gradle@v6` with the `basic` cache and
  `attest-build-provenance@v4` stay). `release.yml` is stated to be independent of `debug.yml`; the patch checks that it has no
  `needs`, `workflow_run` or debug build.
- Porto-files is now the public folder `Documents/Porto-files` (MediaStore, no permission) instead of app-private
  storage, so the copies are visible in file managers. Other apps with storage access can read it.
- Set-as-default flow is a full page in the design-system style (cards, pill buttons, status titles) reached from
  Settings, instead of a pop-up dialog.
- Home screen: the Default button moved into Settings; a Settings button sits above Open file. The dark theme is now
  Midnight Indigo (`#0B0D17`) with matching surfaces and text colors.
- Documentation refreshed: README (formats, features, install and Play Protect notes, workflows), `android/README.md`,
  `docs/SIGNING.md` (debug key, versions, developer verification), `AGENTS.md`, `docs/PROJECT_INSTRUCTIONS.md`, store drafts
  (DOCX/ODT, share, icon, data safety note on the share button).
- Look and feel: pill buttons with a press and hover response (transform only, 120 ms, off when system animations are off)
  and a focus ring; a 16 dp smooth-corner grouped container with hairline dividers for the recent files; a hairline
  under the viewer header and around the PDF controls; Inter for every text role; design tokens in `core:designsystem`.
- Palette: added `outlineVariant` (the table borders used the Material default).
- Home screen: the "Open file" button sits at the bottom of the screen.
- Viewer: the top bar hides when scrolling down and returns when scrolling up.
- Root leftovers of the web prototype tidied: `package-lock.json` moved to `web-preview/`, generated `.tanstack/` removed and ignored.
- Both workflows (`debug.yml`, `release.yml`) run only when started manually.
- `compileSdk` is 37.1 (new property `porto.compileSdkMinor`), required by Compose 1.13 / BOM 2026.11.01.
- The Android SDK comes from the runner and `sdkmanager`; the `setup-android` action is no longer used.
- Release version code is derived from the version: MAJOR*1000000 + MINOR*10000 + PATCH*100 + stage (stable 99,
  alpha.N = N, beta.N = 30+N, rc.N = 60+N). The same version always gives the same code; the workflow refuses a
  version whose code is not higher than every earlier `v*` tag. Accepted versions: `1.2.3`, `1.2.3-alpha|beta|rc[.N]`.
- Workflows: runner pinned to `ubuntu-24.04`; actions `checkout@v6`, `setup-java@v5`, `setup-gradle@v6` (open-source
  `basic` cache provider), `upload-artifact@v6`; `persist-credentials: false`; `bash` with `pipefail` as the default
  shell; the Gradle cache is read-only for releases and for branches other than `main`; release artifacts are kept 30 days.
- The placeholder application id check also catches `*.yourname.*` (before, only `com.example.*`).
- The home screen scrolls and keeps a readable width on wide screens; the window follows the system dark theme.
- The browser prototype moved to `web-preview/`; the product spec moved to `docs/SPEC.md`.
- Docs: `AGENTS.md` no longer says to iterate locally (the owner builds only in Actions) and gains the file-name rule and
  the patch runner rules; `DECISIONS.md` and `BUILD_REPORT.md` no longer name `com.example.viewer` as the application id.

### Fixed
- Reader foundation (patch 44): transactional Room snapshot merges, reference-aware private cleanup, targeted position updates and missing-file recovery.
- Bound stream reads, private snapshot writes and sharing. Preserve cancellation and detect insufficient storage during private snapshot creation.
- Improve content-based PDF, text and archive routing, Windows-1251 decoding, CRLF handling and binary spreadsheet rejection.
- Limit PDF bitmap allocations and archive expansion; release signing resources on failure and check cancellation between pages.
- Reader safety (patch 43): preserve published documents during history removal, eviction, failed reopening and cleanup. Existing signed and legacy copies are preserved.
- Validate incoming document authorities before provider access and handle unavailable metadata safely.
- Isolate PDF, Office, signing and sharing workspaces. Count only successfully deleted temporary files.
- EPUB reader: the manifest condition was split into a helper so that detekt (`ComplexCondition`) passes again.
- Signature pad: the app crashed with "List is empty" on the first finger movement (the stroke was read back
  before the screen had been redrawn). The stroke in progress is now kept inside the gesture handler.
- Recent files: an entry could stop opening after a restart when another app had handed the file over for a single
  use (no persistable permission). The history now holds a private copy. **UNVERIFIED on a device.**
- detekt `MatchingDeclarationName` (debug run #15): `ShareEvent` moved from `ShareFile.kt` to its own file
  `ShareEvent.kt`. It was the only finding.
- Viewer: text files (txt, md, html, xml, json, csv, log and similar) can be selected and copied: long press, drag
  the handles, Copy. PDF pages are images and stay unselectable until the PDF engine is wired.
- Viewer: the title bar fades out while it hides and an opaque strip covers the status bar, so the title no longer
  rides up into the clock and icons. Cause not reproduced; UNVERIFIED on a device.
- Manifest: DOCX and ODT were missing from the VIEW and SEND filters, so Android never offered Porto for them.
- detekt: seven findings in code generated before the first compile are excluded per file and rule
  (`config/detekt.yml`, marked "Debt"); all rules stay active for new code.
- `:core:data`: `DocumentRepository` did not import `SpoolDirs` (KSP: "could not be resolved").
- `:engine:code`: `android.icu.text.CharsetDetector` is not in the SDK; charset guess is now JDK-only
  (strict UTF-8, else windows-1251).
- `:engine:pdf`, `:engine:richtext`: removed the Compose compiler plugin and `buildFeatures.compose` (no Compose code,
  no Compose runtime: "IncompatibleComposeRuntimeVersionException").
- `ci-summary.sh`: shows detekt 1.23 findings.
- `values-en/strings.xml`: apostrophes were written as `&#x27;` (AAPT2: "Can not extract resource") and a stray
  literal `\n` sat before `</resources>`; apostrophes are now escaped as `\'`.
- `config/detekt.yml`: removed the `formatting` block (detekt-formatting is not applied, detekt refused the config).
- `:core:io-api`: added `javax.inject` (catalog entry `javax-inject`, `api`) for `@Qualifier`; removed an unused
  `CoroutineDispatcher` import that did not resolve.
- Stray `\1` lines in `HANDOFF.md` and `docs/PROJECT_INSTRUCTIONS.md` (left by earlier patch scripts) restored.
- Dependency gate: `tink` matched `builtInKotlin` in a Gradle warning (false positive). It now checks only
  dependency-tree lines and fails if it finds none.
- `app` did not declare Room, so `AppModule` could not compile.
- CI failed installing SDK package `platforms;android-37` (the package is named `android-37.0`; 37.1 is needed anyway).
- `setup-android-sdk.sh` (Codespaces) installed the wrong platform.
- Docs: PDF library is `androidx.pdf 1.0.0-beta01`; removed a Paging claim that matched no dependency.
- Duplicate window insets on the placeholder screen.

### Removed
- PDF viewer: the Larger / Smaller zoom buttons (patch 25). The page counter stays.
- Grok Build scaffolding: `.grok/`, `.vercel/`, `startup.sh`, `vercel.json`, `artifacts/`, `migrations/`,
  `screenshots/`, and the old `build.yml` workflow.

## [0.9.0-beta] - 2026-11-27

### Added
- "Set as default" button (home screen, above "Open file"): a guided path through Android's own "open with / Always"
  window for PDF, DOCX, ODT, TXT and Markdown, with a shortcut to the settings of the app that currently holds the default.
- Home screen shows the last 10 opened files (name and time); one tap opens a file again, "Clear" empties the list.
  Stored on the device only (address, name, time). Files that cannot be opened any more are removed from the list.
- DOCX and ODT files open inside Porto (headings, paragraphs, bold/italic, bullets, tables as plain cells; no images).
  Works for Google Docs files downloaded as .docx or .odt. Old .doc and Google .gdoc link files are not supported.
- PDF files open inside Porto (platform `PdfRenderer`): pages rendered on demand, zoom 1x / 1.5x / 2x, page counter.
  Password-protected PDFs show a message. Interim viewer: no text selection or search yet.
- `android/scripts/ci-summary.sh`: the debug workflow now writes Kotlin `e:` lines, KSP lines, `Caused by`,
  detekt and lint findings into the run summary, keeps the full Gradle log as an artifact on failure and
  runs the APK build with `--continue` so every failing module is reported.
- Initial multi-module project: model, io-api, data, designsystem, text/PDF/rich-text engines, Compose shell,
  permission and dependency gates, store listing drafts (RU, EN).
