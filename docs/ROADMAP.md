# Product and engineering roadmap

## Product principle

> Open immediately. Read comfortably. Remember what matters.
> Never lose a user-created document.

Porto should become a small, dependable and visually refined Android
reader rather than an increasingly complicated office application.

## Roadmap overview

| Stage | Objective | Status |
|:---:|:---|:---|
| 01 | Trust and reader integrity | Current priority |
| 02 | One coherent document architecture | Planned |
| 03 | Premium reading experience | Design review |
| 04 | Large-document performance | Planned |
| 05 | Rich document experience | Scope dependent |
| 06 | Release readiness | Blocked by acceptance |

## Stage 1 - Trust and reader integrity

**Current priority**

- Validate patch 44 on Android.
- Repair verified compilation, lint or test failures.
- Complete disposable-device retention acceptance.
- Verify concurrent reader sessions.
- Validate snapshot publication and recovery.
- Close content-provider cancellation risks.
- Review duplicate handling and snapshot reference ownership.

**Exit criterion:** Recorded evidence rather than implementation claims.

## Stage 2 - One coherent document architecture

- Establish explicit production ownership of document sessions.
- Resolve permanent versus temporary storage policy.
- Preserve external user ownership and explicit exports.
- Implement single-consumption provider streams.
- Avoid unnecessary copies for seekable content.
- Preserve position during concurrent storage operations.
- Establish durable initialization and recovery behavior.
- Complete Room schema and migration review.

Production integration remains a separate owner-approved change.

## Stage 3 - Premium reading experience

Design review can proceed in isolation.

Production integration requires applicable safety and visual approval.

- Quiet, content-first home screen.
- Fast recent-document navigation.
- Deliberate empty, loading and error states.
- Consistent reader controls.
- Capability-driven actions.
- Accessible progress and navigation.
- Appearance controls using the shared design system.
- Reading-position restoration.
- Reduced motion and predictable back behavior.

See the [premium visual direction](design/045-premium-reader.md).

## Stage 4 - Large-document performance

- Windowed text decoding.
- Sparse indexes without blocking initial content.
- Efficient navigation through very long physical lines.
- Cancellable search with bounded results.
- Aggregate PDF bitmap budgeting.
- Prioritized visible-page rendering.
- Resource-aware prefetching.
- Cold and warm startup measurements.

Avoid preloading entire documents when reading requires only a
visible window.

## Stage 5 - Rich document experience

Within approved scope:

- Native Markdown reading.
- Structured text blocks.
- Tables and code presentation.
- FB2 reader completion.
- EPUB navigation and publication structure.
- PDF navigation and reading improvements.

DOCX, ODT and HTML policy must be resolved explicitly.

New proprietary formats and heavy rendering SDKs are not assumed.

## Stage 6 - Release readiness

- Complete representative device coverage.
- Verify accessibility.
- Verify privacy disclosures against runtime behavior.
- Confirm application identity.
- Review signing configuration and release evidence.
- Reconcile store descriptions with verified capabilities.
- Review APK size and native-library compatibility.
- Complete beta acceptance.

## Deliberately deferred

- Accounts and cloud synchronization.
- Advertising and monetization.
- Network analytics.
- AI document services.
- General office editing.
- Unapproved format expansion.
- Unapproved dependencies and permissions.

## Planning references

- [Product specification](SPEC.md)
- [Engineering audit](audits/042-product-engineering-audit.md)
- [Reader-foundation sprint](sprints/01-reader-foundation-and-trust.md)
- [Current project status](PROJECT_STATUS.md)
- [Acceptance criteria](QUALITY.md)
