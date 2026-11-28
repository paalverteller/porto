import { FORMAT_IDS, type FormatId, type Locale, type Metrics } from "@/lib/porto/types";

export type SurveySource = "telegram" | "whatsapp" | "max" | "email" | "files" | "other";

export type AlwaysAnswer = "yes" | "no" | "unknown";

export interface SurveyAnswers {
  sources: SurveySource[];
  always: AlwaysAnswer | null;
  missingFormat: string;
}

export interface PortoReport {
  schemaVersion: 1;
  generatedDay: string;
  installDay: string;
  appVersion: "web-preview";
  locale: Locale;
  daysSinceInstall: number;
  opensByFormat: Record<FormatId, number>;
  listenTaps: number;
  survey: {
    sources: SurveySource[];
    always: AlwaysAnswer | null;
    missingFormat: string;
  };
}

const SURVEY_KEY = "porto-survey";

const SOURCES: SurveySource[] = ["telegram", "whatsapp", "max", "email", "files", "other"];

export function dayStamp(date = new Date()): string {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, "0");
  const d = String(date.getDate()).padStart(2, "0");
  return `${y}-${m}-${d}`;
}

export function daysSince(installDay: string, today: string): number {
  const a = Date.parse(`${installDay}T00:00:00`);
  const b = Date.parse(`${today}T00:00:00`);
  if (Number.isNaN(a) || Number.isNaN(b)) return 0;
  return Math.max(0, Math.round((b - a) / 86_400_000));
}

export function emptySurvey(): SurveyAnswers {
  return { sources: [], always: null, missingFormat: "" };
}

function isSource(value: unknown): value is SurveySource {
  return typeof value === "string" && SOURCES.some((item) => item === value);
}

export function loadSurvey(): SurveyAnswers {
  if (typeof localStorage === "undefined") return emptySurvey();
  try {
    const raw = localStorage.getItem(SURVEY_KEY);
    if (!raw) return emptySurvey();
    const parsed: unknown = JSON.parse(raw);
    if (!parsed || typeof parsed !== "object") return emptySurvey();
    const v = parsed as Record<string, unknown>;
    const sources = Array.isArray(v.sources) ? v.sources.filter(isSource) : [];
    const always: AlwaysAnswer | null =
      v.always === "yes" || v.always === "no" || v.always === "unknown" ? v.always : null;
    const missingFormat =
      typeof v.missingFormat === "string" ? v.missingFormat.replace(/\s+/g, " ").trim().slice(0, 200) : "";
    return { sources, always, missingFormat };
  } catch {
    return emptySurvey();
  }
}

export function saveSurvey(survey: SurveyAnswers): void {
  const clean: SurveyAnswers = {
    sources: survey.sources.filter(isSource),
    always: survey.always,
    missingFormat: survey.missingFormat.replace(/\s+/g, " ").trim().slice(0, 200),
  };
  localStorage.setItem(SURVEY_KEY, JSON.stringify(clean));
}

export function buildReport(metrics: Metrics, locale: Locale, survey: SurveyAnswers): PortoReport {
  const generatedDay = dayStamp();
  const opensByFormat = { ...metrics.opens };
  for (const id of FORMAT_IDS) {
    if (typeof opensByFormat[id] !== "number") opensByFormat[id] = 0;
  }
  return {
    schemaVersion: 1,
    generatedDay,
    installDay: metrics.installDay,
    appVersion: "web-preview",
    locale,
    daysSinceInstall: daysSince(metrics.installDay, generatedDay),
    opensByFormat,
    listenTaps: metrics.listenTaps,
    survey: {
      sources: [...survey.sources],
      always: survey.always,
      missingFormat: survey.missingFormat.slice(0, 200),
    },
  };
}

export function reportJson(report: PortoReport): string {
  return JSON.stringify(report, null, 2);
}

export function downloadReport(report: PortoReport): void {
  const json = reportJson(report);
  const blob = new Blob([json], { type: "application/json" });
  const url = URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.download = `porto-report-${report.generatedDay}.json`;
  document.body.appendChild(link);
  link.click();
  link.remove();
  URL.revokeObjectURL(url);
}
