 AI-FIRST TECHNICAL SPECIFICATION: Порто (Porto) — BETA BUILD

Version: 2.0 (supersedes v1.x brief) · Status: READY FOR EXECUTION · Scope: build up to the beta gate, then STOP

Deliverables: viewer-codebase.zip (full compilable, tested codebase), BUILD_REPORT.md, DECISIONS.md, docs/store/listing.{ru,en}.md, unsigned release APK (the beta artifact).


0. AGENT CONTRACT (READ FIRST, OBEY ALWAYS)

0.1 Role and objective

You are a senior Android engineer working in a test-first, evidence-first loop. Your objective: produce the complete beta codebase described in this document. The beta is an offline viewer for files that arrive in messengers and email, with a verifiable "no network access" property. Your job ends at the BETA-GATE (§14). No phase exists after it.

0.2 Authority order (when sources conflict, higher wins)

1. Tests (§11) — over everything below
2. Contracts (§6)
3. Security and no-network rules (§8)
4. Mechanism spec (§7)
5. GUI spec (§10)
6. Reference sketches (§12), always UNTESTED

0.3 Rules (IDs are cited in commits and in BUILD_REPORT)

| ID | Rule |
|---|---|
| R-01 | Generate everything from this document. Do not rely on memory for library APIs or versions; verify against docs/ref/, sources.jar, and live Maven resolution (§4). |
| R-02 | Phases run in order (§14). Per phase: Plan → failing acceptance tests → implement → run acceptance commands → conventional commit → next. |
| R-03 | A phase is complete only when its acceptance commands exit 0. Opinions are not gates. Never silently weaken a gate. |
| R-04 | Scope lock. Build exactly §1.3 "In scope". Items in Appendix A MUST NOT be implemented, stubbed, flagged, or "prepared for". No dead code, no placeholder enums, no unused strings. |
| R-05 | No network. The release APK has no INTERNET permission and no networking library (§8.2). No analytics, no crash SDK, no Billing, no ML Kit. |
| R-06 | Never run git push. Network traffic only for dependency resolution (hosts: dl.google.com, repo.maven.apache.org, plugins.gradle.org). |
| R-07 | No color literals (Color(0x…)) or hard-coded user-visible strings outside core:designsystem / strings.xml. |
| R-08 | No CJK characters anywhere in generated text (scripts/cjk-check.sh). |
| R-09 | Use try/catch, never runCatching, around code that can throw CancellationException. Dispatchers are injected (@IoDispatcher), never Dispatchers.IO inline. |
| R-10 | Honesty: never claim a command ran, a test passed, or a fact is verified unless you have the output. Unverified claims carry the label UNVERIFIED. |
| R-11 | Do not hard-code the package id in code or tests. Use BuildConfig.APPLICATION_ID / ${applicationId} so the placeholder identity can be renamed in one place. |
| R-12 | The beta artifact is the release artifact: the same release build type, same code, no flavor with different capabilities. |

0.3.1 Escalation table (ask vs decide)

| Situation | Interactive mode | Unattended mode |
|---|---|---|
| A §6 contract must change | STOP, write docs/proposals/NNN.md, ask | Record in DECISIONS.md, keep the contract, implement the workaround |
| New permission or dependency not in §3.4 | STOP, ask | Do not add. Find a path without it or mark the feature BLOCKED in BUILD_REPORT |
| Scope expansion is tempting | STOP, ask | Do not expand |
| Security finding HIGH | STOP | STOP (never continue past HIGH) |
| Permission gate fails with an unknown permission | STOP, ask | STOP |
| Fact in §4 turns out false | Record in docs/ref/, propose fix | Choose the conservative option, record in DECISIONS.md |
| Human checkpoint (P0, D1, sender matrix) | Produce artifacts, ask | Produce artifacts, mark PENDING_HUMAN_REVIEW, continue |
| 3 design-loop iterations fail to converge | STOP, show human | STOP |

0.3.2 Few-shot examples (follow these formats exactly)

DECISIONS.md entry
D-007 · M1a · 2026-xx-xx
Context: provider returned no mtime for Telegram test sender.
Options: (a) treat as volatile, (b) fingerprint by content.
Chosen: (b), per §7.3 (contract-compatible).
Reversible: yes. Evidence: docs/ref/provider-metadata.md

Test naming: fp_reopenFromChat_samePosition, ttl_extendsOnEveryOpen. Pattern: area_scenario_expectedOutcome. Signals and latches, never delay(); every blocking test is wrapped in withTimeout.

BUILD_REPORT phase row
| M1a | PASS | ./gradlew :core:data:testDebugUnitTest :app:connectedDebugAndroidTest | exit 0 | JVM 41 / instr 14 | log: build/reports/... |

Proposal file: docs/proposals/001-extractText-positions.md with sections Problem / Proposed change / Impact on contracts / Tests.

0.4 Phase template (every phase section in §14 follows it)

Goal → Inputs → Tests first → Tasks → Acceptance commands → Out of scope → Exit artifact.
At the end of every phase, run the self-check: (1) all acceptance commands exit 0; (2) scripts/check-permissions.sh and scripts/check-deps.sh pass; (3) no R-04 violations (git diff --stat reviewed against §1.3); (4) UI phases: UI-DoD (§10.9).


1. PRODUCT DEFINITION

1.1 What is built

Порто / Porto: an offline-first Android viewer for files that arrive as attachments (Telegram, WhatsApp, MAX, email, file managers). It remembers where you stopped. Compose-only, Gemini-style tonal UX (technique reference only: no logo, spark, name, or artwork).

The one scenario that defines the product (the "bridge"): a book/document arrives as a file in a messenger → one tap opens it in Porto → Porto remembers the place → the file is still available two weeks later.

1.2 Thesis, wedge, and hypotheses (all HYPOTHESES until the beta data says otherwise)

- Thesis (verifiable claim): Porto has no network access. Ads cannot exist, technically. The claim is "no network access", never "no permissions".
- Wedge versus free offline readers (ReadEra and others): (1) the absence of network is checkable by the user; (2) files from messengers open in one tap and are remembered; (3) non-book formats (TXT, LOG, JSON, XML, CSV, MD) get first-class handling.
- Market: RU-first. EN strings ship in the same artifact from day one; EN store listing is written in M4 (not deferred). The "no network" thesis is expected to resonate most with a global privacy audience.
- Explicitly NOT claimed anywhere (README, store text, UI):
  - "The vacuum created a paying audience" (hypothesis; four years without Play Billing equally may have trained people to use mods and free alternatives).
  - "FB2 is underserved by pretty readers" (disputed; ReadEra is free, ad-free, and works offline).
- Goal of this build: a portfolio piece with an income option, 2 months. The brief ends at the beta; no income mechanism is built.

1.3 Scope

In scope (beta):

| Area | Content |
|---|---|
| Formats | Text engine: TXT, LOG, JSON, XML, CSV, TSV (all as plain text, no table view). PDF. Richtext: MD, FB2, EPUB. |
| Library | History (Room) + one optional folder chosen via the system dialog (no storage permissions). |
| Bridge | Default-handler hint, 14-day snapshot TTL extended on every open, auto-pin of unfinished documents, content-fingerprint identity. |
| Beta kit | Local metrics, report as a file via the system Share sheet, in-app report prompts on day 8 and 15, survey chips, fake door "Слушать". |
| Trust | "No network access" gate in CI from M0; About/Privacy screen with verification steps. |
| Locales | RU + EN. |

Out of scope (do not build, see Appendix A): TTS, license keys, any payment code, AI, Billing, PRO, bookmarks, CSV table/sort, DOCX, XLSX, list-detail/adaptive panes, library export, RuStore SDK, F-Droid packaging.

Format policy: the store listing states the exact list: TXT, LOG, MD, JSON, XML, CSV, TSV, PDF, FB2, EPUB. Never "all formats". Never-implemented: PPTX, DJVU, ODT, RTF (and, in this beta, DOCX/XLSX): offer "Open in another app".

Distribution of the beta: unsigned release APK built by CI; the human signs it and hands it out as a file (Telegram, 30–50 people). Google Play is not used in this phase. Placeholder identity: name "Порто", package com.example.viewer, until the human provides a real one.


2. OPEN HUMAN DECISIONS (with defaults the agent MUST apply until answered)

| # | Decision | Affects | Default applied by agent |
|---|---|---|---|
| 1 | Jurisdiction and payout account | Whole payment contour (post-gate only) | Nothing in this build depends on it |
| 2 | Open source: yes/no | Licensing, F-Droid eligibility (open sources required; absence of proprietary SDKs alone is not enough). Open code makes the thesis verifiable end to end but turns future PRO into voluntary support | No LICENSE file; repo treated as private; generate THIRD_PARTY_NOTICES.txt regardless; keep zero proprietary SDKs so opening later is possible |
| 3 | Google Play role: free showcase without PRO, or skip | Distribution | Play not used in the beta |


3. FIXED TECHNICAL DECISIONS

3.1 Platform

minSdk 30 · targetSdk 36 · compileSdk 37 · AGP 9.2+ · Kotlin 2.x (K2) · JDK 21. All versions are UNVERIFIED hypotheses until M0 resolution (§4); if resolution fails, choose the nearest resolvable and record in DECISIONS.md.

3.2 Stack

- 100% Jetpack Compose, single Activity. Navigation 3 (stable). Material 3 Expressive (FloatingToolbar).
- Hilt + KSP. Coroutines/Flow.
- Room (exportSchema=true, schemas committed, fallbackToDestructiveMigration forbidden in release), DataStore Preferences, Coil 3 (core and compose only, no network artifacts).
- PDF: androidx.pdf:pdf-*:1.0.0-beta01 behind engine:api. Do not include pdf-ocr-playservices.
- Markdown: commonmark-java (+ GFM tables extension) → DocumentBlock. FB2: platform XmlPullParser → DocumentBlock. EPUB: ZipFile + OPF/NCX/nav parse; XHTML chapters via jsoup (HTML parser, string input only, never connect) → DocumentBlock.
- Charset: BOM → XML encoding declaration → android.icu.text.CharsetDetector (behind an interface; JVM tests use a fake).
- Screenshot tests: Roborazzi (record/verify). The standalone Google Compose screenshot plugin is deprecated; do not use it.
- Icons: Material Symbols as vector resources; not material-icons-extended.
- Font: Inter Variable (OFL, Cyrillic) bundled as a resource font. OFL text goes into notices.
- Lint: ktlint owns formatting; detekt with formatting rules disabled.
- Baseline Profiles + Macrobenchmark from M2.
- Background work: application-scope coroutines only. WorkManager is forbidden (it injects permissions and a boot receiver).

3.3 Modules

Initial (7): app, core:model (pure JVM), core:io-api (Android lib), core:data, core:designsystem, engine:api (Android lib), engine:code (text engine). Add only: engine:pdf (M2), engine:richtext (M3). Features live in app under feature.home, feature.viewer, feature.library, feature.settings, feature.beta. Metrics live in core:data.

