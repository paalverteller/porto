import { useEffect, useLayoutEffect, useMemo, useRef, useState, type ReactNode, type UIEvent } from "react";
import {
  ALargeSmall,
  ArrowLeft,
  ChevronLeft,
  ChevronRight,
  MoreVertical,
  Search,
  Volume2,
} from "lucide-react";
import type { TFunc } from "@/lib/porto/i18n";
import { errorMessageKey } from "@/lib/porto/i18n";
import { parseEpub } from "@/lib/porto/epub";
import { parseFb2 } from "@/lib/porto/fb2";
import { clipText, decodeBytes, isListenFormat, isPlainText, prefersMono } from "@/lib/porto/format";
import { blockPlain, parseMarkdown } from "@/lib/porto/markdown";
import { planSearch } from "@/lib/porto/search";
import type { PortoSettings } from "@/lib/porto/settings";
import { roundStep } from "@/lib/porto/settings";
import type { Block, DocumentRecord, ErrorReason, ThemeMode } from "@/lib/porto/types";
import { RichView } from "@/components/porto/RichView";
import { cx, ErrorPane, GradientSpinner, Highlighted, Segmented, Sheet } from "@/components/porto/ui";

type Model =
  | { phase: "loading" }
  | { phase: "error"; reason: ErrorReason }
  | { phase: "pdf"; url: string }
  | { phase: "text"; text: string; truncated: boolean }
  | { phase: "rich"; blocks: Block[]; truncated: boolean };

type SheetName = "search" | "appearance" | "listen";

