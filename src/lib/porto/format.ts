import { translate } from "@/lib/porto/i18n";
import {
  TEXT_PREVIEW_CHARS,
  type FormatId,
  type Locale,
} from "@/lib/porto/types";

const EXTENSIONS: Record<string, FormatId> = {
  txt: "txt",
  log: "log",
  json: "json",
  xml: "xml",
  csv: "csv",
  tsv: "tsv",
  md: "md",
  markdown: "md",
  pdf: "pdf",
  fb2: "fb2",
  epub: "epub",
  docx: "unsupported",
  xlsx: "unsupported",
  pptx: "unsupported",
  rtf: "unsupported",
  djvu: "unsupported",
  djv: "unsupported",
  vcf: "unsupported",
  vcard: "unsupported",
  odt: "unsupported",
  ics: "unsupported",
};

const PLAIN = new Set<FormatId>(["txt", "log", "json", "xml", "csv", "tsv"]);
const MONO_DEFAULT = new Set<FormatId>(["log", "json", "xml", "csv", "tsv"]);
const LISTEN = new Set<FormatId>([
  "txt",
  "md",
  "fb2",
  "epub",
  "log",
  "json",
  "xml",
  "csv",
  "tsv",
]);

export const FILE_ACCEPT = [
  ".txt",
  ".log",
  ".json",
  ".xml",
  ".csv",
  ".tsv",
  ".md",
  ".markdown",
  ".pdf",
  ".fb2",
  ".epub",
  ".docx",
  ".xlsx",
  ".pptx",
  ".rtf",
  ".djvu",
  ".djv",
  ".vcf",
  ".vcard",
  "text/plain",
  "text/markdown",
  "text/csv",
  "application/pdf",
  "application/epub+zip",
  "application/json",
  "application/xml",
  "text/xml",
].join(",");

export function extensionOf(name: string): string {
  const base = name.split(/[/\\]/).pop() ?? name;
  const dot = base.lastIndexOf(".");
  if (dot <= 0) return "";
  return base.slice(dot + 1).toLowerCase();
}

export function isPlainText(format: FormatId): boolean {
  return PLAIN.has(format);
}

export function isListenFormat(format: FormatId): boolean {
  return LISTEN.has(format);
}

export function prefersMono(format: FormatId, override: boolean | null): boolean {
  if (!PLAIN.has(format)) return false;
  if (override === null) return MONO_DEFAULT.has(format);
  return override;
}

function latin1Head(bytes: Uint8Array, count: number): string {
  const n = Math.min(bytes.length, count);
  let out = "";
  for (let i = 0; i < n; i += 1) out += String.fromCharCode(bytes[i] ?? 0);
  return out;
}

function looksBinary(bytes: Uint8Array): boolean {
  const n = Math.min(bytes.length, 1024);
  if (n === 0) return false;
  let weird = 0;
  for (let i = 0; i < n; i += 1) {
    const c = bytes[i] ?? 0;
    if (c === 0) return true;
    if (c < 9 || (c > 13 && c < 32)) weird += 1;
  }
  return weird / n > 0.1;
}

function sniffMagic(bytes: Uint8Array): FormatId | null {
  const head = latin1Head(bytes, 4096);
  const trimmed = head.trimStart();
  if (head.startsWith("%PDF")) return "pdf";
  if (trimmed.startsWith("{\\rtf")) return "unsupported";
  if (head.startsWith("AT&TFORM")) return "unsupported";
  if (trimmed.startsWith("BEGIN:VCARD")) return "unsupported";
  if (bytes.length >= 2 && bytes[0] === 0x50 && bytes[1] === 0x4b) {
    const lower = head.toLowerCase();
    if (lower.includes("application/epub+zip") || lower.includes("epub")) return "epub";
    if (
      lower.includes("word/") ||
      lower.includes("[content_types].xml") ||
      lower.includes("xl/") ||
      lower.includes("ppt/")
    ) {
      return "unsupported";
    }
    return "unsupported";
  }
  if (trimmed.toLowerCase().includes("<fictionbook")) return "fb2";
  if (trimmed.startsWith("{") || trimmed.startsWith("[")) return "json";
  if (trimmed.startsWith("<")) {
    const lower = trimmed.slice(0, 200).toLowerCase();
    if (lower.startsWith("<html") || lower.includes("<html")) return "unsupported";
    return "xml";
  }
  if (looksBinary(bytes)) return "unsupported";
  return "txt";
}