3.4 Dependency allowlist and denylist (enforced by scripts/check-deps.sh)

Allowed groups: androidx.compose.* (BOM), androidx.activity, androidx.lifecycle, androidx.navigation3, androidx.core, androidx.room, androidx.datastore, androidx.pdf, androidx.profileinstaller and benchmark (M2+), androidx.window (size classes only), com.google.dagger:hilt, io.coil-kt.coil3:coil-compose and coil core, org.jetbrains.kotlinx (coroutines, serialization-json, collections-immutable), org.commonmark, org.jsoup, test libs (JUnit, Turbine, Robolectric, Roborazzi, androidx.test, Compose UI test).

Denied (build fails if present in releaseRuntimeClasspath): pattern okhttp|retrofit|ktor|coil.*network|firebase|play-services|com\.google\.android\.gms|mlkit|billingclient|crashlytics|analytics|androidx\.work|appsearch|tink.
Anything outside the allowed list requires escalation (§0.3.1).


4. FACT REGISTRY AND RECHECK RULE

Every entry is a hypothesis until rechecked. Recheck output goes to docs/ref/.md (command, raw output, verdict CONFIRMED / NOT CONFIRMED / PLAN B). Recheck owner: AGENT (technical, can be done from Maven/sources/devices) or HUMAN (policy and store rules; the agent only creates the template file).

| ID | Claim (as carried over, UNVERIFIED) | Owner | Recheck method | If false |
|---|---|---|---|---|
| F-01 | androidx.pdf 1.0.0-beta01 (date in v1 brief: 2026-08-26); five AARs with no jni/ or .so; render/read backported to minSdk 28 / ext<13; requires compileSdk 37 and AGP 9.2+ | AGENT | curl -s https://dl.google.com/dl/android/maven2/androidx/pdf/group-index.xml; download each AAR; unzip -l \| grep -E 'jni\|\.so' | SPIKE decides PLAN B (§14) |
| F-02 | FloatingToolbar is a stable API in the pinned material3 | AGENT | Release notes page + compile a sample | Use the nearest stable container; record |
| F-03 | Navigation 3 stable 1.0 | AGENT | Maven resolution + compile | Record; escalate |
| F-04 | Play target API 36 is required from 2026-08-31; 16 KB page size required from 2025-11-01 | AGENT | Official pages (cite URL and retrieval date) | Adjust targetSdk/ELF check |
| F-05 | SAF: persistable grants only from ACTION_OPEN_DOCUMENT (and tree); VIEW/SEND grants die with the receiving task; persisted-grant cap is 128 | AGENT (device test) + docs | Test on API 30 and 34 with real senders; read the cap from a constant, never hard-code it elsewhere | Keep LRU release logic, adjust the constant |
| F-06 | FileProvider by default returns only _display_name and _size, no mtime; for Telegram/email, "unknown metadata" is the main path | AGENT (device) | M1a real-senders test: log columns offered by each sender into docs/ref/provider-metadata.md | Fingerprint logic stays; fewer null paths |
| F-07 | Android does not let an app set itself as default handler; the user chooses in a system dialog (MIUI/HyperOS and One UI have their own dialogs) | HUMAN + AGENT | SPIKE matrix "shell × sender" (§14 SPIKE) | n/a |
| F-08 | INTERNET is not shown in the main permission list: "App info → Permissions → menu → All permissions" (wording varies by OEM) | HUMAN | Verify on Pixel, Samsung, Xiaomi; screenshots into docs/ref/ | Adjust About-screen steps |
| F-09 | Google Play requires its own billing to unlock features and forbids steering users to external payment; an off-store key in a Play build is a likely violation. Source links [[n]] from the earlier answer were not resolved | HUMAN | Read the current Payments policy; record URL and date | Affects post-gate document only |
| F-10 | RuStore billing/monetization rules, commission and payout numbers | HUMAN | UNVERIFIED, no numbers carried into this spec. Check: whether an off-store key is allowed, SDK requirements (a billing SDK may need INTERNET), moderation of no-network apps | Post-gate only; RuStore Billing only as a separate build |
| F-11 | Platform Ed25519 appeared only in API 33; at minSdk 30 use Tink or ECDSA P-256 (platform) | AGENT | Post-gate; not built now | Post-gate only |
| F-12 | TextToSpeech Voice.isNetworkConnectionRequired() exists and can filter voices | AGENT | Post-gate; not built now | Post-gate only |
| F-13 | WorkManager, many Google libraries, and androidx.core add permissions at manifest merge | AGENT | Inspect merged manifest/APK at M0; androidx.core adds ${applicationId}.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION (expected, allowlisted) | Gate catches the rest |

Removed from v1 registry: ML Kit GenAI facts (AI removed entirely).


5. ARCHITECTURE RULES AND OPEN FLOW

(Rules 1–9 restored from the damaged PDF by meaning.)

1. Dependencies point inward: app → engine:/core:; engine: → engine:api + core:; core:model has no Android imports.
2. Engines know nothing about UI. Mapping RichText → AnnotatedString exists only in engine:richtext.
3. DocumentSession is a resource owned by the ViewModel: never inside UI state, never @Immutable; released in onCleared and on navigation change (idempotent).
4. UI state is an immutable snapshot; composables are stateless with @Preview.
5. Dispatchers are injected via qualifiers.
6. Navigation key is ViewerKey(documentId) from Room. URIs never appear in navigation. Reading position is restored from Room.
7. The toolbar is capability-driven: unavailable capability = hidden button, never an error.
8. No network API anywhere (R-05).
9. After a snapshot exists, all reads use the local copy; the original URI is never reopened (one-shot pipes).
10. Compose stability via a compiler stability configuration file covering .core.model.; no @Immutable in core:model.

Open flow: intent/picker → DocumentIngestor.ingest (fast, Room row) → ViewerKey(documentId) → resolved FileSource (snapshot for TRANSIENT) → read header once → sniff across engines → engine.open → render. Navigation keys: HomeKey, ViewerKey, SettingsKey, FolderKey, BetaReportKey, AboutKey, DefaultHelpKey (all @Serializable).


6. CONTRACTS (NORMATIVE KOTLIN — DO NOT CHANGE WITHOUT HUMAN APPROVAL)

Imports omitted. Proposals go to docs/proposals/. Generics are restored here.

// ---- errors (core:model / engine:api) ----
sealed interface EngineResult {
    data class Ok(val value: T) : EngineResult
    data class Err(val error: EngineError) : EngineResult
}
sealed interface EngineError {
    data object PasswordRequired : EngineError
    data object PermissionRevoked : EngineError
    data object NotFound : EngineError
    data object Rejected : EngineError // own authority, non-content scheme, policy
    data class TooLarge(val limitBytes: Long) : EngineError
    data class InsufficientStorage(val needed: Long, val available: Long) : EngineError
    data class ZipBombDetected(val reason: String) : EngineError
    data class CorruptedOrUnsupported(val cause: Throwable? = null) : EngineError
    data class Io(val cause: Throwable) : EngineError
}
class EngineException(val error: EngineError) : Exception()

inline fun  engineCall(block: () -> T): EngineResult = try {
    EngineResult.Ok(block())
} catch (e: EngineException) { EngineResult.Err(e.error) }
catch (e: SecurityException) { EngineResult.Err(EngineError.PermissionRevoked) }
catch (e: FileNotFoundException) { EngineResult.Err(EngineError.NotFound) }
catch (e: CancellationException) { throw e }
catch (e: IOException) { EngineResult.Err(EngineError.Io(e)) }

// ---- engines (engine:api) ----
enum class Confidence { NONE, LOW, HIGH, EXACT }
interface DocumentEngine {
    val id: String
    fun sniff(header: ByteArray, name: String?, mime: String?): Confidence // pure, JVM-testable
    suspend fun open(source: FileSource, config: RenderConfig): EngineResult
}
data class RenderConfig(
    val fontScale: Float = 1f, val darkMode: Boolean = false,
    val invertPdfColors: Boolean = false, val lineSpacing: Float = 1f,
    val maxLineWidthDp: Int = 680,
)
data class DocumentMetadata(val title: String, val format: String, val sizeBytes: Long?, val pageCount: Int?)

sealed interface SessionCapability {
    interface Searchable : SessionCapability { fun search(query: String): Flow }
    interface Outlinable : SessionCapability { suspend fun outline(): List }
    interface Pageable : SessionCapability { val pageCount: Int; suspend fun jumpToPage(index: Int) }
}
interface DocumentSession {
    val metadata: DocumentMetadata
    val capabilities: Set // no StateFlow inside capabilities
    val initialPosition: ReadingPosition
    fun observePosition(): Flow
    fun progressOf(p: ReadingPosition): Float // pure, 0f..1f                         [R2]
    suspend fun release() // idempotent, IO-safe
}
inline fun  DocumentSession.capability(): T? =
    capabilities.filterIsInstance().firstOrNull()

data class SearchResult(val position: ReadingPosition, val preview: String, val ordinal: Long)
data class OutlineNode(val title: String, val position: ReadingPosition, val children: List)

@Serializable sealed interface ReadingPosition {                                     // [R9] @Serializable
    @Serializable data class Block(val blockId: Int, val charOffset: Int = 0) : ReadingPosition
    @Serializable data class Page(val index: Int, val offsetYFraction: Float = 0f) : ReadingPosition
    @Serializable data class Cell(val row: Long, val col: Int) : ReadingPosition // reserved; unused in beta, kept for contract stability
}

// ---- rich text block model (mapping to AnnotatedString lives only in engine:richtext) ----
data class RichText(val text: String, val spans: ImmutableList = persistentListOf()) {
    sealed interface Span {
        val start: Int; val end: Int
        data class Bold(override val start: Int, override val end: Int) : Span
        data class Italic(override val start: Int, override val end: Int) : Span
        data class Monospace(override val start: Int, override val end: Int) : Span
        data class Link(override val start: Int, override val end: Int, val url: String) : Span
        data class Highlight(override val start: Int, override val end: Int) : Span
    }
}
sealed interface DocumentBlock {
    val id: Int
    data class Heading(override val id: Int, val level: Int, val text: RichText, val anchor: String?) : DocumentBlock
    data class Paragraph(override val id: Int, val text: RichText) : DocumentBlock
    data class CodeBlock(override val id: Int, val language: String?, val code: String) : DocumentBlock
    data class Quote(override val id: Int, val text: RichText) : DocumentBlock
    data class ListItem(override val id: Int, val depth: Int, val bullet: String, val text: RichText) : DocumentBlock
    data class Image(override val id: Int, val sourceUri: String, val altText: String?, val aspectRatio: Float?) : DocumentBlock
    data class Table(
        override val id: Int, val previewRows: ImmutableList>,
        val totalRows: Long?, val modelRef: TabularRef?, // modelRef is always null in the beta
    ) : DocumentBlock
    data class ThematicBreak(override val id: Int) : DocumentBlock
}
data class TabularRef(val sourceId: String, val rowCount: Long?, val columnCount: Int)

