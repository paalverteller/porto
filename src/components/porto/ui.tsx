import { useEffect, type ReactNode } from "react";
import { ArrowLeft, CircleAlert } from "lucide-react";
import type { SearchHit } from "@/lib/porto/search";

export function cx(...parts: Array<string | false | null | undefined>): string {
  return parts.filter(Boolean).join(" ");
}

export function GradientSpinner({ label }: { label?: string }) {
  return <div className="porto-spinner" role="status" aria-label={label ?? "Porto"} />;
}

export function OpeningState({ label }: { label: string }) {
  return (
    <div className="flex min-h-dvh flex-col items-center justify-center gap-4 bg-bg text-on">
      <GradientSpinner label={label} />
      <p className="text-base">{label}</p>
    </div>
  );
}

export function ErrorPane({
  title,
  line,
  actionLabel,
  onAction,
}: {
  title: string;
  line?: string;
  actionLabel: string;
  onAction: () => void;
}) {
  return (
    <div className="flex min-h-dvh flex-col items-center justify-center gap-4 bg-bg px-6 text-center text-on">
      <div className="grid size-24 place-items-center rounded-full bg-error-container text-error">
        <CircleAlert className="size-10" aria-hidden />
      </div>
      <h1 className="max-w-sm text-[22px] leading-7 font-medium">{title}</h1>
      {line ? <p className="max-w-sm text-sm leading-6 text-on-variant">{line}</p> : null}
      <button
        type="button"
        className="mt-2 h-12 min-w-[120px] rounded-full bg-primary px-5 font-medium text-on-primary"
        onClick={onAction}
      >
        {actionLabel}
      </button>
    </div>
  );
}

export function Highlighted({
  text,
  hits,
  start,
  active,
}: {
  text: string;
  hits: SearchHit[];
  start: number;
  active: number;
}) {
  if (hits.length === 0) return <>{text}</>;
  const nodes: ReactNode[] = [];
  let cursor = 0;
  hits.forEach((hit, index) => {
    const globalIndex = start + index;
    if (hit.index > cursor) nodes.push(text.slice(cursor, hit.index));
    nodes.push(
      <mark
        key={globalIndex}
        data-match={globalIndex}
        className={globalIndex === active ? "porto-hit porto-hit-active" : "porto-hit"}
      >
        {text.slice(hit.index, hit.index + hit.length)}
      </mark>,
    );
    cursor = hit.index + hit.length;
  });
  if (cursor < text.length) nodes.push(text.slice(cursor));
  return <>{nodes}</>;
}

export function Sheet({
  title,
  closeLabel,
  onClose,
  children,
  tall,
}: {
  title: string;
  closeLabel: string;
  onClose: () => void;
  children: ReactNode;
  tall?: boolean;
}) {
  useEffect(() => {
    const onKey = (event: KeyboardEvent) => {
      if (event.key === "Escape") onClose();
    };
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, [onClose]);

  return (
    <div className="fixed inset-0 z-40 flex items-end justify-center">
      <button type="button" aria-label={closeLabel} className="porto-scrim absolute inset-0" onClick={onClose} />
      <div
        role="dialog"
        aria-modal="true"
        aria-label={title}
        className={cx(
          "relative z-10 w-full max-w-[640px] overflow-auto rounded-t-[28px] bg-surface px-4 pt-3 pb-[max(16px,env(safe-area-inset-bottom))]",
          tall ? "max-h-[80dvh]" : "max-h-[46dvh]",
        )}
      >
        <div className="mx-auto mb-3 h-1 w-8 rounded-full bg-on-variant/40" aria-hidden />
        {children}
      </div>
    </div>
  );
}

export function Segmented<T extends string>({
  label,
  value,
  options,
  onChange,
}: {
  label: string;
  value: T;
  options: { id: T; label: string }[];
  onChange: (id: T) => void;
}) {
  return (
    <div role="radiogroup" aria-label={label} className="flex rounded-full bg-surface-high p-1">
      {options.map((option) => (
        <button
          key={option.id}
          type="button"
          role="radio"
          aria-checked={value === option.id}
          className={cx(
            "min-h-12 min-w-0 flex-1 rounded-full px-2 py-2 text-center text-sm leading-4 break-words",
            value === option.id ? "bg-bg font-medium text-on" : "text-on-variant",
          )}
          onClick={() => onChange(option.id)}
        >
          {option.label}
        </button>
      ))}
    </div>
  );
}

export function SubScreen({
  title,
  backLabel,
  onBack,
  children,
}: {
  title: string;
  backLabel: string;
  onBack: () => void;
  children: ReactNode;
}) {
  return (
    <div className="min-h-dvh bg-bg text-on">
      <header className="sticky top-0 z-10 flex h-16 items-center gap-1 bg-bg px-2">
        <button type="button" aria-label={backLabel} className="grid size-12 shrink-0 place-items-center rounded-full" onClick={onBack}>
          <ArrowLeft className="size-6" aria-hidden />
        </button>
        <h1 className="truncate text-[22px] leading-7 font-medium">{title}</h1>
      </header>
      <div className="mx-auto flex w-full max-w-[680px] flex-col gap-4 px-4 pb-16">{children}</div>
    </div>
  );
}
