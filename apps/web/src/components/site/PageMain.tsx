import type { ReactNode } from "react";

const widths = {
  "3xl": "max-w-3xl",
  "5xl": "max-w-5xl",
  "6xl": "max-w-6xl",
};

export function PageMain({
  children,
  width = "3xl",
}: {
  children: ReactNode;
  width?: keyof typeof widths;
}) {
  return (
    <main className="px-[var(--gutter)] py-10 md:py-14">
      <div className={`mx-auto ${widths[width]}`}>{children}</div>
    </main>
  );
}
