# Quality and acceptance

> Correctness and document ownership come before visual polish,
> convenience or feature count.

## Release rule

A green build is necessary but not sufficient.

Broad distribution remains on hold until document-retention
acceptance has been completed and the remaining release gates
have been reviewed.

## Automated verification

Use the manually triggered Android debug workflow.

### Build evidence

- [ ] Workflow run number recorded.
- [ ] Exact commit SHA recorded.
- [ ] Application identifier verified.
- [ ] Version name and version code recorded.
- [ ] Minimum and target SDK levels verified.
- [ ] Debug APK assembled successfully.
- [ ] Instrumentation APK compiled successfully.
- [ ] JVM totals, failures and skipped tests recorded.

### Engineering gates

- [ ] Android lint.
- [ ] Detekt.
- [ ] UI literal gate.
- [ ] CJK gate.
- [ ] Dependency allowlist.
- [ ] APK permission allowlist.
- [ ] Native-library alignment evidence where applicable.

The absence of a reported failure is not evidence that a check ran.

## Physical-device acceptance

> [!CAUTION]
> Use disposable documents only. Never perform destructive acceptance
> tests against the only copy of an important document.

### Document retention

1. Prepare a disposable PDF with known content.
2. Create a signed export using the application.
3. Preserve an independent copy outside the application workflow.
4. Record the exported file size and SHA-256 digest.
5. Open enough unrelated documents to exceed the history cap.
6. Clear document history.
7. Execute the application cleanup action.
8. Restart the application and device.
9. Exercise failed reopen and revoked-grant scenarios.
10. Repeat the signing workflow.
11. Confirm the original signed export remains present.
12. Confirm the original digest has not changed.
13. Confirm unrelated legacy files remain untouched.

Record the device, Android release, provider, application revision,
operations and final digest.

### Reader lifecycle

- [ ] Rapid switching between documents.
- [ ] Repeated launch intents.
- [ ] Background and foreground transitions.
- [ ] Rotation and configuration changes.
- [ ] Interrupted copying.
- [ ] Cancellation of stalled provider reads.
- [ ] Failed PDF opening.
- [ ] Concurrent PDF rendering and closing.
- [ ] Sharing after the reader has closed.
- [ ] Recipient access after subsequent reader sessions.

### Storage and ingestion

Verify with a controlled Android content provider:

- Short reads.
- Non-seekable pipes.
- One-shot streams.
- Incorrect declared sizes.
- Unknown sizes.
- Mid-stream failures.
- Revoked access.
- Low-storage conditions.
- Interrupted snapshot publication.
- Duplicate content with conflicting metadata.

Use synchronization latches rather than arbitrary sleeps for
concurrency verification.

### Document compatibility

| Category | Required coverage |
|:---|:---|
| Encoding | UTF-8, BOM, UTF-16 LE/BE, Windows-1251 |
| Plain text | CRLF and extremely long physical lines |
| Routing | Misleading names, MIME types and signatures |
| Invalid content | Empty and malformed documents |
| Archives | Oversized entries and high compression ratios |
| XML | Unexpected declarations and excessive nesting |
| PDF | Large documents and mixed page orientations |

See [reader verification](reader/verification.md) for the synthetic
fixture generator and measurement protocol.

## Performance targets

These are engineering targets, not measured results.

| Scenario | Target |
|:---|---:|
| TXT initial reading experience | 300 ms or less |
| Markdown initial experience | 500 ms or less |
| 10 MiB PDF initial experience | Under 1 second |
| 50 MiB single-line JSON | Under 1.5 seconds |
| 1,000-page PDF scrolling | Under 1% jank |

Use representative physical devices, defined datasets and consistent
measurement start and end points.

Collect at least five cold and ten warm runs per scenario.

Report sample counts, median, p95, peak memory and visible failures.
Do not extrapolate laboratory results to unsupported devices.

## Accessibility

- [ ] TalkBack navigation and descriptions.
- [ ] Meaningful semantic grouping.
- [ ] Logical traversal order.
- [ ] Minimum 48 dp interactive targets.
- [ ] Required text contrast of at least 4.5:1.
- [ ] Required non-text contrast of at least 3:1.
- [ ] Font scaling at 1.5 and exploratory testing at 2.0.
- [ ] Reduced motion.
- [ ] Keyboard navigation where applicable.
- [ ] Light and dark appearance.
- [ ] Compact and expanded layouts.
- [ ] No invisible interactive overlays.

## Security boundaries

Do not:

- Add Internet access.
- Introduce broad storage access.
- Disable existing checks to obtain a green build.
- Use destructive database migration fallbacks.
- Treat untrusted filenames as filesystem paths.
- Upload user documents or document metadata.
- Treat user-created exports as temporary files.

## Evidence labels

| Label | Meaning |
|:---|:---|
| `IMPLEMENTED` | Source exists |
| `COMPILED` | Relevant compilation succeeded |
| `TESTED` | Relevant tests executed successfully |
| `DEVICE VERIFIED` | Representative device acceptance recorded |
| `APPROVED` | Explicit human acceptance |
| `UNVERIFIED` | Evidence unavailable |
| `HOLD` | Distribution or integration not authorized |

These labels are not interchangeable.

## References

- [Project status](PROJECT_STATUS.md)
- [Product specification](SPEC.md)
- [Reader verification](reader/verification.md)
- [Engineering roadmap](ROADMAP.md)
- [Documentation index](INDEX.md)
