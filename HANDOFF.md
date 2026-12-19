# Handoff

State after patch 46. Version `0.9.0-beta`. Patches 1 to 46 applied. **Next patch number: 47.**
Rules for agents and the patch workflow: `AGENTS.md`.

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

## Patch 45 - Product presentation and session handoff

| Property | Value |
|:---|:---|
| Version | `0.9.0-beta` |
| Engineering baseline | Patch 44 |
| Current documentation revision | Patch 45 |
| Next numbered patch | 46 |
| Distribution | HOLD |
| Production visual approval | PENDING HUMAN REVIEW |

### Confirmed baseline

`5beaf4a53cba8bfdd6388c249e2789fe0df1b7ed`

Patch 44 was committed and pushed successfully to `main`.

### Session summary

Patch 42 recorded the engineering audit and reader-foundation sprint.

Patch 43 established interim public-export protection, stricter
incoming-document validation and reader-session isolation.

The owner reported Android debug workflow 22 green after patch 43.
The exact workflow SHA and detailed JVM totals were not supplied.

Patch 44 established transactional snapshot foundations, bounded
reader I/O, content routing and additional resource safeguards.

Owner-supplied patch 44 execution output confirmed:

- 34 planned source and documentation paths.
- 49 new JVM tests prepared.
- 19 instrumentation tests prepared.
- 17 deterministic synthetic fixtures.
- Successful UI literal check.
- Successful CJK check.
- Successful Git whitespace check.
- Production manifest unchanged.
- Dependency declarations unchanged.
- Room schema version unchanged.
- Push from `c809974` to `5beaf4a` completed.

The patch script did not execute Gradle.

No patch 44 Android workflow output was supplied before this handoff.

> [!IMPORTANT]
> Do not infer Android compilation or test success from the patch
> application log.

### Patch 45 scope

- Refreshed the GitHub repository landing page.
- Added project badges and documentation navigation.
- Added implementation and verification status.
- Added quality and release acceptance requirements.
- Added a prioritized engineering roadmap.
- Added maintenance and recovery documentation.
- Added an isolated interactive premium reader design study.
- Linked reader documentation to project status.
- Preserved normative requirements and historical records.
- Prepared conservative owner-operated local maintenance.

Patch 45 does not change production Android source, dependencies,
permissions, database migrations, application identity or quality gates.

### Visual direction

The proposed direction is **Quiet Editorial**.

It prioritizes:

- Immediate access to the current reading task.
- Calm surfaces and strong typography.
- A restrained home experience.
- A bottom search and open capsule.
- Reading-focused navigation.
- Light, warm and dark visual studies.
- Accessible sizing and reduced motion.

Review:

- [Design specification](docs/design/045-premium-reader.md)
- [Interactive preview](docs/design/045-premium-reader.html)

The HTML study uses synthetic content. It is not a production Android
screenshot and does not establish shipped functionality.

Production integration requires human visual acceptance and applicable
document-retention clearance.

### First task for the next engineering session

Obtain the complete Android debug workflow result for the latest
committed revision.

Record:

1. Exact GitHub Actions commit SHA.
2. APK build result.
3. JVM totals and individual failures.
4. Instrumentation APK compilation.
5. Android lint.
6. Detekt.
7. UI literal gate.
8. CJK gate.
9. Dependency gate.
10. APK permission allowlist.
11. APK identity and native-library facts.

If a check fails, obtain the complete relevant error before writing
a repair patch.

Do not suppress failing checks.

### Highest-priority acceptance work

**A-01 remains a distribution hold.**

Use disposable signed PDF exports and verify their digest survives:

- Recent-history eviction.
- Clear history.
- Cleanup.
- Restart.
- Revoked grants.
- Failed reopen.
- Repeated signing.

Unknown legacy public files must remain untouched.

Preserve independent copies of all test exports.

### Remaining reader-foundation risks

Patch 44 is foundation work, not completion of the entire sprint.

Review specifically:

- Cross-instance snapshot retirement and reference ownership.
- Recovery after interrupted snapshot publication.
- Validation of existing snapshot content during reuse.
- Concurrent identity merges and late position writes.
- Reservation enforcement and ENOSPC behavior.
- Unrecognized orphan files and safe reconciliation.
- Real provider cancellation and blocked pipes.
- One-shot and non-seekable source handling.
- Library grants and retention policy.
- Active public-copy behavior and initial opening latency.
- Aggregate PDF memory consumption.
- PDF renderer and signer lifecycle under cancellation.
- Archive and XML limits with hostile input.
- Streaming virtual text indexing and long physical lines.

The developing Room repository and private ingestion path remain
separate from the active interim reader.

Do not connect unfinished ingestion architecture to production
without the required acceptance work.

### Owner decisions still pending

- Production visual approval.
- Managed private snapshots versus automatic public copies.
- DOCX and ODT long-term scope.
- HTML rendering policy.
- Final release application identifier.
- Release of the document-retention hold.

### Engineering environment

Owner workflow:

- GitHub Codespaces.
- Linux and Bash.
- Python 3 standard library.
- Manually triggered GitHub Actions builds.

Deliver numbered, self-contained Python patch scripts.

Keep scripts ASCII-only and LF-terminated.

Use explicit paths when staging and committing.

Disable Git pagers in automated scripts.

Avoid nested Markdown code fences inside delivered Python code blocks.
Generate Markdown fences using `chr(96) * 3` instead.

Never assume previously delivered scripts have been executed.

Never treat a prepared test as an executed test.

### Repository references

