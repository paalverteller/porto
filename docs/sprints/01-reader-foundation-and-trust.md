<!-- porto-patch: 42 -->

# Sprint 01 - Reader Foundation and Trust

## Mission

Make opening and retaining documents reliable before introducing
additional permanent UI or format complexity.

Open immediately. Read comfortably. Remember what matters.
Never lose a user-created document.

Baseline: patch 41.
Planning artifact: patch 42.
Estimated effort: ten working days, subject to evidence and review.

Mandatory reading order

1. AGENTS.md
2. HANDOFF.md
3. CHANGELOG.md
4. docs/SPEC.md
5. android/docs/DECISIONS.md
6. docs/audits/042-product-engineering-audit.md
7. This sprint document
8. Actual source and tests for the current task

The normative contracts and repository rules remain authoritative.

This document does not approve new permissions, dependencies,
contract changes, scope expansion or visual redesign.

Stop condition

Audit A-01 is HIGH.

Do not continue ordinary feature work until the owner acknowledges
the finding and approves remediation.

The first runtime patch should address permanent export retention.

Never run destructive tests against the owner's actual documents.
Use isolated fixtures and a disposable test application environment.

Delivery protocol

- One concern per numbered Python patch.
- Tests first.
- Inspect current source before editing.
- Do not assume that a previous proposed patch was applied.
- Check the previous patch number and required source markers.
- Update HANDOFF.md and CHANGELOG.md for every change.
- Preserve hand-edited files.
- Standard-library Python only for patch delivery.
- No network permission or networking dependencies.
- No hard-coded application id.
- Inject coroutine dispatchers.
- Rethrow CancellationException.
- Russian default and English resources together.
- No UI color or font-size literals outside the design system.
- No unrelated refactoring.
- No speculative dependency upgrades.
- No automatic releases.
- GitHub Actions remain manual-only.

Mark unexecuted verification as UNVERIFIED.

## S01-00 - Establish baseline

**Priority: P0**
Estimate: 0.5 day

Owner action:

Manually start Android debug for the current revision.

Agent tasks:

- Read the full debug and checks summaries.
- Record the exact commit identifier.
- Record unit-test totals.
- Record lint and detekt results separately.
- Record gate results separately.
- Inspect APK facts.
- Record unresolved signer and identity issues.
- Reconcile contradictory HANDOFF baseline statements.

### Acceptance:

- The current revision is identified.
- Every available command has an evidence-backed status.
- Existing failures are addressed before stacking unrelated fixes.
- No claim of successful verification without output.

## S01-01 - Protect user-created documents

Suggested patch: 43
**Priority: P0**
Estimate: 1.5 days

Prerequisite: owner acknowledgment of A-01.

Inspect:

- PortoFiles.kt
- HistoryStore.kt
- StorageCleaner.kt
- ViewerViewModel.kt
- PdfSigner.kt
- PdfSigning.kt
- Both strings.xml files
- Current document-retention documentation

Tests first:

1. signedExport_clearHistory_survives
2. signedExport_historyEviction_survives
3. signedExport_prune_survives
4. signedExport_failedReopen_survives
5. signedExport_restart_survives
6. unknownSharedFile_cleanup_survives
7. originalDocument_removeRecent_survives
8. activeDocument_cleanup_survives
9. failedDelete_notCountedAsFreed
10. failedReplacement_existingCopySurvives

Implementation requirements:

- Separate removal of history metadata from physical deletion.
- Never use folder location as proof of disposable status.
- Never use filename matching as the retention mechanism.
- Preserve legacy shared documents with uncertain provenance.
- Keep confirmed user exports outside automatic cleanup.
- Never remove the old usable copy before a replacement is committed.
- Make cleanup explicitly scoped and measurable.
- Count bytes as freed only after confirmed successful deletion.
- Do not scan unrelated shared storage.
- Do not add storage permissions.

The safest interim behavior is to preserve shared documents rather
than risk deleting an export whose ownership is uncertain.

Do not hide a broader lifecycle migration inside this patch.

### Acceptance:

Every retention regression test passes.

Demonstrate with disposable device fixtures that a signed export
survives clearing history and cleanup.

Record any unexecuted device test as PENDING_HUMAN_REVIEW.

## S01-02 - Validate all incoming document sources

