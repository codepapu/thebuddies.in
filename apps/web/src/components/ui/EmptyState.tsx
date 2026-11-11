import type { ReactNode } from "react";
import { ActivityStill, type StillKey } from "@/components/media/stills";

export function EmptyState({
  title,
  body,
  still = "hangout",
  action,
}: {
  title: string;
  body: string;
  still?: StillKey;
  action?: ReactNode;
}) {
  return (
    <div className="surface-panel overflow-hidden shadow-[var(--shadow-soft)]">
      <ActivityStill still={still} className="h-52 w-full object-cover" />
      <div className="space-y-3 p-5 md:p-7">
        <p className="font-[family-name:var(--font-display)] text-2xl font-semibold tracking-tight md:text-3xl">
          {title}
        </p>
        <p className="max-w-md text-sm leading-relaxed text-[var(--muted)]">
          {body}
        </p>
        {action ? <div className="pt-1">{action}</div> : null}
      </div>
    </div>
  );
}