- [README](README.md)
- [Documentation index](docs/INDEX.md)
- [Current project status](docs/PROJECT_STATUS.md)
- [Quality requirements](docs/QUALITY.md)
- [Engineering roadmap](docs/ROADMAP.md)
- [Repository maintenance](docs/MAINTENANCE.md)
- [Reader capabilities](docs/reader/capabilities.md)
- [Reader verification](docs/reader/verification.md)
- [Engineering audit](docs/audits/042-product-engineering-audit.md)
- [Reader-foundation sprint](docs/sprints/01-reader-foundation-and-trust.md)

### Next patch

The next numbered patch is **46**.

Its exact scope depends on the latest Android workflow evidence.

Prioritize verified failures and document integrity before introducing
new production features.

<!-- porto-patch: 44 -->

## Patch 44 - Reader integrity and bounded resource foundation

Reviewed source revision: c8099747eb630389b84e1105ee12b7d8e46e662a.

This patch groups related reader foundation work. It does not certify
completion of Sprint 01 or authorize production engine migration.

### Baseline evidence

The owner supplied a successful manual debug summary for build 22:

- :app:assembleDebug succeeded.
- :core:model:test and :app:testDebugUnitTest succeeded.
- The combined lint and detekt invocation succeeded.
- Release runtime dependency resolution succeeded.
- APK minSdk 30, targetSdk 36, debug version 0.9.0-beta-debug (22).
- The reported APK permission was the application-specific receiver permission.
- 16 KB alignment reported OK.
- Placeholder application identity and empty certificate fields remain.
- The pasted summary did not identify the exact workflow commit or test totals.
  The subsequent source context established c809974 as the pushed baseline.

None of these results are evidence for patch 44.

### S01-04 - Room snapshot integrity

- Room transactions serialize related metadata changes.
- Snapshot retirement occurs after successful database commit.
- Only private UUID snapshot keys are eligible for retirement.
- Live references are checked before deleting a redundant snapshot.
- Incoming full identities and existing candidate snapshots are validated.
- The oldest document identity and position survive a full-content merge.
- User pin state is retained across merges.
- Position and user pin updates use targeted SQL.
- Automatic pins remain independent of user pins.
- The existing 1 GiB BridgePolicy cap is retained.
- The older DECISIONS description of 1.5 GB conflicts with SPEC and code.
- Missing snapshot references can be reconciled without deleting metadata.
- Library identity uses URI within the LIBRARY document kind.
- Changed library content resets reading progress.
- QUICK identities do not permanently collapse independent opens.

Conservative deviation: QUICK matches remain separate until full identity
is available. This avoids irreversible false merges at the cost of temporary
duplicate rows. A fingerprint mismatch counter is still pending.

Room entity layout, database version and exportSchema remain unchanged.
No destructive migration is introduced.

The repository has not been connected to the interim production viewer.

Remaining recovery work: ownership-aware cold-start orphan reconciliation,
retirement retry after process death, active snapshot lease tracking and
reviewed schema artifacts from the KSP build.

### S01-05 - Bounded ingestion foundation

- Shared bounded header reads handle short reads and invalid zero-byte reads.
- Stream copies enforce limits before writing and preserve SHA-256 streaming.
- Snapshot output is flushed, synced, closed and then renamed.
- Free-space reserve and wrapped ENOSPC checks are applied.
- Private snapshot temporary files have unconditional cleanup paths.
- The experimental ingestor no longer opens a second provider stream to hash
  a small document and no longer uses unbounded readBytes.
- Known-size eligible experimental ingestion spools from the inspected stream.
- Experimental text ingestion creates a durable bounded private snapshot.
- Active sharing has a 512 MiB hard limit and cancellation checkpoints.

Incomplete: the experimental ingestor is intentionally not Hilt-bound to
DocumentIngestor. It is not a fast asynchronous production implementation.
Persisted grants, unknown-size pipe lifecycle, progress UI, timeout fallback,
application-scope snapshots and seekable FileSource remain pending.

The interim public-copy path still exists. It can reopen a source after a
failed public copy and may publish a copy before complete format validation.
Approval is still required before replacing automatic public history copies
with private snapshots. No shared-file deletion was reintroduced.

### S01-06 - Reader routing and resource safety

- Shared format sniffing now rejects compound spreadsheets disguised as CSV.
- Ordinary ZIP archives are not treated as confirmed EPUB files.
- PDF signature recognition takes precedence over misleading filenames.
- Existing Office extraction remains reachable through an explicit interim
  compatibility adapter. The original scope discrepancy remains unresolved.
- Binary checks and text charset detection are shared.
- Markdown and HTML remain plain source.
- FB2 is no longer advertised as an internally rendered format.
- Text virtual-line splitting handles CRLF and surrogate boundaries.
- PDF rendering has a three-million-pixel per-page limit.
- PDF renderer ownership and failed-open cleanup were tightened.
- PDF signing checks cancellation between pages and releases bitmaps.
- Office and EPUB archives receive expansion checks and bounded entry reads.
- XML iteration enforces the existing maximum depth.

The active text reader remains a bounded 2 MiB preview. It is not yet the
streaming indexed production engine. The PDF budget is per bitmap, not a
complete aggregate memory budget. Device quality and performance are pending.

See docs/reader/capabilities.md for the actual compatibility inventory.

### S01-07 - Measurements and verification

- tools/reader_fixtures.py creates deterministic synthetic fixtures on demand.
- docs/reader/verification.md records the measurement and retention protocol.
- Manual debug now builds the instrumentation APK, reports JVM XML totals
  and enforces the existing permission allowlist on the built debug APK.
- Manual-only trigger policy is unchanged.
- No release workflow, permission, dependency or SDK change.

New suites:

- ReaderFoundationTest: routing, bounded reads, copy limits, charset,
  fingerprint, storage reserve and virtual-line regressions.