// ---- identity (core:model, pure JVM)  [R5] ----
enum class FingerprintLevel { QUICK, FULL, VOLATILE }
object Fingerprints {
    fun quick(sizeBytes: Long?, header8k: ByteArray): String   // "q1::"
    fun full(sha256Hex: String): String                        // "f1:"
    fun volatile(): String                                     // "v1:", never equals another
    fun level(raw: String): FingerprintLevel
}

// ---- file layer (core:io-api) ----
interface FileSource {
    val uri: String; val displayName: String; val mimeType: String?
    val sizeBytes: Long?; val lastModified: Long?
    suspend fun peekHeader(bytes: Int = 8192): ByteArray
    suspend fun openBufferedStream(): BufferedInputStream // caller owns and closes
    suspend fun requireSeekableDescriptor(onProgress: (Long, Long?) -> Unit = { ,  -> }): ParcelFileDescriptor
    // PFD ownership transfers to caller (PdfRenderer closes it). Progress callback runs on an IO thread.
}
data class SpoolHandle(val key: String, val file: File, val sizeBytes: Long, val sha256Hex: String) // [R4] sha256 added
sealed interface SnapshotResult {
    data class Copied(val handle: SpoolHandle) : SnapshotResult
    data object TooLargeForSnapshot : SnapshotResult // normal path, not an error
}
enum class DocumentKind { LIBRARY, TRANSIENT }                                       // [R3]
enum class DocStatus { READY, COPYING, FAILED, ORIGINAL_ONLY }
data class IngestedDocument(val documentId: Long, val kind: DocumentKind, val status: DocStatus, val spoolKey: String?)
interface DocumentIngestor {
    suspend fun ingest(uri: Uri, intentFlags: Int): EngineResult // fast; no blocking copy
}

// ---- Room (core:data) ----
@Entity(tableName = "documents",
    indices = [Index("uri"), Index("lastOpenedAt"), Index("fingerprint")])           // [R6] non-unique
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val documentId: Long = 0,
    val uri: String, val kind: DocumentKind, val status: DocStatus, val spoolKey: String?,
    val displayName: String, val mimeType: String?, val sizeBytes: Long?,
    val sourceLastModified: Long?,
    val fingerprint: String,                                                         // [R5]
    val createdAt: Long, val lastOpenedAt: Long,
    val positionJson: String?,                       // ReadingPosition via kotlinx.serialization
    val progress: Float = 0f,                        // [R7] 0..1, from DocumentSession.progressOf
    val ttlExpiresAt: Long?, val pinned: Boolean = false,
    val autoPinned: Boolean = false,                                                 // [R8]
    val detectedFormat: String? = null,              // sniffed id: "txt","pdf","md","fb2","epub",...
)
// exportSchema=true; schemas/ committed; every migration tested with MigrationTestHelper.

@Serializable data class ViewerKey(val documentId: Long)

6.1 Contract delta versus v1 (approved by this spec; the agent implements the delta, nothing more)

| Ref | Change | Reason |
|---|---|---|
| R1 | Removed TextExtractable, Tier, ProFeature, Entitlements | AI/PRO out of scope; TTS needs positions and is re-proposed post-gate; PRO composition is not fixed |
| R2 | Added DocumentSession.progressOf | RecentCard progress and auto-pin need engine-defined progress |
| R3 | DocumentKind reduced to LIBRARY, TRANSIENT | TRANSIENT_ORIGINAL_ONLY duplicated DocStatus.ORIGINAL_ONLY |
| R4 | SpoolHandle.sha256Hex | Full fingerprint comes free from the copy stream |
| R5 | fingerprint field and Fingerprints | Document identity by content (§7.3) |
| R6 | Unique (uri,size,mtime) index dropped, plain index on fingerprint | SQLite treats NULLs as distinct, so the old unique index never deduped the main path; dedup is a repository transaction under a per-key mutex |
| R7/R8 | progress, autoPinned, detectedFormat | Bridge: TTL, auto-pin, card UI, unsupported-format counters |
| R9 | @Serializable on ReadingPosition | Required by the Room converter; no semantic change |


7. MECHANISM SPECIFICATION

7.1 Directories (separate policies, never mix)

- spool/cache/: seekable-descriptor cache, hash keys, LRU by lastModified, not tracked by Room. A performance artifact, never identity.
- spool/snapshots/: TRANSIENT copies, managed by Room, TTL (§7.4), pinned exempt.
- mkdirs() before any StatFs.

7.2 Ingest (DocumentIngestor.ingest: fast, called while the grant is alive)

1. scheme != "content" → Err(Rejected). Authority in own authorities (providers.flatMap { it.authority.split(';') }, includes the reports FileProvider) → Err(Rejected).
2. Read provider metadata (name, size, mtime if offered).
3. LIBRARY path: if the URI is covered by a persisted grant (OPEN_DOCUMENT with persist flag, or a persisted folder grant, §7.8), or FLAG_GRANT_PERSISTABLE_URI_PERMISSION is set and takePersistableUriPermission succeeds → LIBRARY, READY, no copy. On SecurityException fall through to TRANSIENT. Before taking a grant, if persistedUriPermissions.size >= CAP - 2 (CAP from F-05 constant), release grants of the least recently opened LIBRARY documents (never the library folder).
4. TRANSIENT path: compute the fingerprint (§7.3), dedup, insert/reuse the Room row immediately.
   - Seekable original: open now (grant alive), READY; copy snapshot in the background.
   - Non-seekable/pipe: spool required before reading; progress in the card (COPYING). For pipes, peekHeader is served from the in-flight spool, single stream consumption.
   - Size unknown or > 100 MB → ORIGINAL_ONLY (normal path).
5. Background SnapshotWorker runs in application scope (never Activity scope; no WorkManager): spoolSnapshot(limitBytes = 100 MB); Copied → attach key + READY + upgrade fingerprint to FULL; TooLargeForSnapshot → ORIGINAL_ONLY; failure → FAILED. Backgrounded mid-copy → retry on next foreground.
6. EXTRA_TEXT shares become a virtual TXT snapshot. EXTRA_STREAM is read via IntentCompat.getParcelableExtra(..., Uri::class.java); SEND_MULTIPLE opens the first item and lists the rest on Home (cap 20).

7.3 Document identity: content fingerprint (replaces "(uri,size,mtime)" identity)

Problem solved: Telegram/email give no mtime, so (a) treating "unknown" as the same document serves stale content, (b) treating it as different creates duplicates and loses the reading position.

- Small files (size known and ≤ 4 MiB): read fully at ingest, FULL fingerprint immediately.
- Larger/unknown: QUICK fingerprint = size + sha256 of the first 8192 header bytes (the header is read anyway for sniffing). If the header is unavailable within 3 s → VOLATILE (never merges).
- Upgrade: when the snapshot copy completes, the copy-stream digest becomes the FULL fingerprint (SpoolHandle.sha256Hex). Under a per-fingerprint mutex, in one Room transaction: if another row already has this FULL fingerprint → merge into the older row (keep its position and pin; delete the duplicate row and its file).
- Reuse rule: a QUICK match is reused only if the sizes are equal (when both known). Known limitation, recorded and measured: a large file with the same size and the same first 8 KiB but different later content is served as the older document until the full-hash upgrade detects it; on mismatch a new row is created and counter fingerprint_mismatch increments.
- LIBRARY documents: identity is the URI; a quick fingerprint is stored. If it differs on open → content changed → reset position to start and update the fingerprint.
- spool/cache keys keep the v1 rule: sha256(uri|size|mtime); null size or mtime → volatile UUID key, never reused.

7.4 TTL, pinning, expiry (the bridge must survive day 15)

- ttlExpiresAt = now + 14 days at ingest and reset on every open (DocumentRepository.touchOnOpen).
- Auto-pin unfinished: on position save, if progress is in [0.02, 0.98) → autoPinned = true; at progress ≥ 0.98 → autoPinned = false. User pinned is independent and never auto-cleared.
- Cap: if total bytes of auto-pinned snapshots exceed 1 GiB, release autoPinned on the least recently opened until under the cap (they fall back to normal TTL).
- Expiry: past TTL and not pinned/autoPinned → delete the file, status = ORIGINAL_ONLY, spoolKey = null, keep the row. Opening it tries the original; a dead grant yields PermissionRevoked → "File unavailable" + "Choose again".
- Settings → Storage shows total snapshot size and "Clear copies" (keeps rows and positions of pinned).

7.5 Spool rules (carried over, normative)

- isSeekable: any ErrnoException → false; the caller closes the PFD before spooling.
- Space reserve min(256 MB, free/10); shortfall → InsufficientStorage. ENOSPC on write → InsufficientStorage, never Io.
- Limits: cache → maxSpoolBytes (512 MB) → TooLarge; snapshot → limitBytes, mid-copy exceed → TooLargeForSnapshot. Always enforce mid-copy (providers can lie about size).
- Atomicity: write .tmp → rename; delete .tmp on any failure or cancellation.
- Concurrent-copy dedup: 64 striped mutexes (known tradeoff: a 1/64 collision blocks an unrelated file during a copy). spoolSnapshot uses a UUID key, no mutex.
- Cancellation pattern (normative; closing the FD unblocks libcore streams; arbitrary provider streams have no guarantee, so a real-provider test is required; Thread.interrupt does not interrupt native reads):

private suspend fun  InputStream.readCancellable(block: (InputStream) -> T): T = coroutineScope {
    val stream = this@readCancellable
    val closer = launch(Dispatchers.Unconfined) {
        try { awaitCancellation() } finally { try { stream.close() } catch (_: IOException) {} }
    }
    try { runInterruptible(io) { block(stream) } } finally { closer.cancel() }
}

