import { detectFormat, mimeFor } from "@/lib/porto/format";
import {
  emptyOpens,
  FORMAT_IDS,
  MAX_FILE_BYTES,
  TTL_MS,
  type DocumentListItem,
  type DocumentRecord,
  type ErrorReason,
  type FormatId,
  type Metrics,
} from "@/lib/porto/types";
import { dayStamp } from "@/lib/porto/report";

const DB_NAME = "porto";
const DB_VERSION = 1;

export type IngestResult =
  | { ok: true; doc: DocumentRecord; reused: boolean }
  | { ok: false; reason: ErrorReason };

let dbPromise: Promise<IDBDatabase> | null = null;

function openDb(): Promise<IDBDatabase> {
  if (typeof indexedDB === "undefined") return Promise.reject(new Error("no-idb"));
  if (dbPromise) return dbPromise;
  dbPromise = new Promise((resolve, reject) => {
    const request = indexedDB.open(DB_NAME, DB_VERSION);
    request.onupgradeneeded = () => {
      const db = request.result;
      if (!db.objectStoreNames.contains("documents")) {
        db.createObjectStore("documents", { keyPath: "id" });
      }
      if (!db.objectStoreNames.contains("meta")) {
        db.createObjectStore("meta");
      }
    };
    request.onsuccess = () => resolve(request.result);
    request.onerror = () => {
      dbPromise = null;
      reject(request.error ?? new Error("idb-open"));
    };
  });
  return dbPromise;
}

function requestToPromise<T>(request: IDBRequest<T>): Promise<T> {
  return new Promise((resolve, reject) => {
    request.onsuccess = () => resolve(request.result);
    request.onerror = () => reject(request.error ?? new Error("idb"));
  });
}

function txDone(tx: IDBTransaction): Promise<void> {
  return new Promise((resolve, reject) => {
    tx.oncomplete = () => resolve();
    tx.onabort = () => reject(tx.error ?? new Error("aborted"));
    tx.onerror = () => reject(tx.error ?? new Error("idb"));
  });
}

async function sha256Hex(data: BufferSource): Promise<string> {
  const digest = await crypto.subtle.digest("SHA-256", data);
  const bytes = new Uint8Array(digest);
  let hex = "";
  for (const b of bytes) hex += b.toString(16).padStart(2, "0");
  return hex;
}

export async function fingerprintOf(bytes: ArrayBuffer): Promise<string> {
  if (bytes.byteLength <= 4 * 1024 * 1024) return sha256Hex(bytes);
  const head = bytes.slice(0, Math.min(8192, bytes.byteLength));
  const hex = await sha256Hex(head);
  return `q:${bytes.byteLength}:${hex}`;
}

function asArrayBuffer(value: unknown): ArrayBuffer | null {
  if (value instanceof ArrayBuffer) return value;
  if (ArrayBuffer.isView(value)) {
    const copy = new Uint8Array(value.byteLength);
    copy.set(new Uint8Array(value.buffer, value.byteOffset, value.byteLength));
    return copy.buffer;
  }
  return null;
}

function isFormat(value: unknown): value is FormatId {
  return typeof value === "string" && FORMAT_IDS.some((id) => id === value);
}

function readRecord(value: unknown): DocumentRecord | null {
  if (!value || typeof value !== "object") return null;
  const v = value as Record<string, unknown>;
  const bytes = asArrayBuffer(v.bytes);
  if (!bytes || typeof v.id !== "string" || typeof v.name !== "string") return null;
  const format = isFormat(v.format) ? v.format : "unsupported";
  return {
    id: v.id,
    name: v.name,
    mime: typeof v.mime === "string" ? v.mime : "",
    size: typeof v.size === "number" ? v.size : bytes.byteLength,
    format,
    addedAt: typeof v.addedAt === "number" ? v.addedAt : Date.now(),
    lastOpenedAt: typeof v.lastOpenedAt === "number" ? v.lastOpenedAt : Date.now(),
    progress: typeof v.progress === "number" ? clamp01(v.progress) : 0,
    position: typeof v.position === "number" ? v.position : 0,
    pinned: v.pinned === true,
    autoPinned: v.autoPinned === true,
    bytes,
    ttlExpiresAt: typeof v.ttlExpiresAt === "number" ? v.ttlExpiresAt : Date.now() + TTL_MS,
  };
}

