import { useState } from "react";
import { Check, Copy } from "lucide-react";
import type { TFunc } from "@/lib/porto/i18n";
import { blockPlain, inlinePlain } from "@/lib/porto/markdown";
import type { SearchPlan } from "@/lib/porto/search";
import type { Block, Inline } from "@/lib/porto/types";
import { Highlighted } from "@/components/porto/ui";

export function RichView({
  blocks,
  query,
  plan,
  active,
  t,
}: {
  blocks: Block[];
  query: string;
  plan: SearchPlan;
  active: number;
  t: TFunc;
}) {
  let cursor = 0;
  return (
    <div className="porto-prose">
      {blocks.map((block, index) => {
        const start = cursor;
        const hits = plan.hits[index] ?? [];
        cursor += hits.length;
        return (
          <BlockView
            key={index}
            block={block}
            query={query}
            hits={hits}
            start={start}
            active={active}
            t={t}
          />
        );
      })}
    </div>
  );
}

function Inlines({ inlines }: { inlines: Inline[] }) {
  return (
    <>
      {inlines.map((item, index) => {
        if (item.t === "bold") return <strong key={index}>{item.v}</strong>;
        if (item.t === "em") return <em key={index}>{item.v}</em>;
        if (item.t === "code") {
          return (
            <code key={index} className="rounded-md bg-surface px-1 font-mono text-[0.9em]">
              {item.v}
            </code>
          );
        }
        if (item.t === "link") {
          return (
            <span key={index}>
              {item.v} <span className="text-on-variant">({item.href})</span>
            </span>
          );
        }
        return <span key={index}>{item.v}</span>;
      })}
    </>
  );
}

function RichText({
  inlines,
  query,
  hits,
  start,
  active,
}: {
  inlines: Inline[];
  query: string;
  hits: SearchPlan["hits"][number];
  start: number;
  active: number;
}) {
  if (!query.trim()) return <Inlines inlines={inlines} />;
  return <Highlighted text={inlinePlain(inlines)} hits={hits} start={start} active={active} />;
}

function CodeBlock({
  code,
  query,
  hits,
  start,
  active,
  t,
}: {
  code: string;
  query: string;
  hits: SearchPlan["hits"][number];
  start: number;
  active: number;
  t: TFunc;
}) {
  const [done, setDone] = useState(false);
  return (
    <div className="relative my-3 rounded-2xl bg-surface">
      <button
        type="button"
        aria-label={done ? t("copied") : t("copy_action")}
        className="absolute top-1 right-1 grid size-12 place-items-center rounded-full"
        onClick={() => {
          void navigator.clipboard
            .writeText(code)
            .then(() => {
              setDone(true);
              window.setTimeout(() => setDone(false), 1200);
            })
            .catch(() => undefined);
        }}
      >
        {done ? <Check className="size-5" aria-hidden /> : <Copy className="size-5" aria-hidden />}
      </button>
      <pre className="overflow-x-auto p-4 pr-14 font-mono text-[0.875em] leading-5">
        {query.trim() ? <Highlighted text={code} hits={hits} start={start} active={active} /> : code}
      </pre>
    </div>
  );
}

function BlockView({
  block,
  query,
  hits,
  start,
  active,
  t,
}: {
  block: Block;
  query: string;
  hits: SearchPlan["hits"][number];
  start: number;
  active: number;
  t: TFunc;
}) {
  if (block.t === "h") {
    const level = Math.min(6, Math.max(1, block.level));
    const Tag = (`h${level}` as "h1" | "h2" | "h3" | "h4" | "h5" | "h6");
    const size =
      level === 1 ? "mt-6 text-[1.75em] leading-[1.28]" : level === 2 ? "mt-5 text-[1.375em] leading-[1.27]" : "mt-4 text-[1.125em] leading-[1.33]";
    return (
      <Tag className={`${size} font-medium`}>
        <RichText inlines={block.inlines} query={query} hits={hits} start={start} active={active} />
      </Tag>
    );
  }
  if (block.t === "p") {
    return (
      <p className="my-3">
        <RichText inlines={block.inlines} query={query} hits={hits} start={start} active={active} />
      </p>
    );
  }
  if (block.t === "quote") {
    return (
      <blockquote className="my-3 border-l-4 border-surface-highest py-1 pl-4">
        <RichText inlines={block.inlines} query={query} hits={hits} start={start} active={active} />
      </blockquote>
    );
  }
  if (block.t === "li") {
    return (
      <div className="my-1 flex gap-3" style={{ paddingLeft: `${block.depth * 24}px` }}>
        <span className="w-8 shrink-0 text-on-variant">{block.marker}</span>
        <span className="min-w-0 flex-1">
          <RichText inlines={block.inlines} query={query} hits={hits} start={start} active={active} />
        </span>
      </div>
    );
  }
  if (block.t === "code") {
    return <CodeBlock code={block.code} query={query} hits={hits} start={start} active={active} t={t} />;
  }
  if (block.t === "hr") {
    return (
      <div className="my-6 flex justify-center" role="separator">
        <div className="h-1 w-12 rounded-full bg-surface-highest" />
      </div>
    );
  }
  if (block.t === "img") {
    return (
      <figure className="my-4">
        <img src={block.src} alt={block.alt} className="max-w-full rounded-2xl" />
        {block.alt ? (
          <figcaption className="mt-2 text-[0.75em] leading-4 text-on-variant">
            {query.trim() ? (
              <Highlighted text={block.alt} hits={hits} start={start} active={active} />
            ) : (
              block.alt
            )}
          </figcaption>
        ) : null}
      </figure>
    );
  }
  if (query.trim()) {
    return (
      <pre className="my-3 overflow-x-auto rounded-2xl bg-surface p-3 font-mono text-[0.875em] leading-5">
        <Highlighted text={blockPlain(block)} hits={hits} start={start} active={active} />
      </pre>
    );
  }
  const header = block.header;
  return (
    <div className="my-3 overflow-x-auto">
      <table className="w-full border-collapse text-left text-[0.875em]">
        <tbody>
          {block.rows.map((row, rowIndex) => (
            <tr key={rowIndex} className={rowIndex % 2 === 1 ? "bg-surface" : undefined}>
              {row.map((cell, cellIndex) => {
                const Cell = header && rowIndex === 0 ? "th" : "td";
                return (
                  <Cell key={cellIndex} className="border-b border-surface-high px-3 py-3 align-top font-normal">
                    <span className={header && rowIndex === 0 ? "font-medium" : undefined}>
                      <Inlines inlines={cell} />
                    </span>
                  </Cell>
                );
              })}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
