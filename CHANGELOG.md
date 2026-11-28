# Changelog

All notable changes to Porto are recorded here.
Format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/);
versions follow [Semantic Versioning](https://semver.org/) with a `-beta` suffix until 1.0.

## [Unreleased]

### Added
- Signing helpers: `make-keystore.sh` (prompts, writes helper files outside the repo),
  `upload-signing-secrets.sh`, `signing-doctor.sh`, and `docs/SIGNING.md`.
- Release run summary shows the package name and certificate SHA-256.
- Release workflow: pushing a tag `v*` builds, checks and signs the release APK and
  publishes it as a GitHub Release with a SHA-256 file.
- Optional signing configuration (`keystore.properties` locally, repository secrets in CI).
  Without it the release stays unsigned and the build still succeeds.
- `android/scripts/make-keystore.sh` to create the upload keystore.
- Debug builds install next to release builds (`.debug` id suffix, `-debug` version suffix).
- Interim viewer for text-like files (md, html, xml, txt, json, csv, log and similar),
  with a file picker and "open with" support. Other formats can be handed to another app.
- Root `README.md`, `AGENTS.md`, `HANDOFF.md`, `CHANGELOG.md`.
- `.gitignore` (including signing material) and `.gitattributes` (LF line endings).

### Changed
- Version code comes from the CI run number; version name comes from the tag.
- The home screen scrolls and keeps a readable width on wide screens; the window follows the
  system dark theme from the first frame.
- The browser prototype moved to `web-preview/`. The product spec moved to `docs/SPEC.md`.

### Fixed
- CI: the Android SDK now comes from the runner (the `setup-android` action failed on package `tools`).
- CI: the dependency gate prints the offending coordinates and who pulls them in, and honours
  `config/deps-allowlist.txt`.
- Docs: PDF library version is `1.0.0-beta01`; removed a Paging claim that matched no dependency.
- `app` did not declare a Room dependency, so `AppModule` could not compile.
- Duplicate window insets on the placeholder screen.

### Removed
- Grok Build scaffolding: `.grok/`, `.vercel/`, `startup.sh`, `vercel.json`, `artifacts/`,
  `migrations/`, `screenshots/`, and the old `build.yml` workflow (merged into `debug.yml`).

## [0.9.0-beta] - 2026-11-27

### Added
- Initial multi-module project: model, io-api, data, designsystem, text/PDF/rich-text engines,
  Compose shell, permission and dependency gates, store listing drafts (RU, EN).