export function ViewerScreen({
  t,
  doc,
  settings,
  onSettings,
  onBack,
  onTogglePin,
  onProgress,
  onListen,
}: {
  t: TFunc;
  doc: DocumentRecord;
  settings: PortoSettings;
  onSettings: (patch: Partial<PortoSettings>) => void;
  onBack: () => void;
  onTogglePin: () => void;
  onProgress: (position: number, progress: number) => void;
  onListen: () => void;
}) {
  const [model, setModel] = useState<Model>({ phase: "loading" });
  const [sheet, setSheet] = useState<SheetName | null>(null);
  const [menu, setMenu] = useState(false);
  const [chrome, setChrome] = useState(true);
  const [pill, setPill] = useState<number | null>(null);
  const [find, setFind] = useState("");
  const [active, setActive] = useState(0);
  const scrollerRef = useRef<HTMLDivElement>(null);
  const menuRef = useRef<HTMLDivElement>(null);
  const initialPosition = useRef(doc.position);
  const latest = useRef({ position: doc.position, progress: doc.progress });
  const restored = useRef(false);
  const lastY = useRef(0);
  const chromeRef = useRef(true);
  const sheetRef = useRef<SheetName | null>(null);
  const saveTimer = useRef(0);
  const pillTimer = useRef(0);
  const pillHide = useRef(0);
  const onProgressRef = useRef(onProgress);
  onProgressRef.current = onProgress;
  sheetRef.current = sheet;

  useEffect(() => {
    let cancel = false;
    const imageUrls: string[] = [];
    let pdfUrl: string | null = null;
    setModel({ phase: "loading" });
    void (async () => {
      try {
        if (doc.format === "unsupported") {
          if (!cancel) setModel({ phase: "error", reason: "unsupported" });
          return;
        }
        if (doc.format === "pdf") {
          pdfUrl = URL.createObjectURL(new Blob([doc.bytes], { type: "application/pdf" }));
          if (cancel) {
            URL.revokeObjectURL(pdfUrl);
            return;
          }
          setModel({ phase: "pdf", url: pdfUrl });
          return;
        }
        if (doc.format === "epub") {
          const parsed = await parseEpub(doc.bytes);
          if ("error" in parsed) {
            if (!cancel) setModel({ phase: "error", reason: parsed.error === "zip_bomb" ? "zip_bomb" : "corrupted" });
            return;
          }
          if (cancel) {
            parsed.urls.forEach((url) => URL.revokeObjectURL(url));
            return;
          }
          imageUrls.push(...parsed.urls);
          setModel({ phase: "rich", blocks: parsed.blocks, truncated: parsed.truncated });
          return;
        }
        if (doc.format === "fb2") {
          const parsed = parseFb2(doc.bytes);
          if (cancel) return;
          if ("error" in parsed) {
            const reason: ErrorReason =
              parsed.error === "zip_bomb" ? "zip_bomb" : parsed.error === "too_large" ? "too_large" : "corrupted";
            setModel({ phase: "error", reason });
            return;
          }
          setModel({ phase: "rich", blocks: parsed.blocks, truncated: parsed.truncated });
          return;
        }
        const clipped = clipText(decodeBytes(doc.bytes));
        if (cancel) return;
        if (doc.format === "md") {
          setModel({ phase: "rich", blocks: parseMarkdown(clipped.text), truncated: clipped.truncated });
          return;
        }
        setModel({ phase: "text", text: clipped.text, truncated: clipped.truncated });
      } catch {
        if (!cancel) setModel({ phase: "error", reason: "generic" });
      }
    })();
    return () => {
      cancel = true;
      if (pdfUrl) URL.revokeObjectURL(pdfUrl);
      imageUrls.forEach((url) => URL.revokeObjectURL(url));
    };
  }, [doc.id, doc.format, doc.bytes]);

  useEffect(() => {
    return () => {
      window.clearTimeout(saveTimer.current);
      window.clearTimeout(pillTimer.current);
      window.clearTimeout(pillHide.current);
      onProgressRef.current(latest.current.position, latest.current.progress);
    };
  }, [doc.id]);

  useLayoutEffect(() => {
    const el = scrollerRef.current;
    if (!el || model.phase === "loading" || model.phase === "error" || model.phase === "pdf") {
      restored.current = true;
      return;
    }
    restored.current = false;
    let frame = 0;
    frame = requestAnimationFrame(() => {
      frame = requestAnimationFrame(() => {
        const max = el.scrollHeight - el.clientHeight;
        restored.current = false;
        if (max > 0) el.scrollTop = initialPosition.current * max;
        lastY.current = el.scrollTop;
        restored.current = true;
      });
    });
    return () => cancelAnimationFrame(frame);
  }, [doc.id, model.phase]);

  useEffect(() => {
    if (!menu) return;
    const onDown = (event: PointerEvent) => {
      const target = event.target;
      if (!(target instanceof Node) || menuRef.current?.contains(target)) return;
      event.preventDefault();
      event.stopPropagation();
      setMenu(false);
    };
    const onKey = (event: KeyboardEvent) => {
      if (event.key === "Escape") setMenu(false);
    };
    window.addEventListener("pointerdown", onDown, true);
    window.addEventListener("keydown", onKey);
    return () => {
      window.removeEventListener("pointerdown", onDown, true);
      window.removeEventListener("keydown", onKey);
    };
  }, [menu]);

  const chunks = useMemo(() => {
    if (model.phase === "text") return [model.text];
    if (model.phase === "rich") return model.blocks.map(blockPlain);
    return [];
  }, [model]);
  const plan = useMemo(() => planSearch(chunks, find), [chunks, find]);
  const mono = prefersMono(doc.format, settings.monoOverride);
  const showSearch = model.phase === "text" || model.phase === "rich";
  const showListen = isListenFormat(doc.format) && !settings.listenHidden && model.phase !== "error" && model.phase !== "loading";
  const truncated = model.phase === "text" || model.phase === "rich" ? model.truncated : false;

  useEffect(() => {
    if (!find.trim() || plan.total === 0) return;
    const root = scrollerRef.current;
    const mark = root?.querySelector(`[data-match="${active}"]`);
    if (!root || !(mark instanceof HTMLElement)) return;
    const reduce = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    const delta = mark.getBoundingClientRect().top - root.getBoundingClientRect().top;
    root.scrollTo({ top: Math.max(0, root.scrollTop + delta - 88), behavior: reduce ? "auto" : "smooth" });
  }, [active, find, plan.total]);

  function showChrome(next: boolean) {
    if (chromeRef.current === next) return;
    chromeRef.current = next;
    setChrome(next);
  }

  function onScroll(event: UIEvent<HTMLDivElement>) {
    const el = event.currentTarget;
    const y = el.scrollTop;
    const max = Math.max(0, el.scrollHeight - el.clientHeight);
    const progress = max === 0 ? 0 : Math.min(1, y / max);
    latest.current = { position: progress, progress };
    if (!restored.current) {
      lastY.current = y;
      return;
    }
    if (!sheetRef.current) {
      if (y < 12) showChrome(true);
      else if (y > lastY.current + 12) showChrome(false);
      else if (y < lastY.current - 12) showChrome(true);
    }
    lastY.current = y;
    window.clearTimeout(saveTimer.current);
    saveTimer.current = window.setTimeout(() => {
      onProgressRef.current(latest.current.position, latest.current.progress);
    }, 400);
    window.clearTimeout(pillTimer.current);
    pillTimer.current = window.setTimeout(() => {
      setPill(Math.round(latest.current.progress * 100));
      window.clearTimeout(pillHide.current);
      pillHide.current = window.setTimeout(() => setPill(null), 1500);
    }, 180);
  }

  function stepMatch(dir: number) {
    if (plan.total === 0) return;
    setActive((current) => Math.min(plan.total - 1, Math.max(0, current + dir)));
  }

  if (model.phase === "error") {
    return (
      <ErrorPane
        title={t(errorMessageKey(model.reason))}
        line={model.reason === "unsupported" ? t("home_empty_formats") : undefined}
        actionLabel={t("viewer_back")}
        onAction={onBack}
      />
    );
  }

  const contentStyle = {
    fontSize: `${16 * settings.fontScale}px`,
    lineHeight: String(settings.lineHeight),
  };

  return (
    <div className="flex h-dvh flex-col overflow-hidden bg-bg text-on" data-screen="viewer">
      <header
        className={cx(
          "porto-chrome z-20 flex shrink-0 items-center gap-1 overflow-hidden bg-bg px-2",
          chrome ? "h-16" : "h-0",
        )}
      >
        <button type="button" aria-label={t("viewer_back")} className="grid size-12 shrink-0 place-items-center rounded-full" onClick={onBack}>
          <ArrowLeft className="size-6" aria-hidden />
        </button>
        <p className="min-w-0 flex-1 truncate text-base font-medium">{doc.name}</p>
        <div ref={menuRef} className="relative">
          <button
            type="button"
            aria-label={t("viewer_overflow")}
            aria-haspopup="menu"
            aria-expanded={menu}
            className="grid size-12 place-items-center rounded-full"
            onClick={() => setMenu((open) => !open)}
          >
            <MoreVertical className="size-5" aria-hidden />
          </button>
          {menu ? (
            <div role="menu" className="absolute top-12 right-0 w-48 rounded-2xl bg-surface-high p-1">
              <button
                type="button"
                role="menuitem"
                className="flex h-12 w-full items-center rounded-xl px-3 text-left"
                onClick={() => {
                  setMenu(false);
                  onTogglePin();
                }}
              >
                {doc.pinned ? t("card_unpin") : t("card_pin")}
              </button>
            </div>
          ) : null}
        </div>
      </header>

      {model.phase === "loading" ? (
        <div className="flex h-dvh flex-col items-center justify-center gap-4">
          <GradientSpinner label={t("opening")} />
          <p>{t("opening")}</p>
        </div>
      ) : null}

      {model.phase === "pdf" ? (
        <div className="flex h-dvh flex-col pt-16 pb-24">
          <object data={model.url} type="application/pdf" className="min-h-0 w-full flex-1" aria-label={doc.name}>
            <p className="p-6 text-center text-on-variant">{t("err_generic")}</p>
          </object>
        </div>
      ) : null}

      {model.phase === "text" || model.phase === "rich" ? (
        <div ref={scrollerRef} onScroll={onScroll} className="min-h-0 flex-1 overflow-x-hidden overflow-y-auto">
          <article className={cx("mx-auto w-full max-w-[680px] px-4 py-6", mono && "font-mono porto-plain")} style={contentStyle}>
            {model.phase === "text" ? (
              <Highlighted text={model.text} hits={plan.hits[0] ?? []} start={0} active={active} />
            ) : (
              <RichView blocks={model.blocks} query={find} plan={plan} active={active} t={t} />
            )}
            {truncated ? <p className="mt-8 text-[0.875em] text-on-variant">{t("preview_truncated")}</p> : null}
          </article>
        </div>
      ) : null}

      {pill !== null && model.phase !== "loading" ? (
        <div className={cx("pointer-events-none fixed right-4 z-20 rounded-2xl bg-surface-high px-3 py-1 text-sm", chrome ? "bottom-24" : "bottom-4")} role="status">
          {t("progress_percent", { n: pill })}
        </div>
      ) : null}

      {model.phase !== "loading" ? (
        <div
          className={cx(
            "porto-chrome flex shrink-0 justify-center overflow-hidden bg-bg px-4",
            chrome ? "py-2 pb-[max(12px,env(safe-area-inset-bottom))]" : "h-0 py-0",
          )}
        >
          <div className="flex h-16 items-center gap-1 rounded-full bg-surface-high px-2">
            {showSearch ? (
              <ToolButton
                label={t("viewer_search")}
                pressed={sheet === "search"}
                onClick={() => setSheet((current) => (current === "search" ? null : "search"))}
              >
                <Search className="size-6" aria-hidden />
              </ToolButton>
            ) : null}
            <ToolButton
              label={t("viewer_appearance")}
              pressed={sheet === "appearance"}
              onClick={() => setSheet((current) => (current === "appearance" ? null : "appearance"))}
            >
              <ALargeSmall className="size-6" aria-hidden />
            </ToolButton>
            {showListen ? (
              <ToolButton
                label={t("viewer_listen")}
                pressed={sheet === "listen"}
                onClick={() => {
                  setSheet("listen");
                  onListen();
                }}
              >
                <Volume2 className="size-6" aria-hidden />
              </ToolButton>
            ) : null}
          </div>
        </div>
      ) : null}

      {sheet === "search" ? (
        <Sheet title={t("viewer_search")} closeLabel={t("close")} onClose={() => setSheet(null)}>
          <label className="block">
            <span className="sr-only">{t("viewer_search")}</span>
            <input
              autoFocus
              value={find}
              aria-label={t("viewer_search")}
              placeholder={t("viewer_search")}
              className="h-14 w-full rounded-full bg-surface-high px-4 outline-none"
              onChange={(event) => {
                setFind(event.target.value);
                setActive(0);
              }}
              onKeyDown={(event) => {
                if (event.key === "Enter") {
                  event.preventDefault();
                  stepMatch(event.shiftKey ? -1 : 1);
                }
              }}
            />
          </label>
          <div className="mt-3 flex items-center justify-between gap-2">
            <p className="text-sm text-on-variant">
              {find.trim()
                ? plan.total === 0
                  ? t("search_none")
                  : t("search_count", { n: active + 1, total: plan.total })
                : ""}
            </p>
            <div className="flex">
              <button
                type="button"
                aria-label={t("search_prev")}
                className="grid size-12 place-items-center rounded-full disabled:opacity-40"
                disabled={plan.total === 0 || active <= 0}
                onClick={() => stepMatch(-1)}
              >
                <ChevronLeft className="size-6" aria-hidden />
              </button>
              <button
                type="button"
                aria-label={t("search_next")}
                className="grid size-12 place-items-center rounded-full disabled:opacity-40"
                disabled={plan.total === 0 || active >= plan.total - 1}
                onClick={() => stepMatch(1)}
              >
                <ChevronRight className="size-6" aria-hidden />
              </button>
            </div>
          </div>
        </Sheet>
      ) : null}

      {sheet === "appearance" ? (
        <Sheet title={t("viewer_appearance")} closeLabel={t("close")} onClose={() => setSheet(null)} tall>
          <p className="mb-3 text-sm text-on-variant">{t("settings_theme")}</p>
          <Segmented<ThemeMode>
            label={t("settings_theme")}
            value={settings.theme}
            onChange={(theme) => onSettings({ theme })}
            options={[
              { id: "system", label: t("theme_system") },
              { id: "light", label: t("theme_light") },
              { id: "dark", label: t("theme_dark") },
            ]}
          />
          {doc.format !== "pdf" ? (
            <>
              <label className="mt-5 block">
                <span className="mb-1 flex justify-between text-sm">
                  <span>{t("appearance_text_size")}</span>
                  <span>{settings.fontScale.toFixed(1)}</span>
                </span>
                <input
                  type="range"
                  min={0.8}
                  max={2}
                  step={0.1}
                  value={settings.fontScale}
                  aria-label={t("appearance_text_size")}
                  className="h-12 w-full"
                  onChange={(event) => onSettings({ fontScale: roundStep(Number(event.target.value), 0.1) })}
                />
              </label>
              <label className="mt-2 block">
                <span className="mb-1 flex justify-between text-sm">
                  <span>{t("appearance_line_height")}</span>
                  <span>{settings.lineHeight.toFixed(1)}</span>
                </span>
                <input
                  type="range"
                  min={1}
                  max={1.8}
                  step={0.1}
                  value={settings.lineHeight}
                  aria-label={t("appearance_line_height")}
                  className="h-12 w-full"
                  onChange={(event) => onSettings({ lineHeight: roundStep(Number(event.target.value), 0.1) })}
                />
              </label>
              <p
                className={cx("mt-3 rounded-2xl bg-surface-high px-4 py-3", mono && "font-mono")}
                style={{ fontSize: `${16 * settings.fontScale}px`, lineHeight: String(settings.lineHeight) }}
              >
                {t("appearance_preview")}
              </p>
            </>
          ) : null}
          {isPlainText(doc.format) ? (
            <div className="mt-5">
              <p className="mb-2 text-sm text-on-variant">{t("appearance_font")}</p>
              <Segmented
                label={t("appearance_font")}
                value={mono ? "mono" : "inter"}
                onChange={(value) => onSettings({ monoOverride: value === "mono" })}
                options={[
                  { id: "inter", label: t("appearance_inter") },
                  { id: "mono", label: t("appearance_mono") },
                ]}
              />
            </div>
          ) : null}
          <button
            type="button"
            className="mt-4 h-12 px-1 font-medium text-primary"
            onClick={() => onSettings({ fontScale: 1, lineHeight: 1.5, monoOverride: null })}
          >
            {t("appearance_reset")}
          </button>
        </Sheet>
      ) : null}

      {sheet === "listen" ? (
        <Sheet title={t("listen_title")} closeLabel={t("close")} onClose={() => setSheet(null)}>
          <h2 className="text-[22px] leading-7 font-medium">{t("listen_title")}</h2>
          <p className="mt-2 text-sm leading-6 text-on-variant">{t("listen_body")}</p>
          <div className="mt-4 flex flex-wrap gap-2">
            <button type="button" className="h-12 rounded-full bg-surface-high px-4 font-medium" onClick={() => setSheet(null)}>
              {t("listen_ok")}
            </button>
            <button
              type="button"
              className="h-12 px-3 text-on-variant"
              onClick={() => {
                onSettings({ listenHidden: true });
                setSheet(null);
              }}
            >
              {t("listen_never")}
            </button>
          </div>
        </Sheet>
      ) : null}
    </div>
  );
}

function ToolButton({
  label,
  pressed,
  onClick,
  children,
}: {
  label: string;
  pressed: boolean;
  onClick: () => void;
  children: ReactNode;
}) {
  return (
    <button
      type="button"
      aria-label={label}
      aria-pressed={pressed}
      className={cx("grid size-12 place-items-center rounded-full", pressed && "bg-surface-highest")}
      onClick={onClick}
    >
      {children}
    </button>
  );
}