export function detectFormat(name: string, bytes: ArrayBuffer): FormatId {
  const ext = extensionOf(name);
  if (ext && EXTENSIONS[ext]) return EXTENSIONS[ext];
  return sniffMagic(new Uint8Array(bytes.slice(0, Math.min(bytes.byteLength, 8192)))) ?? "unsupported";
}

export function mimeFor(format: FormatId, fallback: string): string {
  if (fallback) return fallback;
  switch (format) {
    case "pdf":
      return "application/pdf";
    case "epub":
      return "application/epub+zip";
    case "json":
      return "application/json";
    case "xml":
    case "fb2":
      return "application/xml";
    case "md":
      return "text/markdown";
    case "csv":
      return "text/csv";
    case "tsv":
      return "text/tab-separated-values";
    default:
      return "text/plain";
  }
}

export function decodeBytes(bytes: ArrayBuffer): string {
  const u8 = new Uint8Array(bytes);
  if (u8.length >= 2 && u8[0] === 0xff && u8[1] === 0xfe) {
    return normalizeNewlines(new TextDecoder("utf-16le").decode(bytes));
  }
  if (u8.length >= 2 && u8[0] === 0xfe && u8[1] === 0xff) {
    return normalizeNewlines(new TextDecoder("utf-16be").decode(bytes));
  }
  let offset = 0;
  if (u8.length >= 3 && u8[0] === 0xef && u8[1] === 0xbb && u8[2] === 0xbf) offset = 3;
  const head = latin1Head(u8.subarray(0, 240), 240);
  const declared = /encoding\s*=\s*["']([^"']+)["']/i.exec(head)?.[1]?.toLowerCase() ?? "";
  if (declared.includes("1251") || declared.includes("windows-1251") || declared.includes("cp1251")) {
    return normalizeNewlines(safeDecode("windows-1251", u8.subarray(offset)));
  }
  const utf8 = new TextDecoder("utf-8", { fatal: false }).decode(u8.subarray(offset));
  const reps = utf8.split("\uFFFD").length - 1;
  if (reps >= 8 && reps / Math.max(utf8.length, 1) > 0.002) {
    return normalizeNewlines(safeDecode("windows-1251", u8.subarray(offset)));
  }
  return normalizeNewlines(utf8);
}

function safeDecode(label: string, bytes: Uint8Array): string {
  try {
    return new TextDecoder(label).decode(bytes);
  } catch {
    return new TextDecoder("utf-8", { fatal: false }).decode(bytes);
  }
}

function normalizeNewlines(text: string): string {
  return text.replace(/\r\n/g, "\n").replace(/\r/g, "\n");
}

export function clipText(text: string): { text: string; truncated: boolean } {
  if (text.length <= TEXT_PREVIEW_CHARS) return { text, truncated: false };
  return { text: text.slice(0, TEXT_PREVIEW_CHARS), truncated: true };
}

export function formatSize(bytes: number, locale: Locale): string {
  const loc = locale === "ru" ? "ru-RU" : "en-US";
  const n = (value: number) =>
    value.toLocaleString(loc, { maximumFractionDigits: 1, minimumFractionDigits: value >= 10 ? 0 : 1 });
  if (bytes < 1024) return locale === "ru" ? `${bytes} Б` : `${bytes} B`;
  if (bytes < 1024 * 1024) return locale === "ru" ? `${n(bytes / 1024)} КБ` : `${n(bytes / 1024)} KB`;
  return locale === "ru" ? `${n(bytes / (1024 * 1024))} МБ` : `${n(bytes / (1024 * 1024))} MB`;
}

export function formatWhen(ts: number, locale: Locale, now = Date.now()): string {
  const start = (value: number) => {
    const date = new Date(value);
    date.setHours(0, 0, 0, 0);
    return date.getTime();
  };
  const diff = Math.round((start(now) - start(ts)) / 86_400_000);
  if (diff <= 0) return translate(locale, "when_today");
  if (diff === 1) return translate(locale, "when_yesterday");
  if (diff < 7) return translate(locale, "when_days", { n: diff });
  return new Date(ts).toLocaleDateString(locale === "ru" ? "ru-RU" : "en-US", {
    day: "numeric",
    month: "short",
  });
}

export function chipLabel(format: FormatId, name: string): string {
  if (format !== "unsupported") return format.toUpperCase();
  const ext = extensionOf(name);
  return (ext || "file").toUpperCase();
}
