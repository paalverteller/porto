<div align="center">

# Porto

### Your documents. Beautifully simple.

**Open immediately. Read comfortably. Keep what matters.**

An independent, offline-first document reader for Android.

<br>

[![Android debug](https://github.com/paalverteller/porto/actions/workflows/debug.yml/badge.svg?branch=main)](https://github.com/paalverteller/porto/actions/workflows/debug.yml)
![Version](https://img.shields.io/badge/version-0.9.0--beta-5264D9?style=flat-square)
![Platform](https://img.shields.io/badge/platform-Android-34A853?style=flat-square&logo=android&logoColor=white)
![Android](https://img.shields.io/badge/Android-11%2B-263553?style=flat-square)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack-Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Offline](https://img.shields.io/badge/reading-offline-16785F?style=flat-square)
![Status](https://img.shields.io/badge/status-development%20beta-B86A00?style=flat-square)

<br>

[Overview](#overview) &nbsp;&middot;&nbsp;
[Formats](#document-support) &nbsp;&middot;&nbsp;
[Design](#design-philosophy) &nbsp;&middot;&nbsp;
[Engineering](#engineering) &nbsp;&middot;&nbsp;
[Documentation](docs/INDEX.md)

</div>

---

> [!IMPORTANT]
> Porto is a development beta. Broad distribution is on hold pending
> document-retention acceptance and release-quality verification.
> Keep independent backups of important documents and signed exports.

## Overview

Porto is built around one everyday moment: someone sends you a
document, and you want to read it.

Without creating an account. Without uploading it to a service.
Without learning a complicated workspace.

Just open the document and start reading.

| | |
|:---|:---|
| **Simple by design** | A focused reader rather than a complex office suite. |
| **Offline first** | Document reading is designed to work without an online service. |
| **Content before chrome** | Controls should support reading without competing with it. |
| **Respect for ownership** | User-created documents must not be treated as disposable cache. |
| **Independent engineering** | A native Android project with explicit quality and privacy gates. |

## Document support

The table describes the current reader direction and implementation
boundaries. It is not a compatibility certification.

| Format | Current experience |
|:---|:---|
| TXT, LOG | Plain-text preview |
| JSON, XML | Source-text preview |
| CSV, TSV | Source-text preview, not spreadsheet rendering |
| PDF | Page rendering and existing signing workflow |
| DOCX, ODT | Interim structured-document reader |
| EPUB | Interim text-oriented publication reader |
| Markdown | Source-text preview |
| HTML, XHTML | Source text, not a browser |
| FB2 | Rich-reader engine work; not advertised as active viewer support |

Large documents, encrypted documents, malformed files, complex
layouts and advanced typography have additional limitations.

Unsupported content must not be presented as successfully rendered.

See the [reader capability matrix](docs/reader/capabilities.md)
for the implementation-level details.

> [!NOTE]
> The existing PDF signing workflow places a visual signature.
> It is not a certificate-based digital-signature service.

## Design philosophy

Porto should feel quiet, considered and immediately understandable.

- Generous spacing and a clear reading hierarchy.
- Carefully selected typography with comfortable line lengths.
- Subtle tonal surfaces rather than unnecessary decoration.
- Purposeful motion with reduced-motion support.
- Accessible controls and meaningful navigation.
- A consistent experience in light and dark environments.

### Premium reader direction

An interactive, self-contained visual concept is available for review.

[Explore the design specification](docs/design/045-premium-reader.md)
&middot;
[Download the interactive preview](docs/design/045-premium-reader.html)

The concept is intentionally separate from the production application.
It is not a screenshot or a representation of shipped functionality.

## Privacy and document ownership

Porto is designed for local document processing.

- No account is required for reading.
- No network service is required for document rendering.
- The production application must not request Internet access.
- Incoming document access is restricted to supported content sources.
- User-created exports must be protected from automatic maintenance.

The current interim reader can create public copies in
`Documents/Porto-files`. These copies are distinct from private
temporary working files.

The final managed-snapshot architecture is not yet active in the
production reader.

## Engineering

Porto is a modular native Android project.

| Area | Technology |
|:---|:---|
| Language | Kotlin |
| Interface | Jetpack Compose |
| Dependency injection | Hilt |
| Concurrency | Kotlin Coroutines and Flow |
| Persistence foundation | Room and DataStore |
| Document processing | Modular document engines |
| Build system | Gradle |
| Automation | Manually triggered GitHub Actions |

The repository currently contains both an active interim reader and
a developing modular document-processing architecture. Convergence
is a deliberate engineering priority.

### Repository structure

```text
porto/
|-- android/
|   |-- app/                  Android application
|   |-- core/                 Shared models, data and design systems
|   |-- engine/               Document-processing engines
|   `-- scripts/              Quality and security checks
|-- docs/
|   |-- audits/               Engineering assessments
|   |-- design/               Visual direction and review artifacts
|   |-- reader/               Capabilities and verification
|   `-- sprints/              Prioritized engineering work
|-- tools/                    Development utilities and fixtures
|-- web-preview/              Existing preview workspace
|-- AGENTS.md                 Engineering instructions
|-- CHANGELOG.md              Change history
`-- HANDOFF.md                Engineering continuity
```

### Build and verification

The project uses manually triggered GitHub Actions workflows.

1. Open [GitHub Actions](https://github.com/paalverteller/porto/actions).
2. Select **Android debug**.
3. Choose **Run workflow** on `main`.
4. Verify the exact revision, build results and quality gates.
5. Inspect generated artifacts before device testing.

A successful APK build alone does not establish release readiness.

See [quality and acceptance](docs/QUALITY.md).

## Product roadmap

| Priority | Objective |
|:---:|:---|
| 01 | Document safety and trustworthy storage |
| 02 | Fast opening and bounded resource use |
| 03 | Content-aware document routing |
| 04 | Reliable reading position and history |
| 05 | Premium reading and navigation experience |
| 06 | Richer document rendering |
| 07 | Accessibility, device coverage and release readiness |

[Explore the engineering roadmap](docs/ROADMAP.md)

## Documentation

| Document | Purpose |
|:---|:---|
| [Documentation index](docs/INDEX.md) | Start here |
| [Project status](docs/PROJECT_STATUS.md) | Current implementation and limitations |
| [Product specification](docs/SPEC.md) | Normative requirements |
| [Engineering audit](docs/audits/042-product-engineering-audit.md) | Findings and priorities |
| [Reader foundation sprint](docs/sprints/01-reader-foundation-and-trust.md) | Current engineering sprint |
| [Capabilities](docs/reader/capabilities.md) | Format and reader boundaries |
| [Verification](docs/reader/verification.md) | Fixtures and measurement protocol |
| [Design direction](docs/design/045-premium-reader.md) | Premium interface proposal |
| [Interactive concept](docs/design/045-premium-reader.html) | Offline visual preview |
| [Quality](docs/QUALITY.md) | Acceptance requirements |
| [Maintenance](docs/MAINTENANCE.md) | Repository maintenance and recovery |
| [Changelog](CHANGELOG.md) | Project history |
| [Engineering handoff](HANDOFF.md) | Next-session context |

## Contributing

Read the [contribution guide](CONTRIBUTING.md) and
[engineering instructions](AGENTS.md) before making changes.

Changes must preserve offline operation, document ownership,
security boundaries and existing quality gates.

---

<div align="center">

**Porto**

*Less between you and your documents.*

[Project](https://github.com/paalverteller/porto)
&nbsp;&middot;&nbsp;
[Actions](https://github.com/paalverteller/porto/actions)
&nbsp;&middot;&nbsp;
[Issues](https://github.com/paalverteller/porto/issues)

</div>


---

## License

Third-party notices: [`android/THIRD_PARTY_NOTICES.md`](android/THIRD_PARTY_NOTICES.md).
The project's own license has not been chosen yet.