- Cleanup (repository only; transaction = file + Room row): on start sweep cache/*.tmp older than 1 h; reconcile snapshots/ (delete files without a Room row); TTL via ttlExpiresAt; LRU for cache. File lastModified is never the source of truth.

7.6 Text engine (engine:code: TXT, LOG, JSON, XML, CSV, TSV, as text)

Constraints (the algorithm is the agent's choice; the constraints are tested):

- Never hold the whole file as one String. Memory is O(visible window + sparse index).
- Content is a sequence of virtual lines: split on newline, additionally hard-split at 4096 chars (a 50 MB single line must scroll). ReadingPosition.Block(blockId = virtual line index, charOffset).
- Sparse line-offset index built incrementally in the background (one entry per N virtual lines); the first screen must not wait for the full index. progressOf may use byte offset / size.
- Charset: BOM → XML declaration → ICU detector; windows-1251 must work (RU). Invalid sequences are replaced, never crash.
- Searchable: streaming, chunked, result cap 1000, cancellable.
- Selection via TextClusters (§10.7).
- Defaults: monospace for LOG/JSON/XML/CSV/TSV; proportional for TXT; user can toggle (Display sheet).

7.7 PDF (engine:pdf) and richtext (engine:richtext)

- PDF via androidx.pdf beta01 behind engine:api, SandboxedPdfLoader (isolated process). Capability detection by API level and extension version: search, selection, password; on API 30 without extensions → render-only with the corresponding buttons hidden. Dark inversion via RenderConfig.invertPdfColors. Scrubber (§10.5). No text extraction/TTS for PDF.
- Richtext: DocumentBlock renderer, TextClusters, outline from headings/FB2 sections/EPUB nav. Images are loaded locally via Coil from the zip entry (a custom local fetcher, no network).

7.8 Library = history + one chosen folder (explicit, by design)

- Porto has no "all files access" and scans no storage (that would contradict the thesis). The library is: (1) history (Room), and (2) one folder picked with ACTION_OPEN_DOCUMENT_TREE, persisted with takePersistableUriPermission.
- Folder browsing uses DocumentsContract child queries (document_id, display_name, mime_type, size, last_modified). Folders first, then names ascending; only supported formats are shown (toggle "Show all files" in Settings). Files opened from the folder are LIBRARY documents.
- Forbidden: READ_EXTERNAL_STORAGE, MANAGE_EXTERNAL_STORAGE, MediaStore scans.

7.9 Default-handler hint (main activation step of the bridge)

- Android cannot assign the default; the user must pick Porto and tap "Always". Porto only guides.
- Detect (heuristic, verified per OEM in SPIKE): PackageManager.resolveActivity(viewIntent(type), MATCH_DEFAULT_ONLY) returns our package. If `` is needed for visibility, add it (not a permission) and record in DECISIONS.md. If the heuristic proves unreliable on a shell, the hint falls back to unconditional (max 2 shows).
- Show the hint card on Home only after a successful external open (VIEW/SEND), max 2 times, with "Not now". DefaultHelpKey screen explains steps generically; path wording varies by phone.


8. SECURITY AND "NO NETWORK ACCESS" GATE

8.1 Manifest (normative)


data_extraction_rules.xml: in both ` and , exclude domains root, file, database, sharedpref, external (path .). report_paths.xml: . DOCX/XLSX/PPTX/ODT MIME types are not registered (Porto must not appear in the chooser for files it cannot open). file:// is forbidden (confused deputy). text/* includes vCard/iCalendar: fast ErrorState for those. application/vnd.ms-excel`: CSV candidate only; a real XLS → fast ErrorState.

8.2 The gate (CI from M0, blocks every phase)

1. config/permissions-allowlist.txt (initial content: {APPLICATION_ID}.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION).
2. scripts/check-permissions.sh :

#!/usr/bin/env bash
set -euo pipefail
APK="${1:?usage: check-permissions.sh }"
APP_ID="${APP_ID:-com.example.viewer}"
found="$(apkanalyzer manifest permissions "$APK" | sort -u)"
allowed="$(grep -v '^#' config/permissions-allowlist.txt | sed '/^$/d' | sed "s/{APPLICATION_ID}/$APP_ID/" | sort -u)"
if echo "$found" | grep -q 'android.permission.INTERNET'; then echo "FAIL: INTERNET present" >&2; exit 1; fi
extra="$(comm -23 <(echo "$found") <(echo "$allowed") || true)"
if [ -n "$extra" ]; then echo "FAIL: permissions outside allowlist:" >&2; echo "$extra" >&2; exit 1; fi
echo "OK: $(echo "$found" | wc -l) permission(s), all allowlisted"

3. scripts/check-deps.sh: resolve :app:dependencies --configuration releaseRuntimeClasspath and fail on the §3.4 denylist.
4. Instrumented NoNetworkTest: requestedPermissions of our package does not contain INTERNET.
5. Any unknown permission = STOP and escalate. Adding to the allowlist requires human approval.
6. Future-proofing note (not built): a foreground service for audio will require a permission entry; the allowlist change then becomes an explicit human-approved diff.

8.3 Wording rules (store text, README, in-app)

- Say "no network access" (RU: «нет доступа в сеть»). Never "no permissions".
- Mass-user phrasing: no ads, and technically there can't be.
- Verification path (to show in About; wording varies by OEM, UNVERIFIED until F-08): App info → Permissions → ⋮ menu → All permissions. INTERNET does not appear in the main list.
- Price of the thesis, accepted in advance: everything downloadable (voices, dictionaries, fonts) must either ship inside the APK or be imported as a file.

8.4 Parsing limits and sandboxing

- Zip (EPUB): expansion ratio ≤ 100:1, entry ≤ 512 MB, total bounded (≤ 1 GiB), streaming only; violation → ZipBombDetected.
- XML (FB2, OPF, container.xml): XmlPullParser with FEATURE_PROCESS_DOCDECL off; depth ≤ 100; no external entities; internal entity expansion must not blow up (billion-laughs corpus test). XHTML chapters often carry a DOCTYPE: parse via jsoup HTML parser from a string (DOCTYPE ignored, nothing resolved) rather than rejecting such books.
- PDF in an isolated process (SandboxedPdfLoader).
- Observability without Crashlytics: ApplicationExitInfo (API 30) ring buffer of the last 20 exits + local error log (stack + metadata, never file content or file names). Shared only by explicit user action (§9.3).

8.5 Reviews

security-auditor pass after M1a, M2, M3, M4. HIGH = STOP.


9. BETA MEASUREMENT (INSTRUMENTS WITHOUT A NETWORK)

9.1 Principle

The beta tests the thesis and the bridge, not willingness to pay. Data does not leave the device except as a file the user chooses to share. Beta data about enthusiasts (4PDA, Habr) must not be extrapolated to the mass segment; for the mass segment the channel is RuStore search, a later question.

9.2 Local counters (core:data, Room table metrics(name, dimension, dayBucket, value), UTC day buckets)

| Counter | Dimension | Purpose |
|---|---|---|
| open_attempt, open_ok | format family: text, pdf, richtext | Success rate of opens by format |
| open_fail | unsupported:, corrupted, too_large, storage, revoked, zipbomb, other | Which formats people actually try (answers the DOCX question quantitatively for picker/octet-stream paths) |
| open_source | view, send, picker, history, folder | Entry-path mix |
| sender | referrer bucket from a fixed table config/senders.json: telegram, whatsapp, max, mail, files, other, unknown (package names verified in SPIKE) | Sender × shell matrix |
| ttfs_ms | histogram, fixed edges 100,200,300,500,800,1200,2000,3000,5000,inf per format family | Time to first screen: from onCreate/onNewIntent (or history tap) to the first frame with content |
| active_day | days since install | D7/D15 by file: active-day offsets |
| unavailable_shown | expired, revoked, notfound | TTL / grant failures on the bridge |
| snapshot | copied, too_large, failed, insufficient_storage | Snapshot health |
| fingerprint_mismatch | none | Known-limitation rate (§7.3) |
| default_hint | shown, dismissed, detected_default_true, detected_default_false | Activation |
| listen_tap | format family; plus listen_never_again | Fake door: direction only (events will be few) |
| exit_reason | ApplicationExitInfo reason name | Stability signal |
| report_prompt | shown_d8, shown_d15, shared | Report funnel |

No file names, URIs, content, or free text other than the survey answer (user-reviewed).

9.3 Report as a file

Settings → "Beta report" screen: shows a preview of exactly what will be sent (JSON in a code block), survey chips, and a Share button. The file porto-report--.json is written to cache/reports/ and shared via ACTION_SEND + FileProvider (application/json), so the tester sends it into a thread or to a bot. In-app prompts: a dismissible card on Home on day 8 and day 15 after install (no notifications, therefore no POST_NOTIFICATIONS). Not sending = the tester left (a human-side interpretation).

Report schema v1 (top level): schema, report_id, generated_day, install_day, days_since_install, app{version,build}, device{sdk, manufacturer, locale}, counters{...§9.2...}, survey{...}. Device model is not included.

Survey (optional chips): Q1 where do you open files from (multi: Telegram, WhatsApp, MAX, Email, Files, Other); Q2 did you pick "Always" for Porto (Yes / No / Don't know); Q3 which format is missing (free text ≤ 200 chars, reviewed by the user before sharing).

9.4 Gates: what each measures, and how far to trust it

| Gate | Instrument | Trust |
|---|---|---|
| Time to first screen; open success by format | Local counters, file report | Reliable already at 30–50 people (hundreds of opens) |
| D7 ≥ 25–30% | Reports on day 8 and 15; no report = left | A signal, not a gate: at n = 40 the interval is about ±14 pp |
| Interest in "Listen" | Fake-door tap counter | A handful of events; direction only |
| Willingness to pay | Pre-sale of keys after a public launch | Only this proves anything; a waitlist among enthusiasts measures politeness |
| Retention after launch | Store consoles (uninstalls, rating), voluntary reports | No product analytics exist; this is the price of the thesis |

9.5 Fake door "Слушать"

A toolbar button shown only for reflow formats (text engine, MD, FB2, EPUB), never for PDF (a first TTS version would be reflow-only). Tap opens a sheet (copy in §10.8), increments listen_tap, and shows no price or promise of a date. Secondary action "Больше не показывать" hides the button (listen_never_again). Not a capability, not a stub of TTS; no TTS code exists.


10. GUI SPECIFICATION (SOURCE OF VISUAL TRUTH)

Numbers are starting hypotheses; calibrate against docs/design/ref/ screenshots in D1. Visual changes require human approval. The agent may adjust a color token only to satisfy the contrast test, with a DECISIONS.md entry.

10.1 Principles

Content over chrome; tonal surfaces instead of dividers and shadows (elevation = tonal); one accent element per screen; the gradient only on the greeting and on loading indicators.

10.2 Tokens

Fixed palette by default; dynamic color optional (Settings toggle). All colors via MaterialTheme.colorScheme + AppColors; Color(0x…) only in core:designsystem.

| Token | Light | Dark |
|---|---|---|
| background / surface | #FFFFFF | #131314 |
| surfaceContainer | #F0F4F9 | #1E1F20 |
| surfaceContainerHigh | #E9EEF6 | #282A2C |
| surfaceContainerHighest | #DDE3EA | #333537 |
| onSurface | #1F1F1F | #E3E3E3 |
| onSurfaceVariant | #444746 | #C4C7C5 |
| outline | #747775 | #8E918F |
| primary / onPrimary | #0B57D0 / #FFFFFF | #A8C7FA / #062E6F |
| primaryContainer / on | #D3E3FD / #041E49 | #0842A0 / #D3E3FD |
| error / errorContainer / on | #B3261E / #F9DEDC / #410E0B | #F2B8B5 / #8C1D18 / #F9DEDC |
| searchHighlight | #FDE293 | #6E5600 |
| Accent gradient (greeting, loading only) | #4285F4 → #9B72CB → #D96570 | same |

Rows beyond the first three of v1 are added hypotheses. A JVM ContrastTest must assert ≥ 4.5:1 for all text/background pairs and ≥ 3:1 for non-text boundaries; on failure adjust the token and log the decision.

Shape: cards 28 dp; capsules CircleShape; sheets top corners 28 dp; chips 16 dp; code blocks 16 dp; images 16 dp.
Grid: 4 dp base; screen margins 16 / 24 / 32 (compact < 600 / medium 600–839 / expanded ≥ 840 dp); section spacing 24–32; touch targets ≥ 48 dp; reflow line width ≤ 680 dp, centered.
Type (Inter Variable, weights 400/500): greeting 36/44 Medium · headings 22/28 Medium · body 16/24 Regular · captions 12/16 · reflow H1 28/36, H2 22/28, H3 18/24, H4–H6 16/24 Medium · code 14/20 monospace. Supports fontScale up to 2.0 without clipping.
Motion: M3 Expressive spring motionScheme; shared element card → document; predictive back everywhere; animator scale 0 → no animations (check Settings.Global.ANIMATOR_DURATION_SCALE).

10.3 Home screen

Layout (compact), top to bottom, within edge-to-edge insets:

1. HomeGreeting: «Что почитаем сегодня?», 36/44 Medium, gradient brush on the text, left aligned, max 2 lines, top padding 32 dp, bottom 24 dp; semantics: heading.
2. Optional banner card (one at a time; priority: default-handler hint, then report prompt): 28 dp card on surfaceContainer, padding 16, title (body Medium), body (body), two actions (tonal + text); dismissible.
3. If a folder is chosen: a chip row (FilterChip, radius 16, height 32 in a 48 dp target): «Недавние» · «Папка: ». Otherwise just the section heading «Недавние» (22/28 Medium).
4. Recent grid (LazyVerticalGrid, adaptive min 168 dp → 2 / 3 / 4 columns, spacing 12 dp, side margins per class). Bottom content padding = capsule height + 16 dp + insets, so nothing hides under the capsule.
5. SearchCapsule (M3 Expressive horizontal FloatingToolbar): pinned at the bottom, bottom margin 16 dp + nav inset, height 64 dp, shape CircleShape, container surfaceContainerHigh, max width 560 dp centered on medium/expanded. Contents: search icon (decorative) + hint «Поиск по файлам» (weight 1) + the accent button «Открыть файл» (icon folder_open, label hidden below 360 dp width, primary container). Moves above the keyboard (IME insets). Search mode: the field focuses, the capsule widens to full available width, the Open button becomes a clear (x) button; filters history by name live (150 ms debounce). Filtering is local to the history/folder list, not full-text across files.

RecentCard anatomy (28 dp radius, surfaceContainer, padding 16):
top row: FormatChip (caption, uppercase format id, 32 dp tall, radius 16, surfaceContainerHigh) and an overflow button (48 dp target, menu: «Закрепить»/«Открепить», «Удалить из истории»).
middle: 72 dp tonal circle (surfaceContainerHigh) with a 40 dp format icon (description, picture_as_pdf, code, menu_book, article).
name: body Medium, max 2 lines, ellipsis. meta (caption, onSurfaceVariant): «PDF · 2,4 МБ · вчера» (locale-aware size/date).
bottom: 4 dp reading progress bar (track surfaceContainerHighest, indicator secondary/neutral dark gray: no accent color on cards). A pin glyph (16 dp) after the name when pinned or auto-pinned.

| State | Visual |
|---|---|
| default | as above |
| pressed | 10% onSurface state layer + scale 0.98 (spring) |
| copying | meta replaced by «Копирование…» + determinate circular indicator 20 dp; tap opens the viewer loading state |
| copy-only | meta «Копия · оригинал недоступен» |
| unavailable | icon link_off, meta «Файл недоступен» in error color; tap opens Viewer ErrorState |
| loading (list) | ShimmerSkeleton card placeholders (6), static if reduce-motion |
| disabled | not applicable (cards are never disabled) |

EmptyState (history empty): centered column: 96 dp tonal circle (surfaceContainer) with a 40 dp symbol; title «Пока пусто. Откройте первый файл» (22/28 Medium); one line «Поддерживаются: TXT, LOG, MD, JSON, XML, CSV, TSV, PDF, FB2, EPUB»; one tonal action «Открыть файл» (the capsule's Open stays the single accent).

Folder view: rows 72 dp (48 dp tonal icon circle, name 1 line, meta caption), an "up one level" row at the top when inside a subfolder, empty-folder EmptyState, and a «Выбрать папку» action when no folder is chosen. Unreadable folder grant → «Файл недоступен»-style state with «Выбрать заново».

10.4 Viewer screen

Structure: ViewerScreen = Content + Chrome. Chrome auto-hides on scroll down and returns on scroll up, tap on the content center, or reaching the end; it is pinned during selection and search. Hiding uses graphicsLayer translation/alpha (no recomposition of content).

- Top bar (transparent over background at 92% alpha when over content; no divider; height 64 dp): back (48 dp, «Назад»), title (body Medium, 1 line, ellipsis, weight 1), overflow (48 dp: «Открыть в другом приложении», «Закрепить»/«Открепить»).
- Bottom ViewerToolbar (horizontal FloatingToolbar, 64 dp, centered, max 400 dp, margin 16 dp + inset): buttons of 48 dp: Search · Outline · Go to page · Appearance · Listen. Capability-driven: Search needs Searchable; Outline needs Outlinable; Go to page needs Pageable; Appearance always; Listen only for reflow formats and not hidden by "never again". Unavailable = hidden, never an error. Accent: none in the toolbar (all neutral tonal); the Viewer's single accent is the active state of the selected tool.
- ProgressPill: 32 dp tall, radius 16, surfaceContainerHigh, appears bottom-end above the toolbar for 1.5 s after scroll ends: «42%» (reflow, text) or «12 / 340» (PDF). For PDF, tapping the pill opens the scrubber.
- ScrubberBar (PDF): a horizontal slider above the toolbar, 48 dp touch height, labelled thumb; while dragging, a bubble above the thumb shows the page number and, only if the PDF stack exposes page bitmaps (decided in SPIKE), a thumbnail. TalkBack: progressBarRangeInfo + custom actions «следующая/предыдущая страница».
- Content by engine:
  - Reflow (text, MD, FB2, EPUB): centered column, max 680 dp, side margins per class, paragraph spacing 12 dp. Heading, paragraph, quote (4 dp leading bar surfaceContainerHighest, 16 dp start padding), list items (24 dp indent per depth, bullet glyph), code block (16 dp radius surfaceContainer, 14/20 mono, a «Копировать» icon button 48 dp at top end, horizontal scroll or wrap per setting), image (full width up to 680 dp, 16 dp radius, altText as content description, placeholder while loading), table (pipe tables from MD/FB2/EPUB: horizontally scrollable grid, 12 dp cell padding, header Medium, alternating tonal rows, «Копировать» as TSV or Markdown), thematic break (a 48 dp wide, 4 dp tall rounded pill surfaceContainerHighest, centered, 24 dp spacing; no hairline).
  - Text engine: virtual lines in monospace or proportional per format, wrap toggle (nowrap = horizontal scroll per cluster), search highlights in searchHighlight.
  - PDF: pages stacked, 8 dp gaps on surfaceContainer, page white (inverted in dark mode when invertPdfColors), selection and search handled by the PDF stack per capability.
- Position: restored from Room on open; saved debounced (500 ms) and on pause; rotation/posture change preserves it.

Viewer states:

| State | Visual |
|---|---|
| loading | centered gradient indeterminate indicator (48 dp) + «Открываем…»; when copying from a pipe: determinate indicator + «Копирование…» + percent |
| content | as above |
| error | ErrorState (below) |
| password | centered column: 96 dp tonal circle with lock, title «Файл защищён паролем» (22/28 Medium), password field (capsule 56 dp, outlined, show/hide 48 dp), inline error «Неверный пароль» in error color, accent button «Открыть» (48 dp, minimum 120 dp wide); IME-aware (scrolls above the keyboard); the field has an autofill-disabled flag |

ErrorState: 96 dp circle in errorContainer with a 40 dp symbol (error / link_off / lock / storage); title = reason (table below); one explanatory line; accent button «Открыть в другом приложении» (system chooser; for unsupported formats this is the primary path); text button «Выбрать заново» (system picker). Reasons → strings: unsupported → err_unsupported; corrupted → err_corrupted; too large → err_too_large; insufficient storage → err_storage; zip bomb → err_zip_bomb; revoked/notfound → «Файл недоступен»; other → err_generic. Unknown binary or vCard/iCal/XLS → instant ErrorState.

10.5 Bottom sheets (Modal, top corners 28 dp, drag handle 32×4 dp onSurfaceVariant 40%)

- Search: partially expanded (≈40% height) so the text stays visible; a capsule field (56 dp) with the keyboard; result count «3 из 12» («3 of 12») and previous/next buttons (48 dp); a result list (2-line previews, the match in searchHighlight, 56 dp min rows). Selecting a result jumps and collapses the sheet to a compact bar (field + prev/next) while the toolbar stays pinned. Empty result: «Ничего не найдено» («Nothing found»). Live updates are cancellable Flow collection.
- Outline: a tree of 48 dp rows, 16 dp indent per level, expand/collapse chevrons (48 dp), current section emphasized (Medium weight). Tap jumps and closes.
- Appearance: Theme (segmented: «Системная / Светлая / Тёмная»); Text size (slider 0.8–2.0, step 0.1, live preview line); Line spacing (1.0–1.8); Line width (480–880 dp, default 680; hidden on compact since the screen is narrower); Font (segmented: «Inter / Моноширинный», only for text formats); Wrap lines (switch, text formats only); Invert PDF colors (switch, PDF only); «Сбросить» (text button). Changes apply live and persist in DataStore.
- Listen (fake door): see §10.8.

10.6 Settings, About, Report, Help screens

All are single-column lists of 28 dp surfaceContainer section cards, rows ≥ 56 dp, top bar = back + title (22/28 Medium).

- Settings sections: Оформление (theme segmented, dynamic color switch); Библиотека (chosen folder: name, change, forget; «Показывать все файлы» switch); Хранилище (copies size, «Очистить копии»); Бета и обратная связь (→ Report); Конфиденциальность (→ About); Файлы по умолчанию (→ Help); О приложении (version, notices).
- About / Privacy: the statement «Порто не имеет доступа в сеть. Рекламы нет и технически быть не может.»; a numbered, three-step "how to check" list with 40 dp tonal numbered circles (steps in §10.8 strings, with the note that the path depends on the phone); «Что хранит Порто» (history and positions on this phone; copies of files received from messengers for up to 14 days from the last open, or while unfinished); «Лицензии» (opens third_party_notices.txt, includes Inter OFL).
- Beta report: explanation card; preview of the report JSON in a code block (copyable); three survey blocks (chips); accent button «Поделиться отчётом». Zero network messaging: «Отчёт — это файл. Вы сами решаете, куда его отправить».
- Default help: the same generic steps as the hint, plus «Открыть настройки приложения» (system app-details intent). No promises about exact paths.

10.7 Selection workaround and copy

Adjacent text blocks are grouped into deterministic TextClusters (~3–4k chars), each rendered as one Text inside a SelectionContainer; tables, code and images break clusters; an oversized paragraph is its own item. The default system selection toolbar is used (no custom TextToolbar). Code and table blocks have an explicit Copy action (code as is; tables as TSV or Markdown).

10.8 Approved microcopy (RU / EN; strings.xml; no improvisation; new strings below are approved by this spec)

| Key | RU | EN |
|---|---|---|
| app_name | Порто | Porto |
| home_greeting | Что почитаем сегодня? | What shall we read today? |
| home_search_hint | Поиск по файлам | Search files |
| home_open_file | Открыть файл | Open file |
| home_empty_title | Пока пусто. Откройте первый файл | Nothing here yet. Open your first file |
| home_empty_formats | Поддерживаются: TXT, LOG, MD, JSON, XML, CSV, TSV, PDF, FB2, EPUB | Supported: TXT, LOG, MD, JSON, XML, CSV, TSV, PDF, FB2, EPUB |
| home_recent | Недавние | Recent |
| home_folder_chip | Папка: %1$s | Folder: %1$s |
| home_choose_folder | Выбрать папку | Choose folder |
| file_unavailable | Файл недоступен | File unavailable |
| file_unavailable_line | Доступ к файлу закрыт. Выберите его заново. | Access to the file was closed. Choose it again. |
| choose_again | Выбрать заново | Choose again |
| open_in_other | Открыть в другом приложении | Open in another app |
| copy_only | Копия · оригинал недоступен | Copy · original unavailable |
| copying | Копирование… | Copying… |
| opening | Открываем… | Opening… |
| search_none | Ничего не найдено | Nothing found |
| search_count | %1$d из %2$d | %1$d of %2$d |
| card_pin / card_unpin | Закрепить / Открепить | Pin / Unpin |
| card_remove | Удалить из истории | Remove from history |
| viewer_back / viewer_search / viewer_outline / viewer_goto / viewer_appearance / viewer_listen | Назад / Поиск в документе / Оглавление / Перейти к странице / Оформление / Слушать | Back / Search in document / Contents / Go to page / Appearance / Listen |
| copy_action | Копировать | Copy |
| password_title / password_hint / password_open / password_wrong | Файл защищён паролем / Пароль / Открыть / Неверный пароль | This file is password-protected / Password / Open / Wrong password |
| err_unsupported | Этот формат Порто не открывает | Porto can't open this format |
| err_corrupted | Файл повреждён или не читается | The file is damaged or unreadable |
| err_too_large | Файл слишком большой | The file is too large |
| err_storage | Не хватает места на телефоне | Not enough storage on this phone |
| err_zip_bomb | Файл не прошёл проверку безопасности | The file did not pass the safety check |
| err_generic | Не удалось открыть файл | Couldn't open the file |
| listen_title | Чтение вслух | Read aloud |
| listen_body | Мы раздумываем над этой функцией. Сейчас её нет. Ваше нажатие сохранено только на этом телефоне. | We are considering this feature. It isn't available yet. Your tap is saved only on this phone. |
| listen_ok / listen_never | Понятно / Больше не показывать | Got it / Don't show again |
| hint_title | Открывать файлы в Порто сразу? | Open files in Porto right away? |
| hint_body | В окне выбора приложения нажмите «Порто», затем «Всегда». | In the app picker, tap Porto, then Always. |
| hint_how / hint_later | Показать как / Не сейчас | Show me how / Not now |
| help_title | Файлы по умолчанию | Default app for files |
| help_steps | 1. Откройте файл из мессенджера. 2. В окне выбора нажмите «Порто». 3. Нажмите «Всегда». Если окно не появляется, откройте настройки приложений по умолчанию (путь зависит от телефона). | 1. Open a file from a messenger. 2. In the picker, tap Porto. 3. Tap Always. If the picker doesn't appear, open your phone's default-apps settings (the path depends on your phone). |
| help_open_settings | Открыть настройки приложения | Open app settings |
| about_statement | Порто не имеет доступа в сеть. Рекламы нет и технически быть не может. | Porto has no network access. There are no ads, and technically there can't be. |
| about_check_title | Как проверить | How to check |
| about_check_steps | 1. Откройте «О приложении» для Порто в настройках телефона. 2. Выберите «Разрешения». 3. В меню откройте «Все разрешения». В списке не должно быть доступа в интернет. Названия пунктов зависят от телефона. | 1. Open Porto's App info in your phone settings. 2. Tap Permissions. 3. Open the menu and choose All permissions. There should be no internet access in the list. Names vary by phone. |
| about_stores_title / about_stores_body | Что хранит Порто / История и места чтения остаются на этом телефоне. Копии файлов из мессенджеров хранятся до 14 дней с последнего открытия, а недочитанные — пока вы их читаете. | What Porto stores / History and reading positions stay on this phone. Copies of files from messengers are kept up to 14 days after last open, and unfinished ones while you keep reading them. |
| about_licenses | Лицензии | Licenses |
| report_title | Отчёт беты | Beta report |
| report_intro | Отчёт — это файл. Вы сами решаете, куда его отправить. Содержимое и названия ваших файлов в него не попадают. | The report is a file. You decide where to send it. The contents and names of your files are never included. |
| report_preview | Что будет отправлено | What will be sent |
| report_share | Поделиться отчётом | Share report |
| report_q1 / report_q2 / report_q3 | Откуда вы открываете файлы? / Вы выбрали «Всегда» для Порто? / Какого формата не хватает? | Where do you open files from? / Did you pick Always for Porto? / Which format is missing? |
| report_prompt_title / report_prompt_body | Помогите улучшить Порто / Отправьте отчёт: это файл без содержимого ваших файлов. | Help improve Porto / Send a report: a file that never includes your files' contents. |
| report_prompt_action / report_prompt_dismiss | Подготовить отчёт / Не сейчас | Prepare report / Not now |
| settings_* | Оформление, Библиотека, Хранилище, Бета и обратная связь, Конфиденциальность, Файлы по умолчанию, О приложении, Очистить копии, Показывать все файлы | Appearance, Library, Storage, Beta and feedback, Privacy, Default app for files, About, Clear copies, Show all files |

The store listings (docs/store/listing.{ru,en}.md) use these phrases and the exact format list; they must contain "no network access" and the "no ads" line, and must not contain "all formats", "no permissions", "paying audience", or any claim about FB2 being underserved.

10.9 Accessibility and UI Definition of Done

- TalkBack description on every interactive element; cards merge descendants: "name, format, size, N percent read"; headings marked; AA contrast (tested); reduce-motion honored; long names ellipsize, never clip; touch targets ≥ 48 dp; fontScale 1.5 without clipping (2.0 spot check).
- UI-DoD per UI phase: all states screenshotted; light/dark; compact/expanded; fontScale 1.5 without clipping; TalkBack labels present; no color/string literals outside designsystem (scripts/ui-literals.sh); predictive back and reduce-motion verified; design-reviewer agent pass; golden screenshots committed.
- Screens to screenshot: Home empty / loading / list (with pinned, copying, unavailable) / search-active / hint banner / folder; Viewer loading / content (text, richtext) / error / password; sheets (outline, search, appearance, listen); Settings; About; Report.
- Matrix (trimmed from v1): compact and expanded × light and dark × fontScale 1.0 and 1.5 for the eight core states (Home empty, loading, list, unavailable; Viewer loading, content, error, password). Other screens: compact × light and dark × 1.0 only. Spot checks: fontScale 2.0 on Home list and Viewer content; medium width on Home list.


11. TESTING SPECIFICATION

Test-first. Instrumented tests use a real ContentProvider; Robolectric is not trusted for real FDs. Signals and latches, never delays.

// androidTest: TestPipeProvider. openFile returns a dup of a pipe read end; latch signals.
class TestPipeProvider : ContentProvider() {
    companion object {
        val opened = java.util.concurrent.CountDownLatch(1)
        @Volatile var writeEnd: ParcelFileDescriptor? = null
        @Volatile var readEnd: ParcelFileDescriptor? = null
        val openCount = java.util.concurrent.atomic.AtomicInteger(0)
        fun newPipe() { val p = ParcelFileDescriptor.createPipe(); readEnd = p[0]; writeEnd = p[1] }
    }
    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        openCount.incrementAndGet(); opened.countDown()
        return ParcelFileDescriptor.dup(readEnd!!.fileDescriptor)
    }
    override fun onCreate() = true
    override fun getType(uri: Uri) = "application/octet-stream"
    override fun query(u: Uri, p: Array?, s: String?, a: Array?, o: String?): Cursor? = null
    override fun insert(u: Uri, v: ContentValues?): Uri? = null
    override fun delete(u: Uri, s: String?, a: Array?) = 0
    override fun update(u: Uri, v: ContentValues?, s: String?, a: Array?) = 0
}

Register in the androidTest manifest with authority ${applicationId}.testpipe, exported=false. Add a second test provider TestMetaProvider that can return null/partial metadata and fixed byte payloads (for fingerprint tests).

11.1 Required instrumented tests (M1a)

1. hungPipe_cancel: pipe with no data; await opened; cancelAndJoin inside withTimeout(5000) (a hang must fail); no *.tmp; the IO thread is free (run a task on the same single-thread dispatcher under withTimeout).
2. orphanTmp_swept: .tmp older than 1 h removed.
3. snapshotReconcile: file without a Room row deleted; with a row kept.
4. fileScheme_and_compoundOwnAuthority_rejected: file://, and both halves of authorities="a;b" (including the reports provider) → Err(Rejected).
5. parallelDedup: two concurrent opens of one URI → one copy (assert via openCount/copy counter).
6. lyingSize: provider claims 1 MB, streams 200 MB → spoolSnapshot(100MB) → TooLargeForSnapshot → ORIGINAL_ONLY.
7. unknownMeta_noStaleCacheReuse: null size/mtime → the cache never reuses an old copy.
8. enospc: full volume → InsufficientStorage, not Io.
9. transientSeekable_alwaysSnapshot: seekable TRANSIENT gets a snapshot; reopen after process restart reads the copy.
10. realProvider_cancel: manual device test against a real cloud/provider stream, recorded in BUILD_REPORT (PENDING_HUMAN_REVIEW).
11. Bridge/identity (new):
    - fp_reopenFromChat_samePosition: same bytes via two different URIs, null metadata → one documentId, position kept.
    - fp_nullMeta_changedContent_newDocument: same URI, null metadata, different content → new document, no stale content.
    - fp_smallFile_fullAtIngest: ≤ 4 MiB gets a FULL fingerprint at ingest.
    - fp_upgradeMergesDuplicates: two QUICK rows with identical bytes → merged on FULL upgrade, position of the older row kept.
    - fp_sameSizeSameHeader_splitsOnFull: increments fingerprint_mismatch, creates a second row.
    - fp_library_contentChanged_resetsPosition.
    - ttl_extendsOnEveryOpen; ttl_expiredUnpinned_becomesOriginalOnly; autoPin_unfinished; autoPin_finishedReleases; autoPin_capReleasesOldest; userPin_neverAutoCleared.
    - folder_persistedGrant_opensAsLibrary; grantCap_releasesLruLibraryGrants.
12. NoNetworkTest: requested permissions exclude INTERNET.
13. real senders (manual, device): Telegram, Files, email, WhatsApp, MAX: record which metadata columns and flags each provides (docs/ref/provider-metadata.md) and verify persistable-flag behavior.

11.2 JVM tests

Sniff corpus (magic bytes: PDF, EPUB zip, FB2 XML, JSON, etc.); engineCall error mapping; Fingerprints; RichText/DocumentBlock; CharsetSniffer (BOM → XML declaration → ICU via fake); text-engine virtual-line splitting; sparse index; ContrastTest; MetricsAggregation and report schema; ReportContainsNoPathsOrNames (scan the produced JSON for file names and URIs).

11.3 Evil corpus (commit to tests/corpus/)

Broken PDF; encrypted PDF; PNG named .pdf; XML billion laughs; EPUB zip bomb; EPUB with broken container.xml; EPUB 2 with XHTML DOCTYPE (must open); FB2 windows-1251; JSON single line 50 MB; TXT 10 MB without line breaks; TXT/CSV 200 MB windows-1251 with ; delimiter (text engine, via ORIGINAL_ONLY); CSV with commas in quotes (renders as text, no crash); DOCX/XLSX/RTF samples (must yield unsupported ErrorState and open_fail unsupported:*).

11.4 Device matrix

API 30 (ext < 13), API 33 (ext ≥ 13), API 35/36, tablet API 34, foldable emulator (posture change keeps position). Real senders: Telegram, Files, email, WhatsApp, MAX. Shells: Pixel/AOSP, Samsung One UI, Xiaomi MIUI/HyperOS (for the default-handler matrix, human-run).

11.5 UI

Roborazzi goldens per §10.9; /design-loop max 3 iterations, then stop and show the human.


12. REFERENCE IMPLEMENTATION (UNTESTED SKETCHES, NOT TRUTH)

Implement against §6/§7; tests (§11) are the authority. Core spool sketch (SafFileSource; io injected):

override suspend fun requireSeekableDescriptor(onProgress: (Long, Long?) -> Unit): ParcelFileDescriptor =
    withContext(io) {
        val pfd = try { resolver.openFileDescriptor(parsed, "r") }
        catch (e: SecurityException) { throw EngineException(EngineError.PermissionRevoked) }
        catch (e: FileNotFoundException) { throw EngineException(EngineError.NotFound) }
        if (pfd != null) {
            if (isSeekable(pfd)) return@withContext pfd
            try { pfd.close() } catch (_: IOException) {}
        }
        val reusable = sizeBytes != null && lastModified != null
        val key = if (reusable) sha256("$uri|$sizeBytes|$lastModified") else "volatile-" + UUID.randomUUID()
        SpoolLocks.forKey(key).withLock {
            val target = File(cacheDir, key)
            if (reusable && target.exists()) {
                target.setLastModified(System.currentTimeMillis())
                return@withLock ParcelFileDescriptor.open(target, ParcelFileDescriptor.MODE_READ_ONLY)
            }
            copyTo(target, maxSpoolBytes, onProgress, snapshot = false)
            ParcelFileDescriptor.open(target, ParcelFileDescriptor.MODE_READ_ONLY)
        }
    }

suspend fun spoolSnapshot(limitBytes: Long, onProgress: (Long, Long?) -> Unit = { ,  -> }): SnapshotResult =
    withContext(io) {
        val target = File(snapshotDir, UUID.randomUUID().toString())
        try {
            val sha = copyTo(target, limitBytes, onProgress, snapshot = true) // returns sha256 hex of the stream
            SnapshotResult.Copied(SpoolHandle(target.name, target, target.length(), sha))
        } catch (e: SnapshotLimitException) { SnapshotResult.TooLargeForSnapshot }
    }

private fun isSeekable(pfd: ParcelFileDescriptor): Boolean = try {
    Os.lseek(pfd.fileDescriptor, 0L, OsConstants.SEEK_CUR); true
} catch (e: ErrnoException) { false }

copyTo: mkdirs; reserve min(256MB, free/10); declared-size checks; openStream().readCancellable { … } (§7.5); 64 KB buffer with a MessageDigest updated on every chunk; enforce the limit mid-copy; map write ENOSPC → InsufficientStorage; throttle progress every 1 MB; flush; tmp.renameTo(target) or fail; delete tmp on any throwable. Ingestor sketch: fast ingest per §7.2; ttl = now + 14.days.inWholeMilliseconds (Long + Long); every branch converges to IngestedDocument.


13. CLAUDE CODE CONFIGURATION (GENERATE THESE FILES IN M0 BOOTSTRAP)

M0 step 0 (bootstrap): the human seeds the repo with this document as docs/SPEC.md. The agent extracts §6 → docs/CONTRACTS.md, §10 → docs/DESIGN.md, §11 → docs/TESTING.md verbatim, once, then writes the files below. After this step those three files and CLAUDE.md are write-denied.

CLAUDE.md (≤ 100 lines, rules only, no bulk imports):
- Sources read on demand via Read: docs/SPEC.md, docs/CONTRACTS.md, docs/DESIGN.md, docs/TESTING.md.
- Commands: ./gradlew assembleDebug · test · connectedDebugAndroidTest · lint detekt · recordRoborazziDebug · verifyRoborazziDebug · installDebug; ktlint -F "*/.kt"; scripts/check-permissions.sh ; scripts/check-deps.sh.
- Architecture rules 1–10 (§5); contracts immutable without human approval (proposals → docs/proposals/).
- Scope lock (R-04) and the no-network rule (R-05) quoted verbatim.
- Truth rule: tests win over sketches; tests before implementation.
- UI rules: tokens/strings only via designsystem + strings.xml; stateless composables with @Preview; UI-DoD (§10.9).
- Process: Plan Mode first; TDD; /verify before commit; small conventional commits; git push forbidden; ambiguity → question (or DECISIONS.md in unattended mode).

