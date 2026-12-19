# Reader performance and retention verification - patch 44

All measurements: UNVERIFIED.

## Generate isolated synthetic fixtures

From the repository root:

    python3 tools/reader_fixtures.py /tmp/porto-reader-small
    python3 tools/reader_fixtures.py /tmp/porto-reader-large --large

Use a new destination for every run. The generator refuses an existing
directory. No user documents are consumed.

The generated manifest records exact byte counts and SHA-256 digests.

The EPUB files are synthetic parser fixtures, not conformance certificates.
The PDF generator produces simple synthetic text pages. Add independently
verified encrypted and representative 10 MiB PDF fixtures during device
acceptance; these are not produced by the generator.

## Required measurements

Use a release-like build for performance conclusions. Keep debug and release
results separate. Record the exact git revision and APK size.

For every case record:

- Device, RAM, Android API, extension level and shell.
- Build type, fixture digest, provider and storage source.
- Five cold starts and ten warm starts.
- Time from opening request to first rendered document content.
- Provider acquisition time separately from local parsing.
- Peak process memory and change relative to idle.
- Bytes read, bytes written and number of provider opens.
- Slow frames and total frames during a repeatable scroll.
- Cancellation latency and remaining private working files.
- Median, p95, maximum and sample count.

Do not infer speed from a successful build.

| Scenario | Target | Observed |
|---|---|---|
| Small local TXT | <= 300 ms | UNVERIFIED |
| Typical Markdown | <= 500 ms | UNVERIFIED |
| 10 MiB PDF first page | < 1000 ms | UNVERIFIED |
| Single-line 50 MiB JSON | < 1500 ms | UNVERIFIED |
| 1000-page PDF scrolling | < 1% jank | UNVERIFIED |
| Hung provider cancellation | <= 5000 ms | UNVERIFIED |
| Permanent exports lost | 0 | UNVERIFIED |
| Denied runtime dependencies | 0 | UNVERIFIED |
| INTERNET permission | Absent | UNVERIFIED |

## Storage acceptance

Use only a disposable installation with synthetic documents.

1. Open and sign a fixture PDF. Record the resulting exported file digest.
2. Clear Recent. Verify that the same exported file and digest remain.
3. Open more than ten different documents. Verify the export again.
4. Run temporary-file cleanup. Verify the export again.
5. Restart the application and device. Verify the export again.
6. Simulate a revoked grant and a failed reopening.
7. Repeat signing and verify that earlier exports were not overwritten.
8. Test two consecutive shares of identically named synthetic files.

Never perform these scenarios against irreplaceable documents.

## Room acceptance

The instrumentation suite creates an in-memory Room database and isolated
directories underneath the test application's cache.

Run the Android instrumentation suite on disposable API 30, 33, 35 and 36
devices. Unit tests do not substitute for these results.

Verify the exported Room schema produced by KSP. Store reviewed schemas
before any schema-changing migration.

## Pending integration work

- Real ContentProvider pipe tests with latches and timeouts.
- Persisted-grant acquisition and bounded grant retirement.
- Nonblocking application-scoped snapshot work.
- Safe startup orphan reconciliation with in-flight ownership tracking.
- Seekable descriptor reuse and single-consumption working copies.
- Streaming text windows and byte-accurate sparse indexing.
- Production reading-position lifecycle.
- Physical device retention, memory and accessibility evidence.

## Acceptance and evidence

See [project quality requirements](../QUALITY.md) for the broader
device acceptance checklist, evidence labels and release criteria.

The document-retention acceptance hold remains in force until
explicitly reviewed.

Related documents:

- [Current project status](../PROJECT_STATUS.md)
- [Repository maintenance](../MAINTENANCE.md)
- [Documentation index](../INDEX.md)
