import { detectLocale } from "@/lib/porto/i18n";
import type { Locale, ThemeMode } from "@/lib/porto/types";

export interface PortoSettings {
  theme: ThemeMode;
  locale: Locale;
  localeChosen: boolean;
  fontScale: number;
  lineHeight: number;
  monoOverride: boolean | null;
  listenHidden: boolean;
  hintDismissed: boolean;
  reportPromptDismissed: boolean;
  seenSuccessfulOpen: boolean;
}

export const SETTINGS_KEY = "porto-settings";

export function defaultSettings(): PortoSettings {
  return {
    theme: "system",
    locale: detectLocale(),
    localeChosen: false,
    fontScale: 1,
    lineHeight: 1.5,
    monoOverride: null,
    listenHidden: false,
    hintDismissed: false,
    reportPromptDismissed: false,
    seenSuccessfulOpen: false,
  };
}

function clamp(n: number, min: number, max: number): number {
  if (Number.isNaN(n)) return min;
  return Math.min(max, Math.max(min, n));
}

function sanitize(value: unknown, base: PortoSettings): PortoSettings {
  if (!value || typeof value !== "object") return base;
  const v = value as Record<string, unknown>;
  const theme: ThemeMode =
    v.theme === "light" || v.theme === "dark" || v.theme === "system" ? v.theme : base.theme;
  const localeChosen = v.localeChosen === true;
  const locale: Locale =
    localeChosen && (v.locale === "ru" || v.locale === "en") ? v.locale : base.locale;
  const monoOverride = v.monoOverride === true || v.monoOverride === false ? v.monoOverride : null;
  return {
    theme,
    locale,
    localeChosen,
    fontScale: clamp(typeof v.fontScale === "number" ? v.fontScale : base.fontScale, 0.8, 2),
    lineHeight: clamp(typeof v.lineHeight === "number" ? v.lineHeight : base.lineHeight, 1, 1.8),
    monoOverride,
    listenHidden: v.listenHidden === true,
    hintDismissed: v.hintDismissed === true,
    reportPromptDismissed: v.reportPromptDismissed === true,
    seenSuccessfulOpen: v.seenSuccessfulOpen === true,
  };
}

export function loadSettings(): PortoSettings {
  const base = defaultSettings();
  if (typeof localStorage === "undefined") return base;
  try {
    const raw = localStorage.getItem(SETTINGS_KEY);
    if (!raw) return base;
    return sanitize(JSON.parse(raw) as unknown, base);
  } catch {
    return base;
  }
}

export function saveSettings(settings: PortoSettings): void {
  localStorage.setItem(SETTINGS_KEY, JSON.stringify(settings));
}

export function applyTheme(theme: ThemeMode): void {
  const dark =
    theme === "dark" ||
    (theme === "system" && window.matchMedia("(prefers-color-scheme: dark)").matches);
  document.documentElement.classList.toggle("dark", dark);
}

export function roundStep(value: number, step: number): number {
  const rounded = Math.round(value / step) * step;
  return Math.round(rounded * 10) / 10;
}