.claude/settings.json (patterns restored; note docs/ is not blanket-denied, because the agent must write docs/ref, docs/spikes, docs/proposals, docs/product, docs/store):

{
  "permissions": {
    "allow": [
      "Bash(./gradlew:)", "Bash(adb:)", "Bash(ktlint:)", "Bash(apkanalyzer:)",
      "Bash(zipalign:)", "Bash(unzip:)", "Bash(zip:*)",
      "Bash(curl -s https://dl.google.com/)", "Bash(curl -s https://repo.maven.apache.org/)",
      "Bash(git status:)", "Bash(git diff:)", "Bash(git add:)", "Bash(git commit:)", "Bash(git log:*)"
    ],
    "deny": [
      "Edit(CLAUDE.md)", "Write(CLAUDE.md)",
      "Edit(docs/SPEC.md)", "Write(docs/SPEC.md)",
      "Edit(docs/CONTRACTS.md)", "Write(docs/CONTRACTS.md)",
      "Edit(docs/DESIGN.md)", "Write(docs/DESIGN.md)",
      "Edit(docs/TESTING.md)", "Write(docs/TESTING.md)",
      "Bash(git push:)", "Read(/.keystore)", "Read(*/.jks)", "Read(**/.env)"
    ]
  },
  "hooks": {
    "PostToolUse": [{"matcher": "Edit|Write", "hooks": [{"type": "command", "command": "\"$CLAUDE_PROJECT_DIR\"/scripts/ktlint-format.sh"}]}],
    "PreToolUse": [{"matcher": "Bash", "hooks": [{"type": "command", "command": "\"$CLAUDE_PROJECT_DIR\"/scripts/guard-bash.sh"}]}]
  }
}

