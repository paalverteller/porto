import { decodeBytes } from "@/lib/porto/format";
import { TEXT_PREVIEW_CHARS, type Block } from "@/lib/porto/types";

export type Fb2Result =
  | { blocks: Block[]; truncated: boolean }
  | { error: "corrupted" | "zip_bomb" | "too_large" };

function norm(value: string | null | undefined): string {
  return (value ?? "").replace(/\s+/g, " ").trim();
}

export function parseFb2(bytes: ArrayBuffer): Fb2Result {
  const text = decodeBytes(bytes);
  if (text.length > 8_000_000) return { error: "too_large" };
  const doc = new DOMParser().parseFromString(text, "application/xml");
  if (doc.querySelector("parsererror")) return { error: "corrupted" };
  const root = doc.documentElement;
  if (!root || root.localName.toLowerCase() !== "fictionbook") return { error: "corrupted" };

  const blocks: Block[] = [];
  let used = 0;
  let truncated = false;

  const pushText = (kind: "h" | "p", level: number, value: string): boolean => {
    const clean = norm(value);
    if (!clean) return true;
    if (used >= TEXT_PREVIEW_CHARS) {
      truncated = true;
      return false;
    }
    const slice = clean.slice(0, TEXT_PREVIEW_CHARS - used);
    used += slice.length;
    if (slice.length < clean.length) truncated = true;
    if (kind === "h") blocks.push({ t: "h", level, inlines: [{ t: "text", v: slice }] });
    else blocks.push({ t: "p", inlines: [{ t: "text", v: slice }] });
    return used < TEXT_PREVIEW_CHARS;
  };

  const title = norm(textByLocal(root, "book-title"));
  if (title) pushText("h", 1, title);

  const bodies = childrenByLocal(root, "body");
  for (const body of bodies) {
    if (truncated) break;
    walkSection(body, 1);
  }

  function walkSection(el: Element, depth: number) {
    if (truncated) return;
    for (const child of Array.from(el.children)) {
      if (truncated) return;
      const name = child.localName.toLowerCase();
      if (name === "title" || name === "subtitle") {
        const level = Math.min(6, name === "title" ? depth : depth + 1);
        if (!pushText("h", level, child.textContent ?? "")) return;
      } else if (name === "p" || name === "v") {
        if (!pushText("p", 0, child.textContent ?? "")) return;
      } else if (name === "section" || name === "body" || name === "poem" || name === "cite" || name === "stanza") {
        walkSection(child, name === "section" ? Math.min(6, depth + 1) : depth);
      } else if (child.children.length > 0) {
        walkSection(child, depth);
      }
    }
  }

  const plain = blocks.map((block) => (block.t === "h" || block.t === "p" ? block.inlines[0] : null));
  const produced = plain.reduce((sum, item) => sum + (item && item.t === "text" ? item.v.length : 0), 0);
  if (produced > text.length * 20 && produced > 500_000) return { error: "zip_bomb" };
  const paragraphs = blocks.filter((block) => block.t === "p" || block.t === "h");
  if (paragraphs.length === 0) return { error: "corrupted" };
  return { blocks, truncated };
}

function textByLocal(root: Element, name: string): string {
  const all = root.getElementsByTagName("*");
  for (const el of all) {
    if (el.localName.toLowerCase() === name) return el.textContent ?? "";
  }
  return "";
}

function childrenByLocal(root: Element, name: string): Element[] {
  return Array.from(root.children).filter((el) => el.localName.toLowerCase() === name);
}
