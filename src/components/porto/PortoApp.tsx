import { useCallback, useEffect, useLayoutEffect, useRef, useState } from "react";
import { AboutScreen, HelpScreen, ReportScreen, SettingsScreen } from "@/components/porto/SettingsScreens";
import { HomeScreen } from "@/components/porto/HomeScreen";
import { ViewerScreen } from "@/components/porto/ViewerScreen";
import { ErrorPane, GradientSpinner } from "@/components/porto/ui";
import {
  bumpListen,
  bumpOpen,
  clearUnpinned,
  deleteDocument,
  getDocument,
  getMetrics,
  ingestBytes,
  ingestFile,
  listDocuments,
  saveProgress,
  setPinned,
  touchOpen,
} from "@/lib/porto/db";
import { errorMessageKey, translate, type TFunc } from "@/lib/porto/i18n";
import { daysSince, dayStamp } from "@/lib/porto/report";
import { SAMPLE_MARKDOWN, SAMPLE_NAME } from "@/lib/porto/sample";
import { applyTheme, loadSettings, saveSettings, type PortoSettings } from "@/lib/porto/settings";
import type { DocumentListItem, DocumentRecord, ErrorReason, Metrics } from "@/lib/porto/types";

type Screen =
  | { name: "home" }
  | { name: "viewer" }
  | { name: "settings" }
  | { name: "about" }
  | { name: "report" }
  | { name: "help" }
  | { name: "blocked"; reason: ErrorReason };

