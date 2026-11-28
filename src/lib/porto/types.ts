export type Locale = "ru" | "en";

export type ThemeMode = "system" | "light" | "dark";

export type FormatId =
  | "txt"
  | "log"
  | "json"
  | "xml"
  | "csv"
  | "tsv"
  | "md"
  | "pdf"
  | "fb2"
  | "epub"
  | "unsupported";

export type ErrorReason =
  | "unsupported"
  | "corrupted"
  | "too_large"
  | "storage"
  | "zip_bomb"
  | "generic";

export interface DocumentRecord {
  id: string;
  name: string;
  mime: string;
  size: number;
  format: FormatId;
  addedAt: number;
  lastOpenedAt: number;
  progress: number;
  position: number;
  pinned: boolean;
  autoPinned: boolean;
  bytes: ArrayBuffer;
  ttlExpiresAt: number;
}

export type DocumentListItem = Omit<DocumentRecord, "bytes">;

export interface Metrics {
  installDay: string;
  opens: Record<FormatId, number>;
  listenTaps: number;
}

export type Inline =
  | { t: "text"; v: string }
  | { t: "bold"; v: string }
  | { t: "em"; v: string }
  | { t: "code"; v: string }
  | { t: "link"; v: string; href: string };

export type Block =
  | { t: "h"; level: number; inlines: Inline[] }
  | { t: "p"; inlines: Inline[] }
  | { t: "quote"; inlines: Inline[] }
  | { t: "code"; code: string }
  | { t: "li"; depth: number; marker: string; inlines: Inline[] }
  | { t: "hr" }
  | { t: "img"; src: string; alt: string }
  | { t: "table"; rows: Inline[][][]; header: boolean };

export const FORMAT_IDS: FormatId[] = [
  "txt",
  "log",
  "json",
  "xml",
  "csv",
  "tsv",
  "md",
  "pdf",
  "fb2",
  "epub",
  "unsupported",
];

export const TEXT_PREVIEW_CHARS = 2_000_000;
export const MAX_FILE_BYTES = 80 * 1024 * 1024;
export const TTL_MS = 14 * 24 * 60 * 60 * 1000;

export function emptyOpens(): Record<FormatId, number> {
  return {
    txt: 0,
    log: 0,
    json: 0,
    xml: 0,
    csv: 0,
    tsv: 0,
    md: 0,
    pdf: 0,
    fb2: 0,
    epub: 0,
    unsupported: 0,
  };
}
