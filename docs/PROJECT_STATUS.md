# Project status

> **Engineering baseline:** Patch 45
>
> **Version:** `0.9.0-beta`
>
> **Distribution:** HOLD
>
> **Production design approval:** Pending

## Executive summary

Porto is an independent, offline-first Android document reader.

The application currently combines an active interim reader with a
developing modular document-processing architecture. They are not yet
a single production architecture.

The immediate objective is to establish document safety, predictable
resource consumption and measurable performance before expanding
the production feature set.

## Engineering history

| Patch | Engineering milestone | Evidence |
|:---:|:---|:---|
| 42 | Product audit and reader-foundation sprint | Committed |
| 43 | Export protection, intake validation and session isolation | Committed and pushed |
| 44 | Snapshot transactions, bounded I/O and reader safeguards | Committed and pushed |
| 45 | Product presentation, design proposal and engineering documentation | This revision |

### Last confirmed engineering baseline

`5beaf4a53cba8bfdd6388c249e2789fe0df1b7ed`

## Verification status

| Verification | Available evidence |
|:---|:---|
| Patch 43 Android debug | Owner reported workflow 22 green |
| Patch 43 exact workflow revision | Not independently established |
| Patch 44 repository checks | Successful owner-supplied execution output |
| Patch 44 synthetic fixtures | 17 deterministic fixtures reported |
| Patch 44 JVM tests | 49 prepared; execution UNVERIFIED |
| Patch 44 instrumentation tests | 19 prepared; execution UNVERIFIED |
| Patch 44 Android compilation | UNVERIFIED |
| Patch 45 Android workflow | UNVERIFIED |
| Physical-device retention acceptance | UNVERIFIED |
| Accessibility acceptance | UNVERIFIED |
| Performance measurements | UNVERIFIED |
| Production visual approval | PENDING |

> [!IMPORTANT]
> A prepared test is not a passed test. A compiled instrumentation
> APK is not an executed instrumentation suite.

## Active reader

The current application includes:

- Incoming document handling.
- Recent-document metadata.
- Plain-text and source-text previews.
- PDF rendering and visual signature export.
- Interim DOCX, ODT and EPUB reading.
- Public document-copy handling.
- Reader workspace and sharing helpers.

Patch 44 modifies active routing and resource protections.
Android compilation and runtime validation must establish correctness.

## Developing architecture

The repository contains foundations for:

- Transactional Room document storage.
- Managed private snapshots.
- Bounded spool handling.
- Content identity and fingerprinting.
- Typed document ingestion.
- Modular document engines.
- Reading-position persistence.
- Rich-document processing.

These components must not be described as fully integrated production
features.

## Document ownership

### A-01 - Permanent export preservation

Automatic deletion of permanent public exports is prohibited.

The interim implementation protects public copies from automatic
reader cleanup. Disposable-document verification remains mandatory.

No irreversible migration of user documents is authorized.

## Outstanding engineering risks

1. Snapshot retirement across multiple repository instances.
2. Recovery after interrupted file and database operations.
3. Validation of retained content before deduplication.
4. Real provider cancellation and one-shot streams.
5. Repeated public copies and first-frame latency.
6. Aggregate PDF memory consumption.
7. Active-reader and modular-engine convergence.
8. Archive and XML robustness under hostile input.
9. Reading-position and history integrity.
10. Release identity and signing evidence.

## Owner decisions

- Long-term DOCX and ODT support policy.
- Native HTML rendering versus source-text presentation.
- Private snapshots versus automatic public copies.
- Production visual direction.
- Final application identifier.
- Release of the document-retention hold.

## Next action

Run the manually triggered Android debug workflow on the latest
committed revision.

Capture compilation, test totals, instrumentation APK compilation,
quality gates and the exact GitHub Actions revision.

## Related documentation

- [Documentation index](INDEX.md)
- [Product specification](SPEC.md)
- [Quality and acceptance](QUALITY.md)
- [Engineering roadmap](ROADMAP.md)
- [Reader capabilities](reader/capabilities.md)
- [Engineering handoff](../HANDOFF.md)