- ReaderResourceTest: PDF budgets, compatibility routing and sharing.
- ArchiveSafetyTest: bounded archive reads and expansion rejection.
- SnapshotIntegrityTest: real Room operations with isolated test storage.
- OfflineManifestTest: runtime manifest permission inspection.

Instrumented tests are compiled by the debug workflow, not executed there.

### Acceptance status

Android compilation, JVM execution, instrumentation execution, lint, detekt,
APK permission enforcement, real providers, device performance and visual
acceptance for patch 44: UNVERIFIED.

PENDING_HUMAN_REVIEW:

1. Run Android debug on the patch 44 commit and inspect the full summary.
2. Execute the instrumentation suite on disposable Android devices.
3. Verify signed export retention using isolated synthetic documents.
4. Verify cancellation against real provider pipes.
5. Decide the public-copy migration and existing Office compatibility policy.
6. Review performance measurements before reader UI or engine migration.

The HIGH distribution hold remains until retention is verified on a device.
Do not test destructive scenarios against irreplaceable documents.

S01-08 production design work was not started. Existing visual tokens and
layout remain unchanged pending the required human review.

<!-- porto-patch: 43 -->

## Patch 43 - Reader safety and session isolation

Reviewed source baseline: 6e18d6a.

The owner approved grouping Sprint 01 tasks S01-01 through S01-03.
This patch is a safety implementation slice, not acceptance of every
remaining ingestion, lifecycle or device requirement.

### S01-01 - Permanent export protection

- Recent history owns metadata, never public document deletion.
- Clearing, removing and evicting entries does not delete files.
- Failed reopening does not delete shared documents.
- Public MediaStore storage is append-only.
- Only the pending row created by the current write may be discarded.
- Publication requires exactly one updated MediaStore row.
- No public folder enumeration or automatic shared-file pruning.
- Existing public copies and legacy unknown files are preserved.
- Cleanup is restricted to recognized private reader workspaces.
- Bytes are counted only after successful deletion.
- Cleanup wording updated in RU and EN.

Tradeoff: old shared copies can accumulate. The unused legacy preferences
index remains untouched. Do not reintroduce shared-file pruning.
Private managed snapshots require a separately approved migration.

### S01-02 - Incoming documents

- Validate content scheme and provider authority before provider access.
- Resolve all own provider authorities, including compound declarations.
- Reject malformed and ambiguous authorities.
- Preserve incoming intent flags.
- Safely handle inaccessible metadata and malformed provider results.
- Protect the top-level opening operation against provider failures.
- Detect binary data in text candidates and offer external fallback.
- Handle the first stream of SEND_MULTIPLE.

Remaining work: persistent EXTRA_TEXT ingestion and the remaining
SEND_MULTIPLE attachment list require the document ingestion layer.
The current fallback still may reopen a transient stream after a failed
public copy. Complete single-consumption ingestion in S01-05.
The current implementation is not full SPEC section 7.2 acceptance.

### S01-03 - Session resources

- Unique private PDF, Office and signing work files.
- Distinct share directories for separate recipient operations.
- Latest-request checks for reader state and buffered events.
- Cancel replaced reader, sharing and signing jobs.
- Release replaced PDF renderers on the injected IO dispatcher.
- Bounded PDF work-file copies, maximum 512 MiB.
- Failed or cancelled managed copies remove their own incomplete files.
- Current-process managed workspaces are excluded from cleanup.
- Earlier-process work files expire after one hour; managed share directories expire after seven days.
- No recursive cleanup of the full application cache.

Remaining work: provider-level cancellation of blocked native reads,
complete renderer internals and signing cancellation instrumentation,
and bounded sharing are not claimed by this patch.
A delayed event may also require additional UI lifecycle testing.

### Verification status

The owner supplied successful Android debug output for 65dae00,
not the reviewed source revision 6e18d6a. The reported run showed
assembleDebug, core model tests, lint and detekt success. The application
identity remains a placeholder; certificate fields were blank.
Do not transfer that result to this revision.

New app JVM suite: ReaderSafetyTest.
Manual debug workflow now requests :app:testDebugUnitTest alongside
the existing :core:model:test task.

Android compilation, JVM execution, lint, detekt, APK permissions,
real providers and device acceptance: UNVERIFIED until fresh evidence.

PENDING_HUMAN_REVIEW:

- Disposable signed PDF survives clear history, eviction, cleanup, restart, failed reopening and repeated signing.
- Legacy unknown shared files remain byte-for-byte unchanged.
- Rapid PDF, Office, text, share and signing transitions.
- Revoked grants, incomplete metadata and malicious intent fixtures.
- Active session cleanup and recipient access after another share.

The HIGH distribution hold remains until retention is verified with
isolated disposable fixtures. Never test destructive scenarios with
the owner's irreplaceable files.

Use the next patch number from the state line at the top of this file.
Complete outstanding safety acceptance before unrelated feature work.

The patch 42 notes below are retained as historical audit context.

<!-- porto-patch: 42 -->

## Current priority - Reader Foundation and Trust

Patch 42 is a documentation-only engineering audit and sprint plan.

Read these before the next runtime patch:

- Product and engineering audit
- Sprint 01

HIGH - distribution hold: signed PDF exports and ordinary history
copies share a public folder. History clearing, eviction, failed-open
cleanup and pruning have deletion paths without a reliable permanent
export classification. See audit A-01.

Preserve existing shared documents. Do not run destructive tests
against the owner's documents.

The next proposed runtime patch is permanent export protection.
Obtain owner acknowledgment of the HIGH finding before remediation.

The current code also differs from the original SPEC in its Office
support, public copies, HTML source handling, signature functionality
and visual implementation. Resolve scope discrepancies explicitly.

