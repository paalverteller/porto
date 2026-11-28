import type { Block, Inline } from "@/lib/porto/types";

export function inlinePlain(inlines: Inline[]): string {
  return inlines
    .map((item) => (item.t === "link" ? `${item.v} (${item.href})` : item.v))
    .join("");
}

export function blockPlain(block: Block): string {
  switch (block.t) {
    case "h":
    case "p":
    case "quote":
    case "li":
      return inlinePlain(block.inlines);
    case "code":
      return block.code;
    case "table":
      return block.rows.map((row) => row.map((cell) => inlinePlain(cell)).join("\t")).join("\n");
    case "img":
      return block.alt;
    case "hr":
      return "";
    default:
      return "";
  }
}

export function parseInlines(input: string): Inline[] {
  const out: Inline[] = [];
  let i = 0;
  let buf = "";
  const flush = () => {
    if (!buf) return;
    out.push({ t: "text", v: buf });
    buf = "";
  };
  while (i < input.length) {
    if (input[i] === "`") {
      const end = input.indexOf("`", i + 1);
      if (end > i) {
        flush();
        out.push({ t: "code", v: input.slice(i + 1, end) });
        i = end + 1;
        continue;
      }
    }
    if (input.startsWith("**", i)) {
      const end = input.indexOf("**", i + 2);
      if (end > i + 1) {
        flush();
        out.push({ t: "bold", v: input.slice(i + 2, end) });
        i = end + 2;
        continue;
      }
    }
    if (input[i] === "_" && input[i + 1] !== "_") {
      const end = input.indexOf("_", i + 1);
      if (end > i + 1 && !input.slice(i + 1, end).includes(" ")) {
        flush();
        out.push({ t: "em", v: input.slice(i + 1, end) });
        i = end + 1;
        continue;
      }
    }
    if (input[i] === "*" && input[i + 1] !== "*") {
      const end = input.indexOf("*", i + 1);
      if (end > i + 1) {
        flush();
        out.push({ t: "em", v: input.slice(i + 1, end) });
        i = end + 1;
        continue;
      }
    }
    if (input[i] === "[") {
      const match = /^\[([^\]]+)\]\(([^)\s]+)\)/.exec(input.slice(i));
      if (match) {
        flush();
        out.push({ t: "link", v: match[1] ?? "", href: match[2] ?? "" });
        i += match[0].length;
        continue;
      }
    }
    buf += input[i];
    i += 1;
  }
  flush();
  return out.length > 0 ? out : [{ t: "text", v: input }];
}

function isHr(line: string): boolean {
  return /^(-{3,}|\*{3,}|_{3,})\s*$/.test(line.trim());
}

function isBlockStart(line: string): boolean {
  if (isHr(line)) return true;
  if (/^```/.test(line)) return true;
  if (/^(#{1,6})\s+/.test(line)) return true;
  if (/^>\s?/.test(line)) return true;
  if (/^\s*([-*+]|\d+\.)\s+/.test(line)) return true;
  if (line.includes("|")) return true;
  return false;
}

function splitRow(line: string): string[] {
  let s = line.trim();
  if (s.startsWith("|")) s = s.slice(1);
  if (s.endsWith("|")) s = s.slice(0, -1);
  return s.split("|").map((cell) => cell.trim());
}

function isTableSep(line: string): boolean {
  return /^\s*\|?\s*:?-{3,}/.test(line) && line.includes("-");
}

export function parseMarkdown(src: string): Block[] {
  const lines = src.replace(/\r\n/g, "\n").split("\n");
  const blocks: Block[] = [];
  let i = 0;
  while (i < lines.length) {
    const line = lines[i] ?? "";
    if (line.trim() === "") {
      i += 1;
      continue;
    }
    if (line.startsWith("```")) {
      const buf: string[] = [];
      i += 1;
      while (i < lines.length && !(lines[i] ?? "").startsWith("```")) {
        buf.push(lines[i] ?? "");
        i += 1;
      }
      if (i < lines.length) i += 1;
      blocks.push({ t: "code", code: buf.join("\n") });
      continue;
    }
    if (isHr(line)) {
      blocks.push({ t: "hr" });
      i += 1;
      continue;
    }
    const heading = /^(#{1,6})\s+(.*)$/.exec(line);
    if (heading) {
      blocks.push({
        t: "h",
        level: heading[1]?.length ?? 1,
        inlines: parseInlines(heading[2] ?? ""),
      });
      i += 1;
      continue;
    }
    if (line.startsWith(">")) {
      const buf: string[] = [];
      while (i < lines.length && (lines[i] ?? "").startsWith(">")) {
        buf.push((lines[i] ?? "").replace(/^>\s?/, ""));
        i += 1;
      }
      blocks.push({ t: "quote", inlines: parseInlines(buf.join(" ")) });
      continue;
    }
    if (/^\s*([-*+]|\d+\.)\s+/.test(line)) {
      while (i < lines.length && /^\s*([-*+]|\d+\.)\s+/.test(lines[i] ?? "")) {
        const match = /^(\s*)([-*+]|\d+\.)\s+(.*)$/.exec(lines[i] ?? "");
        if (!match) break;
        const depth = Math.floor((match[1] ?? "").length / 2);
        const token = match[2] ?? "-";
        const ordered = /\d/.test(token);
        blocks.push({
          t: "li",
          depth,
          marker: ordered ? token : "•",
          inlines: parseInlines(match[3] ?? ""),
        });
        i += 1;
      }
      continue;
    }
    if (line.includes("|") && i + 1 < lines.length && isTableSep(lines[i + 1] ?? "")) {
      const header = splitRow(line);
      i += 2;
      const body: string[][] = [];
      while (i < lines.length && (lines[i] ?? "").includes("|") && (lines[i] ?? "").trim() !== "") {
        body.push(splitRow(lines[i] ?? ""));
        i += 1;
      }
      blocks.push({
        t: "table",
        header: true,
        rows: [header.map((cell) => parseInlines(cell)), ...body.map((row) => row.map((cell) => parseInlines(cell)))],
      });
      continue;
    }
    const buf = [line];
    i += 1;
    while (i < lines.length && (lines[i] ?? "").trim() !== "" && !isBlockStart(lines[i] ?? "")) {
      buf.push(lines[i] ?? "");
      i += 1;
    }
    blocks.push({ t: "p", inlines: parseInlines(buf.join(" ")) });
  }
  return blocks;
}