Scripts (require jq):
- ktlint-format.sh: read .tool_input.file_path; if it ends with .kt, run ktlint -F.
- guard-bash.sh: read .tool_input.command; block rm -rf /, push --force, gradlew publish, git push (exit 2 + stderr). The guard is accident insurance; deny rules are the boundary.
- ui-literals.sh: fail on Color(0x and .sp literals outside core/designsystem.
- cjk-check.sh: fail on CJK characters in md/kt/json/xml.
- check-permissions.sh, check-deps.sh: §8.2.

Skills (.claude/skills//SKILL.md): milestone (argument-hint: phase id; disable-model-invocation: true; allowed-tools Read Grep Glob Bash(./gradlew:) Bash(adb:) is pre-approval, not restriction; body: read the phase section + contracts, Plan Mode, TDD, acceptance report, stay in scope); spike (context: fork; throwaway worktree; report to docs/spikes/.md); accept (disallowed-tools Edit Write; run acceptance, report only); design-loop (verify/record Roborazzi, Read PNGs, compare to DESIGN.md, fix via tokens only, max 3 iterations, adb exec-out screencap -p for device).

Agents (.claude/agents/): code-reviewer (architecture rules, resource ownership, cancellation, recomposition); security-auditor (manifest, authorities, backup, zip/XML limits, spool, network gate); test-engineer (tests only; TestPipeProvider; signals not delays; withTimeout); design-reviewer (Read PNGs; checklist only from DESIGN.md; no edits).

Model/session discipline: /model opusplan if available, else Opus for planning and Sonnet for implementation. One session per phase; /compact at ~60% context; /clear between phases; spikes in a git worktree.


14. DELIVERY PHASES

Order: P0 → M0 → SPIKE → CONTRACTS → M1a → D1 → M1b → M2 → M3 → M4 → BETA-GATE → PACKAGE. D1 precedes M1b because M1b must satisfy UI-DoD. There are no phases after the gate. The agent does not wait for D7 data and does not know how to; the product gate is enforced by the absence of post-gate phases.

14.1 Time arithmetic (estimates are lower bounds; supervised calendar days)

| Phase | Lower bound (days) | Note |
|---|---|---|
| M0 | 1–2 | includes the gate scripts |
| SPIKE | 1–2 | |
| CONTRACTS | 0.5–1 | |
| M1a | 3–5 | |
| D1 | 2–3 | trimmed matrix (was 2–4) |
| M1b | 3–5 | |
| M2 | 4–6 | |
| Subtotal M0–M2 | 14.5–24 (v1 brief: 15–25) | with the v1 buffer ×1.5–2 → 22–50 working days |
| M3 | 5–8 | new estimate (v1 had none); assumption |
| M4 | 3–5 | new, assumption |
| Total | 22.5–37 → ×1.5–2 = 34–74 working days | Two months ≈ 40–44 working days: the plan fits only in the optimistic half. |

Scope-cut ladder (human decision only; the agent never cuts on its own): (1) library folder (§7.8, M4); (2) EPUB images and footnotes, then EPUB entirely (FB2 stays); (3) MD; (4) outline for richtext; (5) medium-width spot checks. Never cut: the no-network gate, ingest identity + TTL, metrics + report, fake door, PDF, text engine.

14.2 Phases

P0: Product validation (HUMAN; the agent assists analysis only).
Competitors to compare, the whole row, not just ReadEra: ReadEra, Librera, AlReader, CoolReader, Moon+, PocketBook, Xodo, Files by Google, QuickEdit, @Voice (as a TTS reference), 1–2 CSV viewers. Output docs/product/competitors.md + docs/product/positioning.md with hypotheses H1 (verifiable no-network), H2 (messenger files + position memory), H3 (non-book formats), each with the check that would falsify it, and ≥ 3 confirmed differentiators. Interview questions for the human: which formats arrive from messengers and email (DOCX frequency); do people check permissions; where do they lose their place. Unattended: record assumptions, mark PENDING_HUMAN_REVIEW, continue.

M0: Scaffold (1–2 days).
Tests first: NoNetworkTest, ContrastTest, manifest-parse test (backup rules, no file scheme). Tasks: bootstrap (§13); live version resolution → docs/ref/; 7 modules, version catalog, convention plugins, Hilt+KSP, ktlint+detekt, stability config, strings RU+EN, Material Symbols vectors, Inter font, theme tokens (§10.2), Roborazzi + first golden, ui-literals/cjk-check, check-permissions.sh + check-deps.sh + allowlist, manifest (§8.1), CI (§15), ELF check, docs/ref/ fact rechecks F-01–F-04, F-13.
Acceptance: ./gradlew build lint detekt test verifyRoborazziDebug assembleRelease + scripts/ui-literals.sh + scripts/cjk-check.sh + scripts/check-permissions.sh app/build/outputs/apk/release/*.apk + scripts/check-deps.sh + CI green.
Out of scope: any feature code.

SPIKE (1–2 days, worktree; harness code never enters main).
(1) androidx.pdf beta01 on Android 12/13/15+: search, selection, password, ext branches, no .so; scrubber thumbnail availability. (2) Default-handler matrix: shell (Pixel/AOSP, One UI, MIUI/HyperOS) × sender (Telegram, WhatsApp, MAX, email) → picker appearance, "Always" behavior, heuristic reliability (§7.9), launchMode behavior, grant lifetime; the agent ships the test harness and a template, the human runs it on devices. (3) Provider metadata per sender (F-06). (4) FloatingToolbar + graphicsLayer hiding. (5) F-08 permission-path screenshots (human).
Output docs/spikes/*.md: CONFIRMED / NOT CONFIRMED / PLAN B. Gate: PDF stack fixed.

CONTRACTS (0.5–1 day). Materialize §6 into core:model, core:io-api, engine:api exactly (including the §6.1 delta); JVM sniff and fingerprint tests. No inventions.

M1a (3–5 days). Tests §11.1 first (TestPipeProvider, TestMetaProvider), then SafFileSource, spoolSnapshot, DocumentIngestor + fingerprint (§7.3), SnapshotWorker (application scope), Room schema, TTL/auto-pin/expiry (§7.4), cleanup/reconcile.
Acceptance: ./gradlew :core:data:testDebugUnitTest :app:connectedDebugAndroidTest green; security-auditor no HIGH; real-sender and real-provider tests recorded (PENDING_HUMAN_REVIEW if no device).

D1: Design system (2–3 days). Tokens, theme, all §10 components, debug gallery, @PreviewLightDark/@PreviewFontScale/@PreviewScreenSizes/@PreviewDynamicColors, golden matrix (§10.9, trimmed). Gate: human visual approval (unattended: PENDING_HUMAN_REVIEW + goldens).

M1b: Vertical slice (3–5 days). MainActivity intents (§8.1, onNewIntent), Home (history, SearchCapsule, EmptyState, banners), ViewerScreen Content/Chrome, engine:code (§7.6), Nav3 ViewerKey, position restore, snapshot worker wiring.
Acceptance: a Telegram file opens in one tap; rotation keeps position; adb shell input keyevent HOME && adb shell am kill  → resumes at the position; evil TXT 10 MB scrolls without jank; JSON single line 50 MB first screen < 1.5 s; unsupported binary → instant ErrorState + chooser; UI-DoD + design-reviewer. Gate: the slice works on phone and tablet. Note: a beta cut after M1b alone would test only TXT plumbing, not the thesis. The beta requires M2 and M3.

M2: PDF (4–6 days). engine:pdf, SandboxedPdfLoader, capability detection, dark inversion, scrubber, ProgressPill. Baseline profile + macrobenchmark added.
Acceptance: 10 MB PDF first page < 1 s; 1000 pages jank < 1%; password prompt on API 35+; on API 30 without extensions, render-only with hidden buttons; evil PDFs → ErrorState/password, never a crash.

M3: Richtext: MD, FB2, EPUB (5–8 days). engine:richtext (renderer, TextClusters, Copy actions), commonmark + GFM tables, FB2 parser (windows-1251), EPUB (container → OPF → spine, nav/NCX outline, images from the zip via a local Coil fetcher, limits §8.4), outline sheet, search for reflow formats.
Acceptance: the evil corpus passes (EPUB 2 with DOCTYPE opens; zip bomb and billion laughs → clean errors); 10 real FB2 + 10 real EPUB open without crashes and keep position after process death; security-auditor no HIGH.

M4: Beta kit (3–5 days). Metrics store + counters (§9.2), report generation + preview screen + Share (§9.3), survey chips, day-8/15 prompts, fake door (§9.5, §10.8), default-handler hint and help (§7.9), library folder (§7.8), About/Privacy screen (§10.6), storage settings, THIRD_PARTY_NOTICES.txt, docs/store/listing.{ru,en}.md (exact format list; wording rules §8.3), EN locale review.
Acceptance: the ReportContainsNoPathsOrNames test; the report file opens in an external viewer; permission gate and deps gate still green on the final assembleRelease; UI-DoD for all new screens; security-auditor no HIGH.

BETA-GATE. The artifact is app-release-unsigned.apk + BUILD_REPORT.md. Stop. What follows is a separate document after the gate numbers exist (Appendix A).

PACKAGE: §15.


15. CI AND FINAL PACKAGING

.github/workflows/build.yml: ubuntu-latest, JDK 21 (temurin), Gradle setup; ./gradlew build lint detekt test verifyRoborazziDebug assembleRelease; scripts/ui-literals.sh; scripts/cjk-check.sh; scripts/check-permissions.sh on the release APK; scripts/check-deps.sh; ELF alignment (zipalign -c -P 16 -v 4 on the APK); upload APK, reports, screenshot diffs. Nightly: connected tests on Gradle Managed Devices (API 30/34/36). M2+: macrobenchmark + baseline profile.

Final commands:
./gradlew clean assembleDebug assembleRelease test verifyRoborazziDebug lint detekt
./gradlew connectedDebugAndroidTest    # if devices exist; otherwise record PENDING in BUILD_REPORT
scripts/check-permissions.sh app/build/outputs/apk/release/*.apk && scripts/check-deps.sh
zip -r viewer-codebase.zip . -x "/build/" "build/" ".gradle/" "*.zip"
sha256sum viewer-codebase.zip

BUILD_REPORT.md must contain: phase-by-phase status with acceptance command outputs (tail 30 lines each); test totals (JVM / instrumented / screenshot); spike conclusions; fact-registry recheck table (F-01…F-13) with verdicts and owner; the permission list of the final APK and the dependency-gate output; known limitations (including §7.3 fingerprint limitation and F-08/F-10 unknowns); PENDING_HUMAN_REVIEW items (P0, D1, real-provider cancel test, real-senders matrix, default-handler matrix, F-08, F-09, F-10, store listings); DECISIONS.md summary; requirement traceability (each R-xx and §1.3 item → test or artifact); archive checksum.


16. GLOBAL DEFINITION OF DONE AND STOP CONDITIONS

Done: compiles; all JVM and screenshot tests green; instrumented tests green or explicitly PENDING with a reason; lint/detekt clean; no UI literals outside designsystem; CJK scan clean; ELF alignment passes; permission gate and dependency gate pass on the release APK; NoNetworkTest green; no Appendix A item present in the code (grep check recorded); archive + BUILD_REPORT.md produced.

Stop and ask the human when: a contract must change; a new permission or dependency is needed; scope expansion is tempting; a security finding is HIGH; the permission gate shows an unknown entry; visual approval is required and a human is present; three design-loop iterations fail to converge. Never silently weaken a gate.


APPENDIX A: NOT PART OF THIS BUILD (do not implement, stub, or prepare)

This list exists so the agent recognizes temptations. It is a backlog for a separate document written after the beta gate, with facts to carry over:

| Item | Notes carried to the next document |
|---|---|
| TTS | Treat as a hypothesis; the beta has only a fake door. Neighbors give system-engine reading for free (Librera, AlReader, CoolReader, Moon+, PocketBook; check the whole row in P0); demand for the feature is not willingness to pay (@Voice is free with ads); voice quality belongs to the user's engine; text leaves for another app and network voices synthesize in the cloud, so require voices whose isNetworkConnectionRequired() is false; the only thing worth paying for is a good built-in Russian voice (native libraries, tens of MB, licenses, no network to download), a separate bet after the gate; extractText returns a string without positions, so the contract must change for highlighting and resume; PDF on API 30 gives no text without extensions, so v1 is reflow formats only; background playback needs a foreground service and an allowlist change. |
| Offline license key | Mechanism accepted, subject to three pre-checks: store rules (F-09, F-10: a Play build either has no PRO or a code field without a purchase link, a gray zone); payment contour by jurisdiction (open decision 1); trust model (a keyless server cannot revoke, a mod will appear on 4PDA, accept consciously and do not spend time on protection). Algorithm: Tink or ECDSA P-256 at minSdk 30 (F-11). Delivery: as a file opened in Porto from Telegram, not typed. |
| Payments, Play Billing, RuStore Billing | RuStore Billing only as a separate build, otherwise the no-network thesis disappears for everyone. |
| CSV/TSV table with sort, DOCX (Mammoth), XLSX | DOCX is probably the second most frequent format from messengers and email: if the interview and the open_fail unsupported:docx counter confirm it, it outranks the CSV table. |
| List-detail, foldable panes, keyboard shortcuts, drag-and-drop | Post-gate. |
| Library export; bookmarks | Post-gate. |
| PRO composition | Not fixed now; do not introduce Tier/ProFeature/Entitlements. |
| AI, ML Kit, AppSearch semantic search | Removed entirely (ML Kit is a proprietary SDK; Google libraries tend to pull INTERNET at manifest merge). |
| F-Droid / open-source release | Depends on open decision 2. |