The earlier statement that the project has never compiled is historical:
later patch notes record successful debug APK assembly. A fully green
workflow for the current revision remains UNVERIFIED.

The latest reader remains interim. Room, FileSource and the complete
engine-based reading lifecycle are not integrated.

The findings and sprint instructions are based on static source review.
No current Android build, device test, performance measurement or
visual acceptance is claimed by this patch.

The older notes below are retained as history. The audit and current
sprint take precedence over the old next-step list where they conflict.

## In one paragraph

Porto is an offline Android document viewer. The Android project was generated by Grok Build and **has never
compiled**; the first CI runs are the first real compile, so failures are expected and are being fixed one at a time.
The Compose shell shows a home screen and an **interim** text viewer. The real engine-based viewer is not wired.
The app is **not signed yet** (no keystore, no secrets). Workflows are manual-only.

## State

| Area | State |
|---|---|
| Core modules (model, io-api, data, designsystem) | Written. `:core:model` has unit tests. |
| Engines (text, PDF, rich text) | Written, **not wired to the UI**. |
| App shell | Home screen + interim viewer (`app/.../ui/ViewerViewModel.kt`, `ViewerScreen.kt`). |
| CI | `debug.yml`, `release.yml`, both manual. **No green run yet.** |
| Signing | Wired in Gradle and the release workflow. No release keystore created yet. Optional stable debug key (`make-debug-keystore.sh`). |
| Store listing | Drafts in `android/docs/store/` (icon `icon-512.png` added in patch 20). |

## CI findings so far (from the owner's pasted logs)

1. `setup-android` action failed on package `tools` -> replaced by the runner's own SDK (patch 5).
2. `sdkmanager` could not find `platforms;android-37` (the package is `android-37.0`), and the Gradle AAR check says
   Compose 1.13.0 requires `compileSdk` 37.1 or later -> `compileSdk` 37.1 via
   `compileSdk { version = release(37) { minorApiLevel = 1 } }` (patch 6). Sources: developer.android.com
   (Android 16 QPR2 SDK page for the DSL), AndroidDagashi 2026-11-22 (Compose 1.13 needs 37.1).
   The package `platforms;android-37.1` exists (verified in Codespaces: `~/android-sdk/platforms/android-37.1`).
3. `check-deps.sh` reported a denied dependency. It was a **false positive**: the pattern `tink` matched
   `builtInKotlin` (case-insensitive) in a Gradle warning that lands in the same output file. Patch 7 checks only
   dependency-tree lines and uses `com.google.crypto.tink`. The real release classpath had no denied library.
4. In CI `:core:model:test` passes. `lint` and/or `detekt` fail; the details have not been seen yet. The debug
   workflow now puts the Gradle failure text in the run summary. `android.builtInKotlin=false` prints a harmless
   deprecation warning.
5. Patch 8 fixed what the first full CI log showed: `values-en/strings.xml` had apostrophes as `&#x27;`
   (AAPT2 error "Can not extract resource") and a stray `\n`; `detekt.yml` had a `formatting` key although
   detekt-formatting is not applied; `:core:io-api` had no `javax.inject` dependency and an unused coroutines
   import. **UNVERIFIED** until a green run: more compile errors in `:core:data`, the engines and `:app` are
   likely (they were skipped after the first failure), and detekt may now report real findings.
6. Run 8 after patch 8 still failed in `:engine:richtext:compileDebugKotlin` (Internal compiler error),
   `:engine:code:compileDebugKotlin` (Compilation error), `:core:data:kspDebugKotlin` (PROCESSING_ERROR) and
   detekt (7 weighted issues). The error text was not in the pasted log. Patch 9 makes the run summary show it;
   nothing is fixed blind. Next: read the summary of the next run, then patch 10.
7. Run 9 showed the real errors (fixed in patch 10, **UNVERIFIED** until the next run): KSP could not resolve
   `SpoolDirs` in `DocumentRepository` (missing import); `android.icu.text.CharsetDetector` does not exist in the
   SDK (text engine now guesses UTF-8 / windows-1251 with the JDK); the Compose compiler plugin was applied to
   `engine:richtext` and `engine:pdf` without any Compose runtime. The 7 detekt findings were still not visible
   (the summary filter did not match detekt's line format); the next run's summary should list them.
8. Run 10: debug APK builds. Only detekt failed (7 findings, all NestedBlockDepth, ComplexCondition,
   LoopWithTooManyJumpStatements, CyclomaticComplexMethod in pre-compile generated code). Patch 11 excludes those
   files per rule instead of refactoring blind. **UNVERIFIED** until the next run.

9. **Debug APK rejected by the Google security check (reported 2026-12-05, patch 21).** The exact dialog text was not
   available, so the cause is **UNVERIFIED**. What the repository shows: (a) `porto.applicationId` is still the example
   `org.yourname.porto`, so the debug package is `org.yourname.porto.debug`: not registered with Google; (b) the debug
   workflow signed with the key the Android Gradle plugin creates on the fresh runner, so every run had a different
   signer (no update over the old install, nothing to register); (c) the release workflow only flagged `com.example.*`,
   so the `org.yourname.*` placeholder passed unnoticed. Google's developer verification (enforced since 2026-09-30 in
   Brazil, Indonesia, Singapore and Thailand, global in 2027) blocks installs of unregistered packages on certified
   devices there; `adb install` and a one-time advanced flow are exempt (developer.android.com/developer-verification,
   read 2026-12-05). Patch 21: stable debug key (`make-debug-keystore.sh`, secret `PORTO_DEBUG_KEYSTORE_B64`),
   `apk-doctor.sh` table in every debug and release run summary (application id, targetSdk, debuggable, signer, 16 KB
   alignment, permissions), placeholder warnings. **Still to do by the owner:** pick the final application id, send the
   exact text or a screenshot of the failing dialog plus the table from the next debug run, and register
   `<id>` and `<id>.debug` with the debug and release certificate fingerprints (a free limited-distribution account
   needs no ID check and covers up to 20 devices).