function clamp01(n: number): number {
  if (Number.isNaN(n)) return 0;
  return Math.min(1, Math.max(0, n));
}

function toListItem(doc: DocumentRecord): DocumentListItem {
  return {
    id: doc.id,
    name: doc.name,
    mime: doc.mime,
    size: doc.size,
    format: doc.format,
    addedAt: doc.addedAt,
    lastOpenedAt: doc.lastOpenedAt,
    progress: doc.progress,
    position: doc.position,
    pinned: doc.pinned,
    autoPinned: doc.autoPinned,
    ttlExpiresAt: doc.ttlExpiresAt,
  };
}

async function readAll(db: IDBDatabase): Promise<DocumentRecord[]> {
  const tx = db.transaction("documents", "readonly");
  const rows = await requestToPromise(tx.objectStore("documents").getAll());
  await txDone(tx);
  if (!Array.isArray(rows)) return [];
  const docs: DocumentRecord[] = [];
  for (const row of rows) {
    const doc = readRecord(row);
    if (doc) docs.push(doc);
  }
  return docs;
}

async function putRaw(db: IDBDatabase, doc: DocumentRecord): Promise<void> {
  const tx = db.transaction("documents", "readwrite");
  tx.objectStore("documents").put(doc);
  await txDone(tx);
}

async function deleteIds(db: IDBDatabase, ids: string[]): Promise<void> {
  if (ids.length === 0) return;
  const tx = db.transaction("documents", "readwrite");
  const store = tx.objectStore("documents");
  for (const id of ids) store.delete(id);
  await txDone(tx);
}

function isQuota(error: unknown): boolean {
  return error instanceof DOMException && (error.name === "QuotaExceededError" || error.code === 22);
}

function normalizeMetrics(value: unknown): Metrics | null {
  if (!value || typeof value !== "object") return null;
  const v = value as Record<string, unknown>;
  const opens = emptyOpens();
  if (v.opens && typeof v.opens === "object") {
    const bag = v.opens as Record<string, unknown>;
    for (const id of FORMAT_IDS) {
      const n = bag[id];
      if (typeof n === "number" && Number.isFinite(n)) opens[id] = n;
    }
  }
  return {
    installDay: typeof v.installDay === "string" ? v.installDay : dayStamp(),
    opens,
    listenTaps: typeof v.listenTaps === "number" && Number.isFinite(v.listenTaps) ? v.listenTaps : 0,
  };
}

async function readMetrics(db: IDBDatabase): Promise<Metrics> {
  const tx = db.transaction("meta", "readonly");
  const raw = await requestToPromise(tx.objectStore("meta").get("metrics"));
  await txDone(tx);
  return normalizeMetrics(raw) ?? { installDay: dayStamp(), opens: emptyOpens(), listenTaps: 0 };
}

async function writeMetrics(db: IDBDatabase, metrics: Metrics): Promise<void> {
  const tx = db.transaction("meta", "readwrite");
  tx.objectStore("meta").put(metrics, "metrics");
  await txDone(tx);
}

export async function getMetrics(): Promise<Metrics> {
  const db = await openDb();
  const existing = await readMetrics(db);
  const tx = db.transaction("meta", "readonly");
  const raw = await requestToPromise(tx.objectStore("meta").get("metrics"));
  await txDone(tx);
  if (raw) return existing;
  await writeMetrics(db, existing);
  return existing;
}

export async function bumpOpen(format: FormatId): Promise<Metrics> {
  const db = await openDb();
  const metrics = await readMetrics(db);
  metrics.opens[format] = (metrics.opens[format] ?? 0) + 1;
  await writeMetrics(db, metrics);
  return metrics;
}

export async function bumpListen(): Promise<Metrics> {
  const db = await openDb();
  const metrics = await readMetrics(db);
  metrics.listenTaps += 1;
  await writeMetrics(db, metrics);
  return metrics;
}

async function sweep(db: IDBDatabase, docs: DocumentRecord[]): Promise<DocumentRecord[]> {
  const now = Date.now();
  const expired = docs.filter((doc) => doc.ttlExpiresAt < now && !doc.pinned && !doc.autoPinned);
  if (expired.length > 0) await deleteIds(db, expired.map((doc) => doc.id));
  const gone = new Set(expired.map((doc) => doc.id));
  return docs.filter((doc) => !gone.has(doc.id));
}

