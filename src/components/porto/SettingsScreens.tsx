import { useMemo, useState } from "react";
import { ChevronRight } from "lucide-react";
import type { TFunc } from "@/lib/porto/i18n";
import { numberedSteps } from "@/lib/porto/i18n";
import { formatSize } from "@/lib/porto/format";
import {
  buildReport,
  downloadReport,
  loadSurvey,
  reportJson,
  saveSurvey,
  type SurveySource,
} from "@/lib/porto/report";
import type { PortoSettings } from "@/lib/porto/settings";
import type { Locale, Metrics, ThemeMode } from "@/lib/porto/types";
import { Segmented, SubScreen } from "@/components/porto/ui";

export function SettingsScreen({
  t,
  settings,
  locale,
  bytes,
  unpinned,
  onBack,
  onChange,
  onClear,
  onAbout,
  onReport,
  onHelp,
}: {
  t: TFunc;
  settings: PortoSettings;
  locale: Locale;
  bytes: number;
  unpinned: number;
  onBack: () => void;
  onChange: (patch: Partial<PortoSettings>) => void;
  onClear: () => void;
  onAbout: () => void;
  onReport: () => void;
  onHelp: () => void;
}) {
  const [confirm, setConfirm] = useState(false);
  return (
    <SubScreen title={t("settings_title")} backLabel={t("viewer_back")} onBack={onBack}>
      <section className="rounded-[28px] bg-surface p-4">
        <h2 className="text-base font-medium">{t("settings_appearance")}</h2>
        <p className="mt-1 mb-3 text-sm text-on-variant">{t("settings_theme")}</p>
        <Segmented<ThemeMode>
          label={t("settings_theme")}
          value={settings.theme}
          onChange={(theme) => onChange({ theme })}
          options={[
            { id: "system", label: t("theme_system") },
            { id: "light", label: t("theme_light") },
            { id: "dark", label: t("theme_dark") },
          ]}
        />
      </section>
      <section className="rounded-[28px] bg-surface p-4">
        <h2 className="mb-3 text-base font-medium">{t("settings_language")}</h2>
        <Segmented<Locale>
          label={t("settings_language")}
          value={locale}
          onChange={(next) => onChange({ locale: next, localeChosen: true })}
          options={[
            { id: "ru", label: t("lang_ru") },
            { id: "en", label: t("lang_en") },
          ]}
        />
      </section>
      <section className="rounded-[28px] bg-surface p-4">
        <h2 className="text-base font-medium">{t("settings_storage")}</h2>
        <p className="mt-2 text-sm text-on-variant">
          {t("storage_copies")} · {formatSize(bytes, locale)}
        </p>
        <button
          type="button"
          className="mt-3 h-12 px-1 font-medium text-error disabled:opacity-40"
          disabled={unpinned === 0}
          onClick={() => setConfirm(true)}
        >
          {t("settings_clear")}
        </button>
      </section>
      <button
        type="button"
        className="flex min-h-14 w-full items-center justify-between rounded-[28px] bg-surface px-4 text-left"
        onClick={onReport}
      >
        <span className="min-w-0 flex-1 pr-3 font-medium break-words">{t("settings_beta")}</span>
        <ChevronRight className="size-5 shrink-0 text-on-variant" aria-hidden />
      </button>
      <button
        type="button"
        className="flex min-h-14 w-full items-center justify-between rounded-[28px] bg-surface px-4 text-left"
        onClick={onAbout}
      >
        <span className="min-w-0 flex-1 pr-3 font-medium break-words">{t("settings_privacy")}</span>
        <ChevronRight className="size-5 shrink-0 text-on-variant" aria-hidden />
      </button>
      <button
        type="button"
        className="flex min-h-14 w-full items-center justify-between rounded-[28px] bg-surface px-4 text-left"
        onClick={onHelp}
      >
        <span className="min-w-0 flex-1 pr-3 font-medium break-words">{t("settings_default")}</span>
        <ChevronRight className="size-5 shrink-0 text-on-variant" aria-hidden />
      </button>
      {confirm ? (
        <div className="fixed inset-0 z-40 grid place-items-center px-4">
          <button type="button" aria-label={t("close")} className="porto-scrim absolute inset-0" onClick={() => setConfirm(false)} />
          <div role="dialog" aria-modal="true" aria-label={t("settings_clear")} className="relative w-full max-w-sm rounded-[28px] bg-surface p-5">
            <h2 className="text-lg font-medium">{t("settings_clear")}</h2>
            <p className="mt-2 text-sm leading-6 text-on-variant">{t("settings_clear_body")}</p>
            <div className="mt-4 flex flex-wrap justify-end gap-2">
              <button type="button" className="h-12 px-4" onClick={() => setConfirm(false)}>
                {t("settings_cancel")}
              </button>
              <button
                type="button"
                className="h-12 rounded-full bg-error px-4 text-center font-medium break-words text-bg"
                onClick={() => {
                  setConfirm(false);
                  onClear();
                }}
              >
                {t("settings_clear_confirm")}
              </button>
            </div>
          </div>
        </div>
      ) : null}
    </SubScreen>
  );
}