export function PortoApp() {
  const [settings, setSettings] = useState<PortoSettings | null>(null);
  const [docs, setDocs] = useState<DocumentListItem[] | null>(null);
  const [metrics, setMetrics] = useState<Metrics | null>(null);
  const [busy, setBusy] = useState(false);
  const [bootError, setBootError] = useState(false);
  const [screen, setScreen] = useState<Screen>({ name: "home" });
  const [active, setActive] = useState<DocumentRecord | null>(null);
  const [helpFrom, setHelpFrom] = useState<"home" | "settings">("settings");
  const settingsRef = useRef<PortoSettings | null>(null);

  const updateSettings = useCallback((patch: Partial<PortoSettings>) => {
    const current = settingsRef.current;
    if (!current) return;
    const next = { ...current, ...patch };
    if (patch.locale) next.localeChosen = true;
    settingsRef.current = next;
    setSettings(next);
    saveSettings(next);
    applyTheme(next.theme);
    document.documentElement.lang = next.locale;
  }, []);

  useLayoutEffect(() => {
    const loaded = loadSettings();
    settingsRef.current = loaded;
    applyTheme(loaded.theme);
    document.documentElement.lang = loaded.locale;
    setSettings(loaded);
  }, []);

  useEffect(() => {
    let cancel = false;
    void (async () => {
      try {
        const [list, met] = await Promise.all([listDocuments(), getMetrics()]);
        if (cancel) return;
        setDocs(list);
        setMetrics(met);
      } catch {
        if (!cancel) setBootError(true);
      }
    })();
    return () => {
      cancel = true;
    };
  }, []);

  useEffect(() => {
    if (!settings || settings.theme !== "system") return;
    const media = window.matchMedia("(prefers-color-scheme: dark)");
    const onChange = () => applyTheme("system");
    media.addEventListener("change", onChange);
    return () => media.removeEventListener("change", onChange);
  }, [settings]);

  const t = useCallback<TFunc>(
    (key, vars) => translate(settingsRef.current?.locale ?? "en", key, vars),
    [settings?.locale],
  );

  async function reveal(doc: DocumentRecord) {
    const met = await bumpOpen(doc.format);
    setMetrics(met);
    if (doc.format !== "unsupported") updateSettings({ seenSuccessfulOpen: true });
    setActive(doc);
    setScreen({ name: "viewer" });
    setDocs(await listDocuments());
  }

  async function handleFile(file: File) {
    setBusy(true);
    try {
      const result = await ingestFile(file);
      if (!result.ok) {
        setScreen({ name: "blocked", reason: result.reason });
        return;
      }
      await reveal(result.doc);
    } finally {
      setBusy(false);
    }
  }

  async function handleSample() {
    setBusy(true);
    try {
      const encoded = new TextEncoder().encode(SAMPLE_MARKDOWN);
      const bytes = encoded.buffer.slice(encoded.byteOffset, encoded.byteOffset + encoded.byteLength);
      const result = await ingestBytes(SAMPLE_NAME, "text/markdown", bytes);
      if (!result.ok) {
        setScreen({ name: "blocked", reason: result.reason });
        return;
      }
      await reveal(result.doc);
    } finally {
      setBusy(false);
    }
  }

  async function handleOpenDoc(id: string) {
    setBusy(true);
    try {
      const doc = await touchOpen(id);
      if (!doc) return;
      await reveal(doc);
    } finally {
      setBusy(false);
    }
  }

  async function handlePin(id: string) {
    const doc = await getDocument(id);
    if (!doc) return;
    const next = await setPinned(id, !doc.pinned);
    if (!next) return;
    setDocs((prev) => prev?.map((item) => (item.id === id ? { ...item, pinned: next.pinned } : item)) ?? prev);
    setActive((prev) => (prev && prev.id === id ? { ...prev, pinned: next.pinned } : prev));
  }

  async function handleRemove(id: string) {
    await deleteDocument(id);
    setDocs((prev) => prev?.filter((item) => item.id !== id) ?? prev);
    setActive((prev) => (prev?.id === id ? null : prev));
  }

  const handleProgress = useCallback((id: string, position: number, progress: number) => {
    void saveProgress(id, position, progress).then((updated) => {
      if (!updated) return;
      setDocs((prev) =>
        prev?.map((item) =>
          item.id === id
            ? { ...item, progress: updated.progress, position: updated.position, autoPinned: updated.autoPinned }
            : item,
        ) ?? prev,
      );
      setActive((prev) => {
        if (!prev || prev.id !== id) return prev;
        if (
          prev.progress === updated.progress &&
          prev.position === updated.position &&
          prev.autoPinned === updated.autoPinned
        ) {
          return prev;
        }
        return {
          ...prev,
          progress: updated.progress,
          position: updated.position,
          autoPinned: updated.autoPinned,
        };
      });
    });
  }, []);

  if (bootError) {
    return (
      <ErrorPane
        title={translate("en", "err_generic")}
        actionLabel={translate("en", "viewer_back")}
        onAction={() => window.location.reload()}
      />
    );
  }

  if (!settings || !docs || !metrics) {
    return (
      <div className="grid min-h-dvh place-items-center bg-bg">
        <GradientSpinner />
      </div>
    );
  }

  const locale = settings.locale;
  const days = daysSince(metrics.installDay, dayStamp());
  const banner: "report" | "hint" | null =
    days >= 8 && !settings.reportPromptDismissed
      ? "report"
      : settings.seenSuccessfulOpen && !settings.hintDismissed
        ? "hint"
        : null;
  const bytes = docs.reduce((sum, doc) => sum + doc.size, 0);
  const unpinned = docs.filter((doc) => !doc.pinned && !doc.autoPinned).length;

  return (
    <>
      {screen.name === "home" ? (
        <HomeScreen
          t={t}
          locale={locale}
          docs={docs}
          banner={banner}
          onOpenFile={(file) => void handleFile(file)}
          onOpenSample={() => void handleSample()}
          onOpenDoc={(id) => void handleOpenDoc(id)}
          onTogglePin={(id) => void handlePin(id)}
          onRemove={(id) => void handleRemove(id)}
          onSettings={() => setScreen({ name: "settings" })}
          onBannerPrimary={() => {
            if (banner === "report") {
              updateSettings({ reportPromptDismissed: true });
              setScreen({ name: "report" });
              return;
            }
            updateSettings({ hintDismissed: true });
            setHelpFrom("home");
            setScreen({ name: "help" });
          }}
          onBannerDismiss={() => {
            if (banner === "report") updateSettings({ reportPromptDismissed: true });
            else updateSettings({ hintDismissed: true });
          }}
        />
      ) : null}

      {screen.name === "viewer" && active ? (
        <ViewerScreen
          key={active.id}
          t={t}
          doc={active}
          settings={settings}
          onSettings={updateSettings}
          onBack={() => setScreen({ name: "home" })}
          onTogglePin={() => void handlePin(active.id)}
          onProgress={(position, progress) => handleProgress(active.id, position, progress)}
          onListen={() => {
            void bumpListen().then(setMetrics);
          }}
        />
      ) : null}

      {screen.name === "settings" ? (
        <SettingsScreen
          t={t}
          settings={settings}
          locale={locale}
          bytes={bytes}
          unpinned={unpinned}
          onBack={() => setScreen({ name: "home" })}
          onChange={updateSettings}
          onClear={() => {
            void clearUnpinned().then(() => listDocuments().then(setDocs));
          }}
          onAbout={() => setScreen({ name: "about" })}
          onReport={() => {
            setHelpFrom("settings");
            setScreen({ name: "report" });
          }}
          onHelp={() => {
            setHelpFrom("settings");
            setScreen({ name: "help" });
          }}
        />
      ) : null}

      {screen.name === "about" ? <AboutScreen t={t} onBack={() => setScreen({ name: "settings" })} /> : null}
      {screen.name === "help" ? (
        <HelpScreen
          t={t}
          onBack={() => setScreen(helpFrom === "home" ? { name: "home" } : { name: "settings" })}
        />
      ) : null}
      {screen.name === "report" ? (
        <ReportScreen t={t} locale={locale} metrics={metrics} onBack={() => setScreen({ name: "settings" })} />
      ) : null}
      {screen.name === "blocked" ? (
        <ErrorPane
          title={t(errorMessageKey(screen.reason))}
          line={screen.reason === "unsupported" ? t("home_empty_formats") : undefined}
          actionLabel={t("viewer_back")}
          onAction={() => setScreen({ name: "home" })}
        />
      ) : null}

      {busy ? (
        <div className="fixed inset-0 z-50 grid place-items-center bg-bg">
          <div className="flex flex-col items-center gap-3">
            <GradientSpinner label={t("opening")} />
            <p>{t("opening")}</p>
          </div>
        </div>
      ) : null}
    </>
  );
}
