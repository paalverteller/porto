# Reader capability matrix - patch 44

Status: implementation inventory. Runtime verification is pending.

The active viewer remains separate from the experimental engine stack.
This matrix describes reachable behavior, not the final beta promise.

| Format | Extensions | MIME examples | Recognition | Active renderer | Limitations |
|---|---|---|---|---|---|
| Plain text | txt | text/plain | Name or MIME, binary rejection | Selectable source | First 2 MiB |
| Logs | log | text/plain | Extension | Monospace source | First 2 MiB |
| JSON | json | application/json | MIME or name | Monospace source | No tree |
| XML | xml | application/xml, text/xml | MIME or name | Monospace source | No tree |
| Delimited | csv, tsv | text/csv, text/tab-separated-values | MIME or name, compound rejection | Monospace source | No table mode |
| Markdown | md, markdown | text/markdown | MIME or name | Plain source | Rich renderer not wired |
| HTML | html, htm, xhtml | text/html | Existing source compatibility | Plain source | No network or browser rendering |
| PDF | pdf | application/pdf | PDF signature wins over name | Platform PdfRenderer | No search, selectable text or password entry |
| EPUB | epub | application/epub+zip | ZIP candidate, container and OPF checked by reader | Chapter text | Partial XHTML, no images or navigation |
| FB2 | fb2 | application/x-fictionbook+xml | FictionBook header or hint | External fallback | Dedicated active renderer unavailable |
| DOCX | docx | application/vnd.openxmlformats-officedocument.wordprocessingml.document | ZIP candidate, document part | Existing interim extraction | Partial; policy approval outstanding |
| ODT | odt | application/vnd.oasis.opendocument.text | ZIP candidate, content part | Existing interim extraction | Partial; policy approval outstanding |
| Legacy Office | doc, xls, ppt | Various | Refused extension or compound signature | External fallback | No internal renderer |
| Ordinary ZIP | zip | application/zip | ZIP without approved archive hint | External fallback | Not classified as EPUB |
| Unknown binary | Any | Various | Signature and bounded binary heuristic | External fallback | Heuristic, not a security guarantee |

## Decisions retained

- No expansion into XLSX, PPTX, RTF or new Office families.
- Existing DOCX and ODT compatibility is preserved in the interim application.
  The normative model continues to reject those formats until scope is resolved.
- HTML remains source text. No WebView, remote resource loader or network library.
- The manifest can receive FB2; it is not advertised as internally rendered.
- UTF-8, UTF-16 BOM, XML encoding declarations and a Windows-1251 fallback
  are supported by the interim text decoder. Detection is heuristic.

## Capability limits

No active reader currently offers in-document search, an outline sheet or
persistent Room-backed reading position.

Text and extracted documents support selection within the existing Compose
selection boundaries. PDF pages remain images.

A protected PDF displays a message. PDF signing still produces a flattened
image-based copy and does not constitute a cryptographic signature.

A content header is evidence for routing, not evidence that a PDF or archive
is well formed. Actual parser failures remain recoverable reader errors.

## Remaining verification

Test misleading extensions, null MIME, compound authorities, short reads,
corrupted archives, revoked grants, real messenger attachments and external
chooser behavior on disposable devices.

Resolve the existing Office scope discrepancy before engine migration.

## Project references

- [Current implementation status](../PROJECT_STATUS.md)
- [Engineering quality requirements](../QUALITY.md)
- [Product roadmap](../ROADMAP.md)
- [Premium interface proposal](../design/045-premium-reader.md)
- [Documentation index](../INDEX.md)

The interface proposal does not add document-format support.
Capability claims remain subject to implementation and verification.