export function AboutScreen({ t, onBack }: { t: TFunc; onBack: () => void }) {
  const steps = numberedSteps(t("about_check_steps"));
  return (
    <SubScreen title={t("settings_privacy")} backLabel={t("viewer_back")} onBack={onBack}>
      <section className="rounded-[28px] bg-surface p-4">
        <p className="text-base leading-6 font-medium">{t("about_statement")}</p>
      </section>
      <section className="rounded-[28px] bg-surface p-4">
        <h2 className="text-base font-medium">{t("about_check_title")}</h2>
        <ol className="mt-4 flex flex-col gap-4">
          {steps.map((step, index) => (
            <li key={step} className="flex gap-3">
              <span className="grid size-10 shrink-0 place-items-center rounded-full bg-surface-high text-sm font-medium">
                {index + 1}
              </span>
              <p className="pt-2 text-sm leading-6">{step}</p>
            </li>
          ))}
        </ol>
        <p className="mt-4 text-sm leading-6 text-on-variant">{t("about_web_note")}</p>
      </section>
      <section className="rounded-[28px] bg-surface p-4">
        <h2 className="text-base font-medium">{t("about_stores_title")}</h2>
        <p className="mt-2 text-sm leading-6 text-on-variant">{t("about_stores_body")}</p>
      </section>
    </SubScreen>
  );
}

export function HelpScreen({ t, onBack }: { t: TFunc; onBack: () => void }) {
  const steps = numberedSteps(t("help_steps"));
  return (
    <SubScreen title={t("help_title")} backLabel={t("viewer_back")} onBack={onBack}>
      <section className="rounded-[28px] bg-surface p-4">
        <ol className="flex flex-col gap-4">
          {steps.map((step, index) => (
            <li key={step} className="flex gap-3">
              <span className="grid size-10 shrink-0 place-items-center rounded-full bg-surface-high text-sm font-medium">
                {index + 1}
              </span>
              <p className="pt-2 text-sm leading-6">{step}</p>
            </li>
          ))}
        </ol>
        <p className="mt-4 text-sm leading-6 text-on-variant">{t("help_web_note")}</p>
      </section>
    </SubScreen>
  );
}

const SOURCE_KEYS: { id: SurveySource; key: "source_telegram" | "source_whatsapp" | "source_max" | "source_email" | "source_files" | "source_other" }[] = [
  { id: "telegram", key: "source_telegram" },
  { id: "whatsapp", key: "source_whatsapp" },
  { id: "max", key: "source_max" },
  { id: "email", key: "source_email" },
  { id: "files", key: "source_files" },
  { id: "other", key: "source_other" },
];

export function ReportScreen({
  t,
  locale,
  metrics,
  onBack,
}: {
  t: TFunc;
  locale: Locale;
  metrics: Metrics;
  onBack: () => void;
}) {
  const [survey, setSurvey] = useState(() => loadSurvey());
  const report = useMemo(() => buildReport(metrics, locale, survey), [metrics, locale, survey]);
  const json = reportJson(report);

  function update(next: typeof survey) {
    const clean = {
      ...next,
      missingFormat: next.missingFormat.slice(0, 200),
    };
    setSurvey(clean);
    saveSurvey(clean);
  }

  function toggleSource(id: SurveySource) {
    const sources = survey.sources.includes(id)
      ? survey.sources.filter((item) => item !== id)
      : [...survey.sources, id];
    update({ ...survey, sources });
  }

  return (
    <SubScreen title={t("report_title")} backLabel={t("viewer_back")} onBack={onBack}>
      <section className="rounded-[28px] bg-surface p-4">
        <p className="text-sm leading-6">{t("report_intro")}</p>
      </section>
      <section className="rounded-[28px] bg-surface p-4">
        <h2 className="text-base font-medium">{t("report_q1")}</h2>
        <div className="mt-3 flex flex-wrap gap-2">
          {SOURCE_KEYS.map((source) => {
            const on = survey.sources.includes(source.id);
            return (
              <button
                key={source.id}
                type="button"
                aria-pressed={on}
                className={`min-h-11 rounded-2xl px-3 text-sm ${on ? "bg-primary-container text-on-primary-container" : "bg-surface-high"}`}
                onClick={() => toggleSource(source.id)}
              >
                {t(source.key)}
              </button>
            );
          })}
        </div>
      </section>
      <section className="rounded-[28px] bg-surface p-4">
        <h2 className="mb-3 text-base font-medium">{t("report_q2")}</h2>
        <div className="flex flex-wrap gap-2" role="radiogroup" aria-label={t("report_q2")}>
          {(
            [
              ["yes", "always_yes"],
              ["no", "always_no"],
              ["unknown", "always_unknown"],
            ] as const
          ).map(([id, key]) => (
            <button
              key={id}
              type="button"
              role="radio"
              aria-checked={survey.always === id}
              className={`min-h-11 rounded-2xl px-3 text-sm ${survey.always === id ? "bg-primary-container text-on-primary-container" : "bg-surface-high"}`}
              onClick={() => update({ ...survey, always: id })}
            >
              {t(key)}
            </button>
          ))}
        </div>
      </section>
      <section className="rounded-[28px] bg-surface p-4">
        <h2 className="text-base font-medium">{t("report_q3")}</h2>
        <textarea
          value={survey.missingFormat}
          maxLength={200}
          rows={3}
          placeholder={t("report_q3_hint")}
          aria-label={t("report_q3")}
          className="mt-3 w-full resize-none rounded-2xl bg-surface-high px-3 py-3 outline-none"
          onChange={(event) => update({ ...survey, missingFormat: event.target.value.slice(0, 200) })}
        />
        <p className="mt-1 text-right text-[12px] text-on-variant">{survey.missingFormat.length}/200</p>
      </section>
      <section className="rounded-[28px] bg-surface p-4">
        <h2 className="text-base font-medium">{t("report_preview")}</h2>
        <pre className="mt-3 overflow-x-auto rounded-2xl bg-surface-high p-4 font-mono text-[12px] leading-5">{json}</pre>
        <button
          type="button"
          className="mt-4 h-12 rounded-full bg-primary px-5 font-medium text-on-primary"
          onClick={() => downloadReport(report)}
        >
          {t("report_share")}
        </button>
      </section>
    </SubScreen>
  );
}