Suggested patch: 44
**Priority: P0**
Estimate: 1 day

Inspect:

- MainActivity.kt
- ViewerViewModel.kt
- AndroidManifest.xml
- DocumentIngestorImpl.kt
- FileLayer.kt
- Application provider declarations

Tests first:

1. fileScheme_rejectedBeforeProviderAccess
2. missingAuthority_rejected
3. ownProvider_rejected
4. compoundOwnAuthority_rejected
5. revokedGrant_recoverableError
6. nullProviderMetadata_safeFallback
7. malformedMetadata_safeFallback
8. missingStream_recoverableError
9. repeatedIntent_latestRequestWins
10. unsupportedBinary_externalFallback

Implementation requirements:

- Centralize the validated document-entry boundary.
- Validate before accessing provider metadata.
- Preserve relevant intent grant flags.
- Map provider failures to typed domain errors.
- Prevent exceptions from escaping the top-level opening coroutine.
- Preserve existing picker and history functionality.
- Keep cancellation separate from failure.
- Reconcile advertised and implemented SEND_MULTIPLE behavior.
- Handle text-only shares according to SPEC section 7.2.

Split multi-share or text-share support into additional patches if
required to keep the concern reviewable.

### Acceptance:

Malformed or inaccessible sources do not crash the application.
Rejected sources do not create public copies or history records.

## S01-03 - Isolate session resources

Suggested patch: 45
**Priority: P0**
Estimate: 1 day

Inspect:

- ViewerViewModel.kt
- PdfPages.kt
- ShareFile.kt
- StorageCleaner.kt
- OfficeDocument.kt
- Spool.kt

Tests first:

1. rapidOpen_latestDocumentVisible
2. cancelledOpen_noPublishedHistory
3. repeatedClose_idempotent
4. replacedSession_oldResourcesReleased
5. cancelledCopy_noTemporaryFile
6. concurrentOfficeOpen_noCrossSessionOverwrite
7. concurrentPdfOpen_noCrossSessionOverwrite
8. cleanup_activeSessionNotTouched
9. share_previousRecipientNotGivenNewDocument

Implementation requirements:

- Give temporary files unique session ownership.
- Remove shared working filenames.
- Remove blanket deletion of active working directories.
- Release descriptors and renderers exactly once.
- Clean up on failure and cancellation.
- Keep blocking close and render operations off the main thread.
- Prevent stale completion events from navigating over newer work.
- Keep successfully shared files stable for their intended lifetime.
- Use scoped private directories and a documented cleanup policy.

### Acceptance:

Rapidly opening and closing files does not display incorrect content,
leave stale state or invalidate another session.

## S01-04 - Repair Room snapshot integrity

Suggested patch: 46
**Priority: P0**
Estimate: 1.5 days

Inspect:

- DocumentRepository.kt
- Entities.kt
- Spool.kt
- SpoolDirs.kt
- Identity.kt
- Reading.kt

Tests first:

1. merge_existingWithoutSnapshot_keepsIncomingSnapshot
2. merge_existingWithSnapshot_removesOnlyRedundantSnapshot
3. merge_preservesOlderPositionAndPin
4. merge_missingFile_neverPublishesInvalidReadyRow
5. merge_parallelOpen_singleRetainedDocument
6. merge_interruptedOperation_restartReconciles
7. sameHeaderDifferentContent_noPermanentFalseMerge
8. libraryChangedContent_positionReset
9. positionUpdate_doesNotOverwriteSnapshotState
10. snapshotUpdate_doesNotOverwriteReadingPosition

Implementation requirements:

- Decide which document and snapshot survive before deletion.
- Ensure database updates are transactionally consistent.
- Separate durable commit from redundant-file cleanup.
- Implement recoverable reconciliation.
- Avoid lost updates from concurrent read-modify-write operations.
- Reuse the approved identity contracts.
- Verify existing schema export and migration requirements.
- Preserve existing data.
- Do not introduce destructive migration fallback.

Do not attach the unfinished repository to the production viewer
until the integrity tests pass.

### Acceptance:

No READY snapshot references a deleted or missing file.

The surviving document retains its valid position and applicable
pin state.

## S01-05 - Bounded single-consumption ingestion

Suggested patch: 47
**Priority: P1**
Estimate: 1.5 days

Prerequisite: S01-01 through S01-04 accepted.

