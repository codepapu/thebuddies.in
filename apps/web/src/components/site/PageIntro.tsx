import type { ReactNode } from "react";

export function PageIntro({
  kicker,
  title,
  lede,
  children,
}: {
  kicker?: string;
  title: string;
  lede?: string;
  children?: ReactNode;
}) {
  return (
    <div className="section-rule flex flex-wrap items-end justify-between gap-5 pb-6">
      <div className="max-w-2xl">
        {kicker ? <p className="kicker mb-2">{kicker}</p> : null}
        <h1 className="font-[family-name:var(--font-display)] text-4xl font-semibold tracking-tight md:text-5xl">
          {title}
        </h1>
        {lede ? (
          <p className="mt-3 max-w-xl text-sm leading-relaxed text-[var(--muted)] md:text-base">
            {lede}
          </p>
        ) : null}
      </div>
      {children ? <div className="flex flex-wrap gap-2">{children}</div> : null}
    </div>
  );
}