10. **Debug run #15 (patch 23).** `:app:assembleDebug` succeeded and `:core:model:test` passed. detekt failed with one
    finding: `ShareFile.kt:17:18 MatchingDeclarationName` (the only top-level type, `ShareEvent`, did not match the file
    name). Patch 23 moves it to `ShareEvent.kt`. **UNVERIFIED** until the next run. The pasted summary did not show lint
    on its own or the gates (`ui-literals`, `cjk-check`, `check-deps`). The APK facts table showed an empty signer and
    certificate SHA-256 although the APK is signed (scheme v2): the cause is **UNVERIFIED** (the `apksigner` output was not
    seen). The application id is still the placeholder `org.yourname.porto.debug`.

## Local iteration loop (not used by the owner)

The owner builds only through GitHub Actions (`debug.yml`). Ask for the run summary or the failing step, not
for local Gradle output. The commands below are reference only.

```bash
bash android/scripts/setup-android-sdk.sh && source ~/.bashrc
cd android
./gradlew :core:model:test :app:assembleDebug --stacktrace 2>&1 | tail -80
```

Paste the **whole** failing output to the agent. Or run a patch with `--build` to include this in its checks.

## Packing the repo with Repomix

```bash
bash tools/pack.sh        # app, docs, CI  -> <repo>/repomix-output.xml (git-ignored)
bash tools/pack.sh web    # also web-preview/
```

Repomix writes into the **current directory**, so always run it through `tools/pack.sh`, which switches to the
repo root. Run from `~` it packs the whole home folder including `~/android-sdk` (131 MB). The Android SDK lives
in `~/android-sdk`, outside the repo, and is never committed.

## Releasing (when CI is green and signing is set up)

GitHub > Actions > **Android release** > Run workflow. Leave **version** empty: the next version is chosen from the
latest tag (**bump**, default `patch`: `0.9.1-beta` > `0.9.2-beta`). Or type a version, for example `0.9.1-beta`.
Or from Codespaces: `bash tools/release.sh` (latest tag and the next versions), `bash tools/release.sh beta --dry-run`,
`bash tools/release.sh beta`. It checks the version, needs a clean pushed `main` and the GitHub CLI `gh`.
It creates tag `v0.9.1-beta` and a Release with `porto-0.9.1-beta.apk`, its `.sha256`, and a table with the package
name, APK SHA-256 and signing certificate SHA-256. Version name = input, version code derived from it (`android/scripts/release-version.sh`, always higher than every earlier tag),
versions containing `-` are marked pre-release. The workflow refuses an existing tag, an invalid version, and
(for stable versions) the placeholder application id.

## Signing: not done yet

Follow `docs/SIGNING.md`. What the owner edits: the application id (`porto.applicationId` in
`android/gradle.properties`, currently `org.yourname.porto`, which still looks like an example: confirm it is final), name and country at the
`make-keystore.sh` prompts, and saves the generated password plus a backup of the keystore. Four repository secrets:
`PORTO_KEYSTORE_B64`, `PORTO_KEYSTORE_PASSWORD`, `PORTO_KEY_ALIAS`, `PORTO_KEY_PASSWORD`.

**Play Protect:** a signed APK installs, but Play Protect can still show a scan prompt for sideloaded apps. Google's
developer verification (enforcement began 2026-09-30 in Brazil, Indonesia, Singapore and Thailand; global in 2027)
links a package name and signing key to a developer account. Register the package and the certificate SHA-256 from
the release notes in the Android Developer Console once the id and key are final. Never change the key afterwards.

## Known gaps

1. **Engine-based viewer not implemented.** Missing: ingest (`DocumentIngestor` has no Hilt binding), engine
   selection, history (Room), reader UI per engine, search, appearance settings, settings/about/beta-report screens.
   `web-preview/` shows the intended UI. Do this only after `debug.yml` is green, in slices, starting with text and
   Markdown. The interim viewer is then deleted.
2. **Interim viewer:** plain source only, first 2 MB, no Markdown/HTML rendering. PDF, EPUB, FB2 go to another app.
3. **HTML** is not a format in the model or engines; the interim viewer shows it as source text.
4. **Application id** is `org.yourname.porto` (see Signing). Confirm it is final: the release workflow only
   flags `com.example.*` as a placeholder.
5. **Release build is not minified.** Enable R8 only together with a device test of the release APK.
6. **Intent filters** include `application/octet-stream`, so Porto is offered for unknown file types (intentional).
7. **Migrate to built-in Kotlin** (removes the AGP deprecation warning): separate task after green.
8. **detekt debt (patch 11):** per-file rule exclusions in `android/config/detekt.yml` (marked "Debt").
   Remove each exclusion when the file is refactored or deleted (`ViewerViewModel.kt` is deleted with the interim viewer).
9. **PDF (patch 13) is interim:** `PdfPages.kt` + `ViewerScreen.kt` use the platform `PdfRenderer`: no text selection,
   no search, no password-protected files (message only), no zoom at all (the two zoom buttons were removed in patch 25). The `engine:pdf` module (androidx.pdf
   beta) is still unused. Planned order: 14 DOCX/ODT text viewer, 15 history of the last 10 files (reopen from a
   saved URI), 16 guided "set Porto as default" button.