Inspect:

- DocumentIngestorImpl.kt
- FileLayer.kt
- Spool.kt
- StreamCopy.kt
- Identity.kt
- AppModule.kt

Tests first:

1. oneShotPipe_consumedExactlyOnce
2. shortHeaderReads_completeBoundedHeader
3. lyingSize_limitEnforcedDuringCopy
4. unknownMetadata_noStaleReuse
5. diskFull_typedStorageFailure
6. cancellation_temporaryFilesRemoved
7. hungProvider_cancelCompletesWithinTimeout
8. seekableSource_noUnnecessaryWorkingCopy
9. transientSnapshot_reopensAfterRestart
10. smallFile_fullFingerprintAtIngest
11. textShare_durableContentAvailable
12. expiredGrant_chooseAgainAvailable

Implementation requirements:

- Implement the FileSource lifecycle according to SPEC.
- Preserve seekable descriptors where appropriate.
- Never consume a one-shot provider twice.
- Bound every stream regardless of declared metadata.
- Enforce remaining-space reserve during copy.
- Handle actual storage exhaustion as InsufficientStorage.
- Use private atomic temporary writes.
- Use application-scoped snapshot work where specified.
- Publish copying progress without per-buffer UI recomposition.
- Keep provider operations on injected IO dispatchers.
- Bind completed ingestion through Hilt only after acceptance.

Preserve normative snapshot and cache limits unless the owner
approves a contract or policy change.

### Acceptance:

Provider instrumentation demonstrates bounded reads, cancellation,
correct cleanup and valid document persistence.

A transient provider source is not reopened after a valid managed
snapshot is available.

## S01-06 - Unified format routing

Suggested patch: 48
**Priority: P1**
Estimate: 1 day

Inspect:

- FormatSniffer.kt
- ViewerViewModel.kt
- TextEngine.kt
- PdfEngine.kt
- RichTextEngine.kt
- AndroidManifest.xml
- DefaultApps.kt
- strings.xml in both locales
- README.md and store drafts

Produce a capability matrix with:

- Format.
- Extension aliases.
- MIME aliases.
- Content recognition.
- Active renderer.
- Full or partial support.
- Search.
- Selection.
- Password handling.
- Limitations.
- External fallback.

Tests first:

- PDF content with misleading filename.
- Unknown binary with text-like extension.
- Ordinary ZIP not treated as confirmed EPUB.
- EPUB with correct structure.
- Markdown and markdown extension alias.
- XML and FB2 distinction.
- Real spreadsheet binary not misclassified as CSV.
- Missing MIME type.
- MIME parameters and case normalization.
- Existing Office reader compatibility.

Do not silently reject existing DOCX or ODT functionality.
Do not silently override the normative product scope.

Request owner approval for the scope discrepancy before changing
the authoritative policy.

### Acceptance:

Every advertised format has a tested and reachable active route or
is explicitly described as unavailable.

No new parser dependency is introduced without approval.

## S01-07 - Establish performance measurements

Suggested patch: 49
**Priority: P1**
Estimate: 1 day

Create a deterministic, synthetic test corpus.

Required fixtures:

- Small TXT.
- Windows-1251 text.
- UTF-8 text with multibyte boundary cases.
- UTF-16 BOM variants.
- CRLF and missing trailing newline.
- 10 MiB text without line breaks.
- 50 MiB single-line JSON.
- 200 MiB Windows-1251 delimited text.
- Typical Markdown with tables and code.
- Representative PDF.
- Mixed-page-size PDF.
- Long PDF.
- Malformed and password-protected PDF.
- Representative EPUB 2 and EPUB 3.
- Representative FB2.

Generate large synthetic files on demand.
Do not commit large generated binaries unnecessarily.
Never use private user documents as committed fixtures.

Record:

- Device and API level.
- Android extension level where relevant.
- Build type.
- Fixture identity and size.
- Storage source.
- Cold and warm runs.
- Time to first real content frame.
- Peak process memory.
- Scrolling frame timing.
- Cancellation latency.
- Bytes copied.
- Temporary-file count after close.
- APK size.

Separate provider latency from local rendering latency.

Use release-like measurements for performance conclusions.
Retain manual-only workflow dispatch.

Do not add unverified benchmark dependencies.

### Acceptance:

