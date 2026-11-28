import { useEffect, useRef, useState } from "react";
import {
  BookOpen,
  FileCode,
  FileJson,
  FileText,
  FolderOpen,
  MoreVertical,
  Pin,
  ScrollText,
  Search,
  Settings,
  Table,
  X,
} from "lucide-react";
import type { TFunc } from "@/lib/porto/i18n";
import { chipLabel, FILE_ACCEPT, formatSize, formatWhen } from "@/lib/porto/format";
import type { DocumentListItem, FormatId, Locale } from "@/lib/porto/types";

export function HomeScreen({
  t,
  locale,
  docs,
  banner,
  onOpenFile,
  onOpenSample,
  onOpenDoc,
  onTogglePin,
  onRemove,
  onSettings,
  onBannerPrimary,
  onBannerDismiss,
}: {
  t: TFunc;
  locale: Locale;
  docs: DocumentListItem[];
  banner: "report" | "hint" | null;
  onOpenFile: (file: File) => void;
  onOpenSample: () => void;
  onOpenDoc: (id: string) => void;
  onTogglePin: (id: string) => void;
  onRemove: (id: string) => void;
  onSettings: () => void;
  onBannerPrimary: () => void;
  onBannerDismiss: () => void;
}) {
  const fileRef = useRef<HTMLInputElement>(null);
  const inputRef = useRef<HTMLInputElement>(null);
  const menuRef = useRef<HTMLDivElement>(null);
  const [query, setQuery] = useState("");
  const [searching, setSearching] = useState(false);
  const [menuId, setMenuId] = useState<string | null>(null);
  const needle = query.trim().toLowerCase();
  const shown = needle ? docs.filter((doc) => doc.name.toLowerCase().includes(needle)) : docs;
  const searchMode = searching || query.length > 0;

  useEffect(() => {
    if (!menuId) return;
    const onDown = (event: PointerEvent) => {
      const target = event.target;
      if (!(target instanceof Node)) return;
      if (menuRef.current?.contains(target)) return;
      event.preventDefault();
      event.stopPropagation();
      setMenuId(null);
    };
    const onKey = (event: KeyboardEvent) => {
      if (event.key === "Escape") setMenuId(null);
    };
    window.addEventListener("pointerdown", onDown, true);
    window.addEventListener("keydown", onKey);
    return () => {
      window.removeEventListener("pointerdown", onDown, true);
      window.removeEventListener("keydown", onKey);
    };
  }, [menuId]);

  function pick() {
    fileRef.current?.click();
  }

  return (
    <div className="min-h-dvh overflow-x-hidden bg-bg text-on" data-screen="home">
      <div className="mx-auto w-full max-w-[960px] px-4 pt-8 pb-36">
        <div className="relative">
          <button
            type="button"
            aria-label={t("settings_title")}
            className="absolute top-0 right-0 grid size-12 place-items-center rounded-full"
            onClick={onSettings}
          >
            <Settings className="size-6" aria-hidden />
          </button>
          <h1 className="porto-gradient-text line-clamp-2 max-w-[18ch] pr-14 text-[36px] leading-[44px] font-medium">
            {t("home_greeting")}
          </h1>
        </div>

        {banner ? (
          <section className="mt-6 rounded-[28px] bg-surface p-4">
            <h2 className="text-base font-medium">
              {banner === "report" ? t("report_prompt_title") : t("hint_title")}
            </h2>
            <p className="mt-1 text-sm leading-6 text-on-variant">
              {banner === "report" ? t("report_prompt_body") : t("hint_body")}
            </p>
            <div className="mt-3 flex flex-wrap items-center gap-1">
              <button
                type="button"
                className="h-11 rounded-full bg-surface-high px-4 font-medium"
                onClick={onBannerPrimary}
              >
                {banner === "report" ? t("report_prompt_action") : t("hint_how")}
              </button>
              <button type="button" className="h-11 px-3 text-on-variant" onClick={onBannerDismiss}>
                {banner === "report" ? t("report_prompt_dismiss") : t("hint_later")}
              </button>
            </div>
          </section>
        ) : null}

        {docs.length === 0 ? (
          <div className="flex flex-col items-center px-2 py-16 text-center">
            <div className="grid size-24 place-items-center rounded-full bg-surface text-on">
              <BookOpen className="size-10" aria-hidden />
            </div>
            <h2 className="mt-6 max-w-xs text-[22px] leading-7 font-medium">{t("home_empty_title")}</h2>
            <p className="mt-2 max-w-sm text-sm leading-6 text-on-variant">{t("home_empty_formats")}</p>
            <button
              type="button"
              className="mt-6 h-12 rounded-full bg-surface-high px-5 font-medium"
              onClick={pick}
            >
              {t("home_open_file")}
            </button>
            <button type="button" className="mt-1 h-12 px-4 font-medium text-primary" onClick={onOpenSample}>
              {t("sample_open")}
            </button>
          </div>
        ) : (
          <>
            <h2 className="mt-8 text-[22px] leading-7 font-medium">{t("home_recent")}</h2>
            {shown.length === 0 ? (
              <p className="mt-6 text-sm text-on-variant">{t("search_none")}</p>
            ) : (
              <div className="mt-4 grid grid-cols-[repeat(auto-fill,minmax(168px,1fr))] gap-3">
                {shown.map((doc) => {
                  const percent = Math.round(doc.progress * 100);
                  const size = formatSize(doc.size, locale);
                  const chip = chipLabel(doc.format, doc.name);
                  const label = t("card_open", {
                    name: doc.name,
                    format: chip,
                    size,
                    percent,
                  });
                  return (
                    <div key={doc.id} className="porto-card relative rounded-[28px] bg-surface">
                      <div ref={menuId === doc.id ? menuRef : undefined} className="absolute top-1 right-1 z-10">
                        <button
                          type="button"
                          aria-label={t("card_menu")}
                          aria-haspopup="menu"
                          aria-expanded={menuId === doc.id}
                          className="grid size-12 place-items-center rounded-full"
                          onClick={() => setMenuId((current) => (current === doc.id ? null : doc.id))}
                        >
                          <MoreVertical className="size-5" aria-hidden />
                        </button>
                        {menuId === doc.id ? (
                          <div role="menu" className="absolute top-12 right-0 w-56 rounded-2xl bg-surface-high p-1">
                            <button
                              type="button"
                              role="menuitem"
                              className="flex h-12 w-full items-center rounded-xl px-3 text-left"
                              onClick={() => {
                                setMenuId(null);
                                onTogglePin(doc.id);
                              }}
                            >
                              {doc.pinned ? t("card_unpin") : t("card_pin")}
                            </button>
                            <button
                              type="button"
                              role="menuitem"
                              className="flex h-12 w-full items-center rounded-xl px-3 text-left text-error"
                              onClick={() => {
                                setMenuId(null);
                                onRemove(doc.id);
                              }}
                            >
                              {t("card_remove")}
                            </button>
                          </div>
                        ) : null}
                      </div>
                      <button
                        type="button"
                        className="flex w-full flex-col rounded-[28px] p-4 text-left"
                        aria-label={label}
                        onClick={() => onOpenDoc(doc.id)}
                      >
                        <span className="inline-flex h-8 items-center self-start rounded-2xl bg-surface-high px-2 text-[12px] leading-4 tracking-wide uppercase">
                          {chip}
                        </span>
                        <span className="mt-3 grid size-[72px] place-items-center rounded-full bg-surface-high text-on">
                          <FormatIcon format={doc.format} />
                        </span>
                        <span className="mt-3 flex items-start gap-1 pr-6">
                          <span className="line-clamp-2 min-w-0 flex-1 font-medium break-words">{doc.name}</span>
                          {doc.pinned || doc.autoPinned ? (
                            <Pin className="mt-1 size-4 shrink-0 text-on-variant" aria-hidden />
                          ) : null}
                        </span>
                        <span className="mt-1 text-[12px] leading-4 text-on-variant">
                          {chip} · {size} · {formatWhen(doc.lastOpenedAt, locale)}
                        </span>
                        <span className="mt-3 h-1 overflow-hidden rounded-full bg-surface-highest" aria-hidden>
                          <span
                            className="block h-full rounded-full bg-on-variant"
                            style={{ width: `${percent}%` }}
                          />
                        </span>
                      </button>
                    </div>
                  );
                })}
              </div>
            )}
          </>
        )}
      </div>

      <div className="pointer-events-none fixed inset-x-0 bottom-0 z-30 flex justify-center px-4 pb-[max(16px,env(safe-area-inset-bottom))]">
        <div className="pointer-events-auto flex h-16 w-full max-w-[560px] items-center gap-1 rounded-full bg-surface-high pr-2 pl-1">
          <button
            type="button"
            aria-label={t("home_search_hint")}
            className="grid size-12 shrink-0 place-items-center rounded-full"
            onClick={() => inputRef.current?.focus()}
          >
            <Search className="size-6" aria-hidden />
          </button>
          <input
            ref={inputRef}
            value={query}
            onChange={(event) => setQuery(event.target.value)}
            onFocus={() => setSearching(true)}
            onBlur={() => setSearching(false)}
            placeholder={t("home_search_hint")}
            aria-label={t("home_search_hint")}
            autoCapitalize="off"
            autoCorrect="off"
            spellCheck={false}
            className="min-w-0 flex-1 bg-transparent outline-none placeholder:text-on-variant"
          />
          {searchMode ? (
            <button
              type="button"
              aria-label={t("search_clear")}
              className="grid size-12 shrink-0 place-items-center rounded-full"
              onClick={() => {
                setQuery("");
                setSearching(false);
                inputRef.current?.blur();
              }}
            >
              <X className="size-6" aria-hidden />
            </button>
          ) : (
            <button
              type="button"
              className="inline-flex h-12 shrink-0 items-center gap-2 rounded-full bg-primary px-4 font-medium text-on-primary"
              onClick={pick}
            >
              <FolderOpen className="size-5" aria-hidden />
              <span className="max-[359px]:hidden">{t("home_open_file")}</span>
            </button>
          )}
        </div>
      </div>
      <input
        ref={fileRef}
        type="file"
        accept={FILE_ACCEPT}
        className="hidden"
        tabIndex={-1}
        onChange={(event) => {
          const file = event.target.files?.[0];
          event.target.value = "";
          if (file) onOpenFile(file);
        }}
      />
    </div>
  );
}

function FormatIcon({ format }: { format: FormatId }) {
  const className = "size-10";
  switch (format) {
    case "epub":
    case "fb2":
      return <BookOpen className={className} aria-hidden />;
    case "json":
      return <FileJson className={className} aria-hidden />;
    case "xml":
    case "md":
      return <FileCode className={className} aria-hidden />;
    case "csv":
    case "tsv":
      return <Table className={className} aria-hidden />;
    case "log":
      return <ScrollText className={className} aria-hidden />;
    default:
      return <FileText className={className} aria-hidden />;
  }
}
