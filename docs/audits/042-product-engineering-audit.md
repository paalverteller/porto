<!-- porto-patch: 42 -->

# Porto - Product and engineering audit

Baseline: 0.9.0-beta, patches 1 through 41.

Status: static source review.
Build, performance measurements and device behavior: UNVERIFIED.

## Executive decision

Porto has a strong product concept and a promising modular foundation.
It is not ready for broad distribution.

The current application uses an interim reader beside a separate,
incomplete engine and persistence architecture.

Do not continue expanding the interim implementation indefinitely.

The primary product promise is:

1. Open the document quickly.
2. Show the document correctly.
3. Remember the reading position.
4. Keep the document available according to its retention policy.
5. Never delete a user-created export automatically.
6. Never require network access.

The immediate priority is document integrity and reliable ingestion.
Visual redesign follows verified foundations.

Review boundary

This audit covers the supplied source snapshot.

It does not establish that:

- The latest debug or release workflow is green.
- Any particular Android device has passed compatibility testing.
- The proposed performance targets are currently achieved.
- The release artifact is correctly signed.
- PDF library capabilities work on every supported Android version.
- The current store declarations accurately describe runtime behavior.

Record real evidence before upgrading any of those claims.

## A-01 - HIGH - Permanent export retention

Affected files:

- app/ui/PortoFiles.kt
- app/ui/HistoryStore.kt
- app/ui/StorageCleaner.kt
- app/ui/ViewerViewModel.kt

The paths above abbreviate the application Kotlin package.

PortoFiles stores ordinary imported copies and user-created signed PDFs
in Documents/Porto-files.

HistoryStore.clear calls PortoFiles.deleteAll.

History eviction calls discard, which calls PortoFiles.delete.

StorageCleaner calls PortoFiles.prune.

The failed-opening path can also request deletion.

The implementation does not maintain a reliable durable distinction
between an automatic cache copy and a permanent signed document.

The user-facing cleanup description states that signed copies are
preserved. The supplied deletion paths do not establish that guarantee.

Folder location alone is insufficient evidence that a file is disposable.

Disposition: HIGH. Block distribution until reviewed and fixed.

Required invariant:

A user-created export survives history clearing, history eviction,
automatic pruning, failed opening, ordinary cache cleanup and restart.

Preserve all existing shared documents whose provenance is uncertain.

Never classify a file solely by filename, extension or folder location.

## A-02 - Incoming document validation

MainActivity accepts external intents and forwards URIs to the interim
viewer.

The validation in DocumentIngestorImpl is not on the active opening path.

The application must validate sources before provider metadata queries,
stream opening, document copying or parsing.

The active readIncoming implementation handles VIEW and SEND but does
not implement the advertised SEND_MULTIPLE action.

Provider metadata retrieval in openTracked occurs outside the main
loading error boundary.

Required outcomes:

- Reject disallowed schemes.
- Reject application-owned provider authorities.
- Discover compound provider authorities correctly.
- Handle missing and partial metadata.
- Preserve incoming grant information.
- Map provider failures to recoverable UI states.
- Never silently lose shared items.

Follow SPEC sections 7.2, 8.1 and 11.1.

## A-03 - Snapshot merge integrity

DocumentRepository.upgradeToFull deletes the incoming spool file before
deciding whether the retained document already has a usable spool key.

When the retained document has no snapshot, it can receive the key
of the file that was just deleted.

Required invariant:

A READY snapshot reference always resolves to an existing valid file.

Choose the surviving snapshot before scheduling deletion. Preserve the
oldest appropriate document identity, reading position and pin state.

Use Room transactions for related database mutations and a recoverable
filesystem protocol. Do not claim that a database transaction alone
makes filesystem changes atomic.

Test concurrent opens, interrupted operations and restart recovery.

## A-04 - Repeated document copying

The active opening path first attempts a public history copy.

PDF opening subsequently copies the document into a private working
file. Office and EPUB opening do the same for archive access.

The signing flow introduces another temporary PDF input.

The application must distinguish:

- Directly readable seekable sources.
- Transient one-shot provider streams.
- Managed snapshots.
- Temporary seekable working files.
- Permanent exports.

Do not block first content behind unnecessary full-document copies.

