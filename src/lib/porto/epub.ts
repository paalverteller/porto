import JSZip from "jszip";
import { TEXT_PREVIEW_CHARS, type Block, type Inline } from "@/lib/porto/types";

export type EpubResult =
  | { blocks: Block[]; urls: string[]; truncated: boolean }
  | { error: "corrupted" | "zip_bomb" };

const TEXT_READ_CAP = 20 * 1024 * 1024;

interface ZipStat {
  uncompressed: number;
  compressed: number;
}

function entrySizes(entry: JSZip.JSZipObject): ZipStat {
  const bag = entry as unknown as { _data?: { uncompressedSize?: number; compressedSize?: number } };
  const data = bag._data;
  return {
    uncompressed: typeof data?.uncompressedSize === "number" ? data.uncompressedSize : 0,
    compressed: typeof data?.compressedSize === "number" ? data.compressedSize : 0,
  };
}

function isBomb(stat: ZipStat): boolean {
  if (stat.uncompressed > 30 * 1024 * 1024) return true;
  if (stat.compressed > 0 && stat.uncompressed / stat.compressed > 80 && stat.uncompressed > 1_000_000) {
    return true;
  }
  return false;
}

function findZip(zip: JSZip, path: string): JSZip.JSZipObject | null {
  const cleaned = path.replace(/^\/+/, "");
  let decoded = cleaned;
  try {
    decoded = decodeURIComponent(cleaned);
  } catch {
    decoded = cleaned;
  }
  for (const candidate of [cleaned, decoded]) {
    const hit = zip.file(candidate);
    if (hit && !hit.dir) return hit;
  }
  const lower = decoded.toLowerCase();
  let found: JSZip.JSZipObject | null = null;
  zip.forEach((rel, entry) => {
    if (found || entry.dir) return;
    if (rel.replace(/^\/+/, "").toLowerCase() === lower) found = entry;
  });
  return found;
}

function joinPath(base: string, rel: string): string {
  if (/^[a-z][a-z0-9+.-]*:/i.test(rel)) return rel;
  const raw = rel.startsWith("/") ? rel.slice(1) : `${base}${rel}`;
  const out: string[] = [];
  for (const part of raw.split("/")) {
    if (!part || part === ".") continue;
    if (part === "..") out.pop();
    else {
      try {
        out.push(decodeURIComponent(part));
      } catch {
        out.push(part);
      }
    }
  }
  return out.join("/");
}

function dirname(path: string): string {
  const i = path.lastIndexOf("/");
  return i >= 0 ? path.slice(0, i + 1) : "";
}

function norm(value: string | null | undefined): string {
  return (value ?? "").replace(/\s+/g, " ").trim();
}

function localNameIs(el: Element, name: string): boolean {
  return el.localName.toLowerCase() === name;
}

function firstByLocal(root: ParentNode, name: string): Element | null {
  const all = root.querySelectorAll("*");
  for (const el of all) {
    if (el.localName.toLowerCase() === name) return el;
  }
  return null;
}

function attr(el: Element, name: string): string {
  const direct = el.getAttribute(name);
  if (direct) return direct;
  for (const item of el.attributes) {
    if (item.localName.toLowerCase() === name.toLowerCase()) return item.value;
  }
  return "";
}