export async function listDocuments(): Promise<DocumentListItem[]> {
  const db = await openDb();
  const alive = await sweep(db, await readAll(db));
  return alive
    .map(toListItem)
    .sort((a, b) => b.lastOpenedAt - a.lastOpenedAt);
}

export async function getDocument(id: string): Promise<DocumentRecord | null> {
  const db = await openDb();
  const tx = db.transaction("documents", "readonly");
  const raw = await requestToPromise(tx.objectStore("documents").get(id));
  await txDone(tx);
  return readRecord(raw);
}

export async function deleteDocument(id: string): Promise<void> {
  const db = await openDb();
  await deleteIds(db, [id]);
}

export async function clearUnpinned(): Promise<void> {
  const db = await openDb();
  const docs = await readAll(db);
  const ids = docs.filter((doc) => !doc.pinned && !doc.autoPinned).map((doc) => doc.id);
  await deleteIds(db, ids);
}

export async function setPinned(id: string, pinned: boolean): Promise<DocumentRecord | null> {
  const db = await openDb();
  const doc = await getDocument(id);
  if (!doc) return null;
  const next = { ...doc, pinned };
  await putRaw(db, next);
  return next;
}

export async function touchOpen(id: string): Promise<DocumentRecord | null> {
  const db = await openDb();
  const doc = await getDocument(id);
  if (!doc) return null;
  const now = Date.now();
  const next = { ...doc, lastOpenedAt: now, ttlExpiresAt: now + TTL_MS };
  await putRaw(db, next);
  return next;
}

export async function saveProgress(
  id: string,
  position: number,
  progress: number,
): Promise<DocumentRecord | null> {
  const db = await openDb();
  const doc = await getDocument(id);
  if (!doc) return null;
  const p = clamp01(progress);
  let autoPinned = doc.autoPinned;
  if (p >= 0.98) autoPinned = false;
  else if (p >= 0.02) autoPinned = true;
  const next = { ...doc, position: clamp01(position), progress: p, autoPinned };
  await putRaw(db, next);
  return next;
}

export async function ingestBytes(
  name: string,
  mime: string,
  bytes: ArrayBuffer,
): Promise<IngestResult> {
  if (bytes.byteLength > MAX_FILE_BYTES) return { ok: false, reason: "too_large" };
  try {
    const db = await openDb();
    const id = await fingerprintOf(bytes);
    const format = detectFormat(name, bytes);
    const now = Date.now();
    const tx = db.transaction("documents", "readonly");
    const existingRaw = await requestToPromise(tx.objectStore("documents").get(id));
    await txDone(tx);
    const existing = readRecord(existingRaw);
    if (existing) {
      const next: DocumentRecord = {
        ...existing,
        name: name || existing.name,
        mime: mimeFor(format, mime || existing.mime),
        size: bytes.byteLength,
        format,
        bytes,
        lastOpenedAt: now,
        ttlExpiresAt: now + TTL_MS,
      };
      await putRaw(db, next);
      return { ok: true, doc: next, reused: true };
    }
    const doc: DocumentRecord = {
      id,
      name: name || "untitled",
      mime: mimeFor(format, mime),
      size: bytes.byteLength,
      format,
      addedAt: now,
      lastOpenedAt: now,
      progress: 0,
      position: 0,
      pinned: false,
      autoPinned: false,
      bytes,
      ttlExpiresAt: now + TTL_MS,
    };
    await putRaw(db, doc);
    return { ok: true, doc, reused: false };
  } catch (error) {
    if (isQuota(error)) return { ok: false, reason: "storage" };
    return { ok: false, reason: "generic" };
  }
}

export async function ingestFile(file: File): Promise<IngestResult> {
  if (file.size > MAX_FILE_BYTES) return { ok: false, reason: "too_large" };
  try {
    const bytes = await file.arrayBuffer();
    return ingestBytes(file.name, file.type, bytes);
  } catch (error) {
    if (isQuota(error)) return { ok: false, reason: "storage" };
    return { ok: false, reason: "generic" };
  }
}