10. **DOCX/ODT (patch 14) is interim:** `OfficeDocument.kt`, `DocxReader.kt`, `OdtReader.kt`. Shows headings,
    paragraphs, bold/italic, bullets, tables as plain cells. No images, footnotes, headers, comments, colors, numbering
    formats (all list items get a bullet). Old `.doc`/`.xls`/`.ppt` and Google `.gdoc` link files are still handed to
    another app; Google Docs must be downloaded as .docx, .odt or .pdf. No unit tests yet (the readers use the Android
    XmlPullParser); add Robolectric or move the readers to a JVM module with kxml2 when the real engines are wired.
11. **History (patches 15, 28 and 30) is interim:** `HistoryStore.kt` keeps address, name and time of the last 10 files in
    SharedPreferences (JSON). Every opened file is copied into `Documents/Porto-files` (`PortoFiles.kt`, through MediaStore,
    no permission, at most 100 MB per file) and the entry holds the address of the copy; older entries and files over the
    limit keep the original address, which needs a persisted read permission. Copies of dropped, failed and cleared
    entries are deleted. The folder is visible in file managers and to other apps with storage access; after a reinstall
    the app can no longer see or delete its old files. **UNVERIFIED on a device:** MediaStore insert and read-back of
    non-media files, the MIME type of `.md` and `.fb2`.
    **UNVERIFIED on a device.** No per-entry delete, no search yet. The real viewer should move this to Room
    (`DocumentEntity` already exists in `core:data`) and drop `HistoryStore`.
12. **Default viewer (patch 16):** `DefaultApps.kt`, `DefaultAppScreen.kt` (a page reached from Settings since patch 27; it was a dialog). Android only allows the default to be chosen in its
    own "open with ... Always" window, per file type; the page guides to it and shows the app that holds the default.
    Defaults are per MIME type: a file manager that sends another type (for example `application/octet-stream` for .md)
    is not covered. **UNVERIFIED on devices** (manufacturer variants of the system window and of "Open by default").
    The manifest now lists DOCX and ODT; before patch 16 Android never offered Porto for them.
13. **Header and selection (patch 17):** `ViewerScreen.kt` fades the top bar out while it hides and
    `MainActivity.kt` draws an opaque strip over the status bar. The cause of the title riding onto the status bar
    was not reproduced (**UNVERIFIED on a device**). Text files use one `SelectionContainer` around the list, with
    lines grouped in blocks (40 lines or about 8000 characters); a selection can only span blocks that are on screen
    at that moment. DOCX/ODT were already selectable.
    PDF pages are images: no selection until the PDF engine is wired.
14. **Look and feel (patch 18):** `core/designsystem/.../Tokens.kt` holds the radius and border tokens, `PortoShapes`
    (pill for buttons, 16 dp smooth corner for grouped containers), and `PortoButton` / `PortoOutlinedButton` /
    `PortoTextButton` (press 0.97, hover 1.02, 120 ms ease-out, focus ring, still when system animations are off).
    Every text role now uses Inter (before, buttons, titleMedium, bodySmall used the system font). `outlineVariant`
    was added to `Palette` (it was missing: the table borders used the Material default). The smooth corner is a
    cubic approximation, not a true superellipse. The history list is one grouped container with hairline dividers.
    No Material 3 Expressive API is used (they are `@ExperimentalMaterial3ExpressiveApi`). **UNVERIFIED: not compiled,
    not seen on a device.**
15. **Share (patch 19):** `ShareFile.kt` copies the opened file to `cache/shared/<name>` and shares it through the existing
    FileProvider (`${applicationId}.reports`) with `ACTION_SEND` + `createChooser`; Porto is excluded from the list.
    `ViewerState` now carries the source `Uri`. Gaps: the copy stays in the cache until the next share or until Android
    clears the cache; a half-hidden top bar still receives taps (same as the Back button); very large files are copied
    whole. **UNVERIFIED: not compiled, not tested on a device** (check a PDF, a DOCX and a Markdown file in Gmail,
    Telegram and "Save to Files").
16. **App icon (patch 20):** redrawn as vectors from the owner's reference picture (not a pixel copy): `ic_launcher_foreground.xml`
    (gradients via `aapt:attr`), `ic_launcher_monochrome.xml`, background color `ic_launcher_background` = #FFF3E0.
    Artwork is scaled to 95 percent inside the 108 dp canvas to stay in the 66 dp safe circle. The 512 px Play icon was
    rendered from the same shapes, so it may differ slightly from the vectors. **UNVERIFIED on launchers:** check a
    round mask, a squircle mask and a themed (monochrome) icon on a real phone.
17. **CI (patch 21), all UNVERIFIED until run:** action majors checked on 2026-12-05: `actions/checkout` v6 (v7 exists, not adopted:
    release notes not read), `actions/setup-java` v5 (v6 is still in development on its `main`), `gradle/actions/setup-gradle` v6 with
    `cache-provider: basic` (v6 default caching is proprietary), `actions/upload-artifact` v6 (v7 exists, not adopted),
    `actions/attest-build-provenance` v4. Dependabot is not configured on purpose (its runs would break "manual only").
    Provenance needs a public repository (private ones need GitHub Enterprise Cloud); the step is skipped otherwise.
    `release-version.sh` was run locally against sample versions and tags; `apk-doctor.sh` only against mock tools.
    Suggested first runs: `Android debug`, then `Android release` with `dry_run` on.
18. **Docs (patch 22):** `docs/SPEC.md` was not changed (design document; it does not list the share button or the new icon).
    The store listing drafts still name FB2 and EPUB as supported, which is true only after the engines are wired.
    `android/README.md` no longer claims the application id is `com.example.viewer`; `gradle.properties` says `org.yourname.porto`.