export async function parseEpub(bytes: ArrayBuffer): Promise<EpubResult> {
  const urls: string[] = [];
  const revoke = () => {
    for (const url of urls) URL.revokeObjectURL(url);
    urls.length = 0;
  };
  let zip: JSZip;
  try {
    zip = await JSZip.loadAsync(bytes);
  } catch {
    return { error: "corrupted" };
  }

  let totalUncompressed = 0;
  let bomb = false;
  zip.forEach((_rel, entry) => {
    if (entry.dir) return;
    const stat = entrySizes(entry);
    totalUncompressed += stat.uncompressed;
    if (isBomb(stat)) bomb = true;
  });
  if (bomb || totalUncompressed > 80 * 1024 * 1024) {
    return { error: "zip_bomb" };
  }

  const container = findZip(zip, "META-INF/container.xml");
  if (!container) return { error: "corrupted" };
  let containerXml = "";
  try {
    containerXml = await container.async("string");
  } catch {
    return { error: "corrupted" };
  }
  const containerDoc = new DOMParser().parseFromString(containerXml, "application/xml");
  if (containerDoc.querySelector("parsererror")) return { error: "corrupted" };
  const rootfile = firstByLocal(containerDoc, "rootfile");
  const opfPath = rootfile ? attr(rootfile, "full-path") : "";
  if (!opfPath) return { error: "corrupted" };
  const opfEntry = findZip(zip, opfPath);
  if (!opfEntry) return { error: "corrupted" };
  let opfXml = "";
  try {
    opfXml = await opfEntry.async("string");
  } catch {
    return { error: "corrupted" };
  }
  const opf = new DOMParser().parseFromString(opfXml, "application/xml");
  if (opf.querySelector("parsererror")) return { error: "corrupted" };

  const metadata = firstByLocal(opf, "metadata");
  const title = norm(metadata ? firstByLocal(metadata, "title")?.textContent : "");
  const manifest = new Map<string, { href: string; type: string }>();
  const manifestEl = firstByLocal(opf, "manifest");
  if (manifestEl) {
    for (const item of Array.from(manifestEl.children)) {
      if (!localNameIs(item, "item")) continue;
      const id = attr(item, "id");
      const href = attr(item, "href");
      const type = attr(item, "media-type");
      if (id && href) manifest.set(id, { href, type });
    }
  }
  const spine = firstByLocal(opf, "spine");
  const order: string[] = [];
  if (spine) {
    for (const item of Array.from(spine.children)) {
      if (!localNameIs(item, "itemref")) continue;
      const idref = attr(item, "idref");
      if (idref) order.push(idref);
    }
  }
  if (order.length === 0) return { error: "corrupted" };

  const base = dirname(opfPath.replace(/^\/+/, ""));
  const blocks: Block[] = [];
  let used = 0;
  let rawRead = 0;
  let truncated = false;
  if (title) {
    blocks.push({ t: "h", level: 1, inlines: [{ t: "text", v: title.slice(0, 500) }] });
    used += Math.min(title.length, 500);
  }

  const imageCache = new Map<string, string>();

  const imageUrl = async (path: string): Promise<string | null> => {
    if (imageCache.has(path)) return imageCache.get(path) ?? null;
    const entry = findZip(zip, path);
    if (!entry) return null;
    const stat = entrySizes(entry);
    if (isBomb(stat) || stat.uncompressed > 8 * 1024 * 1024) return null;
    try {
      const blob = await entry.async("blob");
      const type = blob.type || guessImageType(path);
      const url = URL.createObjectURL(type ? new Blob([blob], { type }) : blob);
      urls.push(url);
      imageCache.set(path, url);
      return url;
    } catch {
      return null;
    }
  };

  for (const idref of order) {
    if (truncated || used >= TEXT_PREVIEW_CHARS || rawRead >= TEXT_READ_CAP) {
      truncated = true;
      break;
    }
    const item = manifest.get(idref);
    if (!item) continue;
    const type = item.type.toLowerCase();
    const hrefLower = item.href.toLowerCase();
    const isHtml =
      type.includes("html") ||
      type.includes("xml") ||
      hrefLower.endsWith(".xhtml") ||
      hrefLower.endsWith(".html") ||
      hrefLower.endsWith(".htm");
    if (!isHtml) continue;
    const path = joinPath(base, item.href);
    const entry = findZip(zip, path);
    if (!entry) continue;
    const stat = entrySizes(entry);
    if (isBomb(stat)) {
      revoke();
      return { error: "zip_bomb" };
    }
    if (stat.uncompressed > 2_000_000) {
      truncated = true;
      continue;
    }
    let html = "";
    try {
      html = await entry.async("string");
    } catch {
      continue;
    }
    rawRead += html.length;
    if (rawRead > TEXT_READ_CAP) {
      truncated = true;
      break;
    }
    const before = used;
    await htmlToBlocks(html, path, blocks, () => used, (n) => {
      used = n;
    }, () => {
      truncated = true;
    }, imageUrl);
    if (used === before && html.length > 0 && blocks.length === (title ? 1 : 0)) {
      const fallback = norm(stripTags(html));
      if (fallback) {
        const slice = fallback.slice(0, TEXT_PREVIEW_CHARS - used);
        used += slice.length;
        blocks.push({ t: "p", inlines: [{ t: "text", v: slice }] });
      }
    }
    if (used >= TEXT_PREVIEW_CHARS) truncated = true;
  }

  const readable = blocks.some((block) => block.t === "p" || block.t === "h" || block.t === "li");
  if (!readable) {
    revoke();
    return { error: "corrupted" };
  }
  return { blocks, urls: [...urls], truncated };
}

function guessImageType(path: string): string {
  const lower = path.toLowerCase();
  if (lower.endsWith(".png")) return "image/png";
  if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
  if (lower.endsWith(".gif")) return "image/gif";
  if (lower.endsWith(".webp")) return "image/webp";
  if (lower.endsWith(".svg")) return "image/svg+xml";
  return "";
}

function stripTags(html: string): string {
  return html.replace(/<script[\s\S]*?<\/script>/gi, " ").replace(/<style[\s\S]*?<\/style>/gi, " ").replace(/<[^>]+>/g, " ");
}

