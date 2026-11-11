import type { ReactNode } from "react";

const tones = {
  error: "border-[var(--danger)]/35 bg-[#f8ecea] text-[var(--danger)]",
  ok: "border-[var(--ok)]/30 bg-[#e7f3ec] text-[var(--ok)]",
  warn: "border-[var(--accent)]/40 bg-[#fff1ea] text-[var(--foreground)]",
};

export function Notice({
  tone = "error",
  children,
}: {
  tone?: keyof typeof tones;
  children: ReactNode;
}) {
  return (
    <p
      role={tone === "error" ? "alert" : "status"}
      className={`rounded-[var(--radius)] border px-3 py-2 text-sm leading-relaxed ${tones[tone]}`}
    >
      {children}
    </p>
  );
}

export function LoadingLine({ label = "Loading…" }: { label?: string }) {
  return (
    <p className="text-sm text-[var(--muted)]" role="status">
      {label}
    </p>
  );
}