## A-05 - Shared temporary filenames

The active viewer uses shared working paths including:

- cache/pdf/view.pdf
- cache/office/document.zip
- cache/sign/input.pdf

Cancellation of a coroutine does not automatically interrupt all
blocking provider reads or synchronous copy operations.

A superseded operation must never replace or delete a newer session's
working file.

Use isolated session-owned resources and explicit release behavior.

## A-06 - Text scalability and indexing

The interim text viewer reads the first 2 MiB and decodes as UTF-8.

The pending text engine copies its input, then calls ensureIndex before
returning a requested window.

The existing implementation uses BufferedReader.readLine before
hard-splitting long lines. This can allocate an entire physical line.

Its CountingInputStream measures bytes read beneath a buffered reader.
Read-ahead means that the observed count is not a reliable logical line
boundary.

Multiple hard chunks of a physical line use the same source mark.

The production text reader needs:

- Bounded decoding buffers.
- Incremental sparse indexing.
- Correct offsets for virtual lines.
- Charset-aware seeking.
- Immediate first viewport.
- Background indexing.
- Cooperative cancellation during scanning and search.
- Correct CRLF and trailing-newline handling.
- No full-file String.
- No unbounded physical-line allocation.

A 50 MiB single-line JSON file is an acceptance fixture.

## A-07 - PDF rendering and memory

The active PDF reader uses the platform PdfRenderer.

At the current maximum width and height, an ARGB bitmap may require
2400 * 12000 * 4 bytes, approximately 109.9 MiB for one page.

This is an upper-bound calculation, not a measured allocation.

PdfPages.close synchronizes on the same lock used for rendering.
The active viewer can invoke close from the main thread.

Define a total rendering memory budget. Bound pixel count as well as
individual dimensions.

Prioritize visible pages, cancel obsolete work and avoid blocking the
main thread during resource release.

The pending PdfSession advertises identical capability sets on both
branches of its searchable condition and does not implement Searchable.

Do not expose search merely because a platform version test succeeds.

Verify AndroidX PDF behavior on the supported API and extension matrix.

## A-08 - Archive and XML parsing

The interim Office and EPUB readers differ from the core-model parsers.

The interim EPUB reader processes chapters into memory before displaying
the resulting OfficeDocument.

The full rich-text engine reads Markdown and FB2 inputs into whole
strings. Its EPUB path creates an additional temporary file.

The production parser pipeline must consistently apply:

- Bounded archive entry reads.
- Bounded total expanded bytes.
- Expansion-ratio limits.
- XML depth limits.
- Explicit document-declaration policy.
- Local-only resource resolution.
- Guaranteed cleanup on failure and cancellation.
- Bounded document-block and table rendering.

Avoid regex-only structural parsing where robust parsers are available
within the approved dependency and architecture policy.

Never load remote HTML, image, font or stylesheet resources.

## A-09 - Format policy conflict

The active ViewerViewModel supports interim DOCX and ODT extraction.
FormatSniffer explicitly refuses both.

The existing product specification excludes these formats from the
original beta scope.

The active reader displays Markdown and HTML as plain source.

The active EPUB implementation exists, although older documentation
still describes EPUB as an external format.

FB2 has core parsing code but no dedicated active reader route.

A production engine migration must not silently regress existing
functionality or claim capabilities that are not reachable.

Create one reviewed compatibility matrix and reconcile the manifest,
routing, active UI, documentation and store listings.

Product scope expansion requires explicit owner approval.

## A-10 - Reading position and history

The active history uses SharedPreferences and a maximum of ten entries.

It does not provide the full Room-backed reading-position lifecycle
required by the specification.

Room entities and repository methods exist, but the active viewer
does not use them for the reading experience.

Migrate only after identity, snapshot ownership and recovery paths pass
their acceptance tests.

Preserve existing history where possible. Never delete user documents
during migration.

## A-11 - Document identity and ingestion

DocumentIngestorImpl currently opens a stream for the header and can
open another stream for small-file hashing.

This does not satisfy one-shot provider requirements.

The implementation also does not yet implement the complete grant,
LIBRARY, TRANSIENT and background snapshot lifecycle.

TextShareIngestor inserts a row without establishing durable document
content in the supplied implementation.