19. **Docs (patch 24):** still open, not changed on purpose: `docs/SPEC.md` (no share button, no new icon), the store
    listing drafts (FB2 and EPUB listed as supported), the last paragraph of `android/docs/BUILD_REPORT.md` (describes the
    browser preview as the full reader), and `android/scripts/apk-doctor.sh` (empty signer fields, finding 10).
20. **Docs (patches 25 to 28):** `docs/SPEC.md` and `android/docs/store/*` do not yet mention the settings screen, the color
    schemes or the Porto-files copies. The data-safety draft should say that opened files are copied into the shared folder
    `Documents/Porto-files` (other apps with storage access can read it) and never leave the phone. **UNVERIFIED:** I have not read those files.
21. **PDF signing (patch 33) flattens the file.** The platform cannot edit a PDF, so `PdfSigner.kt` renders every page to an
    image (about 144 dpi) and writes a new PDF with the signature drawn on its page: the copy looks like the original but its
    text cannot be selected or searched, and large scans grow. The original is never changed (the copy is `<name>-signed.pdf`
    in `Documents/Porto-files`). It is a picture of a signature, not a digital or qualified electronic signature. Better
    route, **UNVERIFIED**: `androidx.pdf` (already in `engine:pdf`, 1.0.0-beta01) has `EditablePdfDocument.applyEdits` with a
    `StampAnnotation` and `createWriteHandle()`, which would keep the text; the API is experimental and needs the PDF
    sandbox service, so it must be tried on a real device first. Limits: 300 pages, 100 MB.
22. **Signature crash (patch 34), UNVERIFIED until a device test.** Cause from the pasted stack trace: `latest.last()` in
    the drag handler ran before Compose had redrawn with the new stroke. The fix keeps the stroke locally and cannot
    throw on an empty list. No logging system was added: the trace named the line. Not compiled, not tried on a phone.
23. **My Files (patch 35), UNVERIFIED: not compiled, not tried on a phone.** The button sends `ACTION_VIEW` for the document
    `primary:Documents/Porto-files` of the external-storage provider with the folder MIME type; on failure it opens the
    system picker with `EXTRA_INITIAL_URI` on that folder. Manufacturer file managers may ignore the folder or refuse the
    intent: check one Pixel-like and one Samsung phone. **Known flaw:** a file opened from that folder reaches Porto with
    an address that `PortoFiles.isOwned` does not recognise, so it is copied again (a second copy with a number in the
    name; Clean removes unused copies). Fix later by recognising `primary:Documents/Porto-files/...` ids.
24. **EPUB (patch 36), UNVERIFIED: not compiled, no real book tried.** `OfficeReader` sends a zip with
    `META-INF/container.xml` to `EpubReader`: OPF spine order, each XHTML chapter through `XhtmlReader` (platform
    `XmlPullParser`). The DOCTYPE is cut out and about 35 HTML entity names are mapped to numbers (the platform parser
    cannot load the XHTML DTD); other names are dropped. Chapters must be UTF-8 (UTF-16 chapters are skipped as
    damaged). `nav`, `svg`, `math`, `script`, `style` and images are skipped. Limits: 8 MB per chapter, 120 MB total.
    Test with an EPUB 2 and an EPUB 3 book, one with a table, one with a footnote chapter. A reading position,
    a table of contents and images need the real engine (`EpubBlocks.kt`, known gap 1).
25. **CI (patch 37), UNVERIFIED until a run; supersedes the version list in item 17.** Checked 2026-12-07 on the actions'
    release pages and READMEs (through search excerpts, not every full release page): `actions/checkout` v7 (v7.0.0 of
    2026-06-18; new: refuses fork-PR checkouts under `pull_request_target`/`workflow_run`, ESM; no effect on manual runs),
    `actions/setup-java` v6 (README names it the latest stable; ESM, checksum checks), `actions/upload-artifact` v7 (Node 24,
    ESM, optional single-file upload, default unchanged), `gradle/actions/setup-gradle` v6 (still the current major;
    `cache-provider: basic` kept), `actions/attest-build-provenance` v4 (now a wrapper over `actions/attest`; kept, `actions/attest`
    is the new-work recommendation). `release.yml` had no link to the debug build before this patch either: no `needs`, no
    `workflow_run`, no debug APK; the patch only records that and checks it. Both workflows stay manual-only.
26. **Release helper (patch 38), UNVERIFIED on a real run.** `tools/release.sh` never creates a tag itself: the manual
    release workflow does. Without `gh` it prints the version to type into Actions. Codespaces may need `gh auth login`
    if the built-in token cannot start workflows. The version in `gradle.properties` (`0.9.0-beta`) is only for local builds.
27. **Automatic version (patch 40), UNVERIFIED on a run.** `Resolve version` calls `release-version.sh next <bump>` when the
    input is empty, then the normal `check` (tag unused, code higher than every tag). Two runs started at once could
    pick the same version; the `release` concurrency group queues them and the second fails at the tag check.

## Next steps, in order

1. Start `debug.yml`; read the run summary (including the APK facts table); fix compile errors one by one.
   Patches 11 to 22 have never been compiled or run (**UNVERIFIED**); patches 19 and 20 touch Kotlin and resources.
2. After patch 23 start `debug.yml` again: detekt should now be green. Lint and the gates have not been seen
   on their own yet (unit tests already pass).
3. Signing per `docs/SIGNING.md`, final application id.
4. Run **Android release** with `0.9.1-beta`; install the signed APK on a real device.
5. Register the package and fingerprint with Google.
6. Wire the engine-based viewer (known gap 1).

## Gotchas