A repeatable measurement procedure exists and baseline numbers are
either recorded with evidence or explicitly marked UNVERIFIED.

## S01-08 - Premium design review artifacts

Suggested patch: 50
**Priority: P1**
Estimate: 1 day

Prerequisite: HIGH findings resolved or explicitly cleared for design
artifact work by the owner.

Produce a design review, not an unapproved production replacement.

Retain:

- Porto identity.
- Inter typography.
- Existing approved reading themes.
- Offline-first positioning.
- Tonal surfaces.
- Minimal interface.
- One primary accent action per screen.

Home proposal:

- Settings in the top-level header.
- Editorial greeting.
- Recent documents as the primary content.
- Search and Open in one bottom capsule.
- Optional approved folder access.
- Adaptive recent grid.
- Real reading progress.
- Individual file actions.
- Clear empty, loading and unavailable states.
- No unnecessary permanent stack of utility buttons.

Viewer proposal:

- Content-first layout.
- Centered reflow column.
- Default maximum reading width of 680 dp.
- Medium-weight, readable document title.
- Capability-driven reading toolbar.
- Temporary reading-progress indicator.
- Overlay chrome without unnecessary document relayout.
- No active hit targets while visually hidden.
- Search and selection preserve their controls.
- Predictable Back behavior.

Typography starting values:

Role	Size and line height
Greeting	36 / 44
Screen title	22 / 28
Document heading	28 / 36
Reading body	16 / 24
Code	14 / 20
Metadata	12 / 16

Actual typography values belong in core:designsystem.

Spacing:

- Four dp base rhythm.
- Compact margins 16 dp.
- Medium margins 24 dp.
- Expanded margins 32 dp.
- Interactive targets at least 48 dp.
- Reflow paragraph separation 12 dp.

Resolve the current 16 dp group shape versus the 28 dp specification
through human visual review. Do not silently change established tokens.

Visual acceptance:

- Home empty, list, loading and unavailable.
- Viewer loading, text, error and password.
- Compact and expanded widths.
- Light and dark themes.
- Font scales 1.0 and 1.5.
- Selected 2.0 spot checks.
- Russian and English long-label review.
- TalkBack review.
- Reduced-motion review.
- Contrast test evidence.

Limit the design loop to three iterations before human review.

### Acceptance:

Produce screenshots or clearly labeled design artifacts and obtain
human visual approval before changing the production layout.

Sprint exclusions

Do not implement during this sprint:

- New Office format families.
- XLSX, PPTX, legacy Office or RTF readers.
- AI features.
- Network-backed functionality.
- Billing.
- Accounts.
- Advertising.
- TTS implementation.
- Bookmarks.
- Cloud synchronization.
- Unapproved third-party renderers.
- Major dependency upgrades.
- Unrelated release workflow rewrites.
- A complete production UI replacement.

Sprint completion gates

The sprint is complete only when:

1. Permanent exports are protected.
2. Incoming document validation is tested.
3. Concurrent document sessions are isolated.
4. Snapshot integrity regression tests pass.
5. The ingestion path is bounded and single-consumption where required.
6. Format compatibility decisions are documented.
7. Current CI results are recorded.
8. No new permissions or denied dependencies have been introduced.
9. Manual and device-only evidence is correctly labeled.
10. The owner has reviewed outstanding product decisions.

For each completed implementation patch:

- Run the available safety scripts.
- Update the changelog and handoff.
- Record the exact tests added.
- Obtain a manual Android debug workflow result.
- Review the run summary and complete failing step when applicable.

Never claim that an unexecuted Android test passed.

Do not proceed past an unresolved HIGH security or integrity finding.

Next sprint candidate

Sprint 02 - Premium Reading Experience:

- Incremental streaming text reader.
- Correct virtual-line indexing.
- Reading position save and restore.
- In-document search.
- Native Markdown rendering.
- Approved home design.
- Capability-driven viewer controls.
- Appearance sheet.
- Screenshot regression coverage.

Sprint 03 - PDF and structured documents:

- Verified production PDF stack.
- PDF navigation and zoom.
- Capability-based PDF search and selection.
- EPUB and FB2 improvements.
- Structured rich-text rendering.
- Approved HTML and Office improvements.

These are planning candidates, not authorization to bypass earlier
SPEC phases or acceptance gates.