Do not wire unfinished ingestion into production without provider tests.

Read a transient one-shot stream only once. Use the same consumption
path for bounded inspection, hashing and spooling where required.

## A-12 - Cancellation and resource safety

The spool implementation has specific failure cleanup branches but
does not demonstrate unconditional temporary cleanup for every
cancellation path.

The active application also has broad exception handling in several
storage operations.

Always rethrow CancellationException where cancellation can occur.

Use injected dispatchers, explicit resource ownership and finally
blocks for temporary resources.

A cancelled operation must not publish stale UI state, history records
or successful completion events.

A closed document must release its descriptor, renderer and private
working resources exactly once.

## A-13 - Home and viewer UX

The current home screen reserves substantial permanent space for three
stacked action buttons.

The active viewer lacks production reading controls, position
restoration, document search and a capability-driven toolbar.

Design direction:

- Content over chrome.
- One visually dominant action.
- Quiet tonal surfaces.
- Strong editorial typography.
- Stable document identity.
- Real progress rather than decorative metadata.
- Minimal visual noise.
- Motion that communicates state.
- Predictable behavior on small and large screens.

The existing design system is the starting point.

Do not replace it with an unrelated UI framework.

## A-14 - Accessibility and visual evidence

The supplied model tests cover useful contrast cases.

Complete UI acceptance also needs:

- TalkBack semantics.
- Logical focus order.
- 48 dp interactive targets.
- Heading semantics.
- 150 percent font scale.
- 200 percent spot checks.
- Reduced motion.
- Long Russian and English labels.
- Dark and light themes.
- Compact and expanded windows.
- Screenshot regression coverage.

No Android screenshots were provided with this review.

Visual quality and accessibility remain UNVERIFIED on real devices.

## A-15 - Build and quality gates

The latest HANDOFF summary conflicts with later patch history.

Earlier text says the project has never compiled.
Later entries record successful debug APK assembly.

Neither establishes that the current patch-41 revision has a fully
green workflow.

The supplied debug workflow runs core:model unit tests, lint, detekt
and selected gate scripts.

It does not establish that instrumented provider tests, application
unit tests, screenshot tests or performance tests are running.

The release workflow performs build, permission, dependency, alignment
and signing verification. It should not be treated as evidence that
all reader integration scenarios passed.

Preserve manual-only workflow dispatch.

Never weaken the permission or dependency gates to make CI green.

The release application id remains a placeholder in the supplied
snapshot. Choosing the final identity is a human decision.

## A-16 - Privacy and disclosure

The source manifest does not declare INTERNET.

The final merged APK must still be inspected.

An offline application can still create public files or share files
with other applications through explicit user action.

Do not promise that files can never leave the phone.

Describe the actual behavior:

- Porto itself has no network access.
- The user may explicitly share a file.
- A receiving application has its own policy.
- Public documents can remain after uninstall.
- Private working copies follow documented retention rules.

Update data-safety and store drafts after the approved storage policy
is implemented and verified.

Engineering targets

These are targets, not measurements.

Scenario	Target
Small local text, first content	300 ms or less
Typical local Markdown, first content	500 ms or less
10 MiB local PDF, first page	Under 1 second
50 MiB single-line JSON, first content	Under 1.5 seconds
Large text	Bounded viewport and sparse-index memory
PDF scrolling on reference hardware	Less than 1 percent jank
Search	At most 1000 results
Lost permanent exports	Zero
INTERNET permission	Absent
Denied runtime dependencies	Zero

Record hardware, Android API, storage source, build type, document
fixture, cold/warm state, run count and distribution.

Do not report a single convenient timing as a benchmark.

Product scope decisions requiring approval

1. Retain or revise the existing DOCX and ODT functionality.
2. Approve or reject native offline HTML rendering.
3. Approve replacement of automatic public history copies with private managed snapshots and explicit public exports.
4. Approve the visual direction before production UI replacement.
5. Confirm the final application identity before distribution.

Do not silently alter docs/SPEC.md or section 6 contracts.

Release recommendation

NO-GO for broad distribution pending the HIGH retention finding,
verified incoming-document validation, reliable resource ownership,
a green current-revision workflow and device evidence.

See docs/sprints/01-reader-foundation-and-trust.md.