- `android.builtInKotlin=false` together with the `kotlin-android` plugin works but warns.
- `compileSdk` 37.1, `targetSdk` 36, `minSdk` 30. Release APKs must pass `zipalign -c -P 16` (16 KB pages).
- `gradlew` and `scripts/*.sh` must keep LF endings and the executable bit (`.gitattributes`, patch 1).
- Codespaces keeps files outside `/workspaces` only while the Codespace exists: back up the keystore elsewhere.
- Run Repomix only through `bash tools/pack.sh` (repo root). In `~` it packs the Android SDK.

## Patch history

| # | What it did |
|---|---|
| 1 | Backup, removed Grok scaffolding, moved the web prototype to `web-preview/`, `.gitignore`, `.gitattributes`, exec bits |
| 2 | `AGENTS.md`, `CHANGELOG.md`, `HANDOFF.md`, `README.md` |
| 3 | Room dependency fix, signing config, split debug/release workflows, versioning |
| 4 | GUI overflow fixes, interim text viewer, dark theme from first frame |
| 5 | Runner SDK step, dependency-gate diagnostics, signing helper scripts, PDF version docs fix |
| 6 | compileSdk 37.1, manual-only workflows, versioned release, docs and patch workflow |
| 7 | Dependency gate false positive fixed, Repomix config and `tools/pack.sh`, lint failure text in the run summary |
| 8 | First CI failures: values-en apostrophes, detekt `formatting` key, io-api dependencies, stray `\1` lines |
| 9 | CI diagnostics: `android/scripts/ci-summary.sh` puts compiler, KSP, detekt and lint lines into the run summary |
| 10 | Compile errors from run 9: `SpoolDirs` import, no ICU `CharsetDetector`, Compose plugin removed from pdf/richtext |
| 11 | detekt: 7 legacy findings excluded per file and rule in `config/detekt.yml` (debt, see Known gaps) |
| 12 | UI: Open file button at the bottom of the home screen; viewer top bar hides on scroll down |
| 13 | PDF opens in the interim viewer (PdfRenderer, zoom 1x-2x, page counter) |
| 14 | DOCX and ODT text opens in the interim viewer (own zip + XmlPullParser reader, no new dependency) |
| 15 | History of the last 10 opened files on the home screen (HistoryStore, SharedPreferences JSON) |
| 16 | "Set as default" guided dialog; DOCX/ODT added to the VIEW and SEND filters; `<queries>` for default lookup |
| 17 | Viewer: title bar fades while hiding, opaque status bar strip, selectable text in the text viewer |
| 18 | UI: design tokens, smooth card corners, tactile pill buttons, Inter for all text roles, outlineVariant |
| 19 | Share button in the viewer top bar (`ShareFile.kt`, `PortoIconButton`, `ic_share.xml`, FileProvider path `shared/`) |
| 20 | App icon: adaptive vector icon (foreground, monochrome, cream background), Play Store icon `android/docs/store/icon-512.png` |
| 21 | CI: composite setup action, workflows on current action majors, derived version code, release notes script, dry-run release, provenance, stable debug key, `apk-doctor.sh` |
| 22 | Documentation refresh: README, android/README, SIGNING, AGENTS, PROJECT_INSTRUCTIONS, store drafts |
| 23 | detekt: `ShareEvent` moved to `ShareEvent.kt` (MatchingDeclarationName, the only finding of run #15) |
| 24 | Docs: AGENTS (no local-first advice, file-name rule, runner rules), DECISIONS and BUILD_REPORT (application id), known gap 19 |
| 25 | PDF viewer: zoom buttons removed (the page counter stays) |
| 26 | Settings screen: theme (device, light, dark), color scheme (3 light backgrounds), indigo dark theme, `PortoSelect`; Default button moved into Settings |
| 27 | Set-as-default flow redesigned as a full page (no pop-up dialog) |
| 28 | Porto-files: opened files are copied into the app-private `Porto-files/` folder; the history points at the copy |
| 29 | Fourth color scheme: Porto Rooftops (terracotta) |
| 30 | Porto-files is now the public folder `Documents/Porto-files` (MediaStore, visible in file managers) |
| 31 | Settings: Clean button (cache and forgotten copies) with a progress animation and a counting result |
| 32 | Settings: draw and store a signature (transparent PNG, app-private); signature page |
| 33 | PDF viewer: sign a PDF (pen button, drag and resize the signature, confirm, save a signed copy) |
| 34 | Fix: signature pad crash (`List is empty` in `SignatureScreen.kt`), no new logging |
| 35 | Home screen: My Files button (`MyFiles.kt`, `PickFromPortoFolder.kt`) |
| 36 | EPUB opens in the interim viewer (`EpubReader.kt`, `XhtmlReader.kt`, shared `DocBuilder`) |
| 37 | CI: checkout 7, setup-java 6, upload-artifact 7; release.yml checked to be independent of the debug build |
| 38 | `tools/release.sh` (next version, checks, starts the release workflow) |
| 39 | Fix: detekt `ComplexCondition` in `EpubReader.kt` (patches 34 to 36 compile; the debug APK built) |
| 40 | Release: empty `version` = automatic next version (`release-version.sh next`, `bump` input) |
| 41 | CI: simpler `debug.yml` (no `run_checks`, no id step) and `release.yml` (one version check) |
| 42 | Product and engineering audit; Sprint 01 Reader Foundation and Trust; HIGH retention finding recorded |
| 43 | Reader safety: protect public exports, validate incoming documents, isolate reader workspaces and add regression tests |
| 44 | Transactional snapshot integrity, bounded reader I/O, format routing, PDF and archive safeguards, tests and fixtures |
| 45 | Premium reader design review, project presentation, documentation, quality criteria and engineering handoff |
| 46 | Refactor PDF signing and snapshot validation to reduce nesting |