async function htmlToBlocks(
  html: string,
  chapterPath: string,
  blocks: Block[],
  getUsed: () => number,
  setUsed: (n: number) => void,
  markTruncated: () => void,
  imageUrl: (path: string) => Promise<string | null>,
): Promise<void> {
  const doc = new DOMParser().parseFromString(html, "text/html");
  doc.querySelectorAll("script, style, noscript, iframe, object, link, template").forEach((node) => {
    node.remove();
  });
  const chapterBase = dirname(chapterPath);

  const take = (value: string): string | null => {
    const clean = norm(value);
    if (!clean) return null;
    const used = getUsed();
    if (used >= TEXT_PREVIEW_CHARS) {
      markTruncated();
      return null;
    }
    const slice = clean.slice(0, TEXT_PREVIEW_CHARS - used);
    setUsed(used + slice.length);
    if (slice.length < clean.length) markTruncated();
    return slice;
  };

  const textInlines = (value: string): Inline[] | null => {
    const slice = take(value);
    if (!slice) return null;
    return [{ t: "text", v: slice }];
  };

  async function walk(node: Element): Promise<void> {
    if (getUsed() >= TEXT_PREVIEW_CHARS) return;
    for (const child of Array.from(node.children)) {
      if (getUsed() >= TEXT_PREVIEW_CHARS) return;
      const tag = child.tagName.toLowerCase();
      if (/^h[1-6]$/.test(tag)) {
        const inlines = textInlines(child.textContent ?? "");
        if (inlines) blocks.push({ t: "h", level: Number(tag[1]), inlines });
        continue;
      }
      if (tag === "p") {
        const inlines = textInlines(child.textContent ?? "");
        if (inlines) blocks.push({ t: "p", inlines });
        continue;
      }
      if (tag === "blockquote") {
        const inlines = textInlines(child.textContent ?? "");
        if (inlines) blocks.push({ t: "quote", inlines });
        continue;
      }
      if (tag === "pre") {
        const slice = take(child.textContent ?? "");
        if (slice) blocks.push({ t: "code", code: slice });
        continue;
      }
      if (tag === "hr") {
        blocks.push({ t: "hr" });
        continue;
      }
      if (tag === "img") {
        await pushImage(child);
        continue;
      }
      if (tag === "ul" || tag === "ol") {
        await walkList(child, tag === "ol", 0);
        continue;
      }
      if (tag === "table") {
        pushTable(child);
        continue;
      }
      if (tag === "br") continue;
      if (child.children.length === 0) {
        const inlines = textInlines(child.textContent ?? "");
        if (inlines) blocks.push({ t: "p", inlines });
      } else {
        const images = child.querySelectorAll("img");
        if (images.length === 0 && child.querySelectorAll("p, h1, h2, h3, h4, h5, h6, li, blockquote, pre, table").length === 0) {
          const inlines = textInlines(child.textContent ?? "");
          if (inlines) blocks.push({ t: "p", inlines });
        } else {
          await walk(child);
        }
      }
    }
  }

  async function walkList(list: Element, ordered: boolean, depth: number): Promise<void> {
    let index = 1;
    for (const li of Array.from(list.children)) {
      if (li.tagName.toLowerCase() !== "li") continue;
      if (getUsed() >= TEXT_PREVIEW_CHARS) return;
      const own: string[] = [];
      for (const node of Array.from(li.childNodes)) {
        if (node instanceof Element && (node.tagName === "UL" || node.tagName === "OL")) continue;
        own.push(node.textContent ?? "");
      }
      const inlines = textInlines(own.join(" "));
      if (inlines) {
        blocks.push({
          t: "li",
          depth,
          marker: ordered ? `${index}.` : "•",
          inlines,
        });
      }
      index += 1;
      for (const nested of Array.from(li.children)) {
        const nestedTag = nested.tagName.toLowerCase();
        if (nestedTag === "ul" || nestedTag === "ol") {
          await walkList(nested, nestedTag === "ol", depth + 1);
        }
      }
    }
  }

  function pushTable(table: Element) {
    const rows: Inline[][][] = [];
    let header = false;
    const trs = table.querySelectorAll("tr");
    trs.forEach((tr, rowIndex) => {
      const cells: Inline[][] = [];
      let rowHeader = false;
      for (const cell of Array.from(tr.children)) {
        const cellTag = cell.tagName.toLowerCase();
        if (cellTag !== "td" && cellTag !== "th") continue;
        if (cellTag === "th") rowHeader = true;
        const inlines = textInlines(cell.textContent ?? "");
        cells.push(inlines ?? [{ t: "text", v: "" }]);
      }
      if (rowIndex === 0 && rowHeader) header = true;
      if (cells.length > 0) rows.push(cells);
    });
    if (rows.length > 0) blocks.push({ t: "table", rows, header });
  }

  async function pushImage(img: Element): Promise<void> {
    const src = img.getAttribute("src") ?? "";
    const alt = norm(img.getAttribute("alt"));
    if (!src || /^https?:/i.test(src) || src.startsWith("//")) return;
    if (src.startsWith("data:image/")) {
      blocks.push({ t: "img", src, alt });
      return;
    }
    const path = joinPath(chapterBase, src);
    const url = await imageUrl(path);
    if (url) blocks.push({ t: "img", src: url, alt });
  }

  if (doc.body) await walk(doc.body);
}
