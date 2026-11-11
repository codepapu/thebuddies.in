import Link from "next/link";
import type { ButtonHTMLAttributes, ReactNode } from "react";

type Variant = "primary" | "secondary" | "ghost" | "danger";

const styles: Record<Variant, string> = {
  primary:
    "bg-[var(--accent)] text-[var(--accent-ink)] shadow-[0_1px_0_rgba(15,28,22,0.08)] hover:brightness-105 active:translate-y-px disabled:opacity-60",
  secondary:
    "border border-[var(--line)] bg-[var(--panel-solid)] text-[var(--foreground)] shadow-[0_1px_0_rgba(15,28,22,0.04)] hover:border-[var(--foreground)]/30 disabled:opacity-60",
  ghost:
    "bg-transparent text-[var(--muted)] hover:text-[var(--foreground)] underline-offset-4 hover:underline",
  danger:
    "border border-[var(--danger)]/45 bg-[#f8ecea] text-[var(--danger)] hover:border-[var(--danger)] disabled:opacity-60",
};

function pad(compact: boolean) {
  return compact ? "px-3.5 py-2" : "px-5 py-3";
}

const base =
  "inline-flex items-center justify-center rounded-[var(--radius)] text-sm font-semibold tracking-tight transition duration-150";

export function Button({
  variant = "primary",
  compact = false,
  className = "",
  children,
  ...props
}: ButtonHTMLAttributes<HTMLButtonElement> & {
  variant?: Variant;
  compact?: boolean;
  children: ReactNode;
}) {
  return (
    <button
      className={`${base} ${pad(compact)} ${styles[variant]} ${className}`}
      {...props}
    >
      {children}
    </button>
  );
}

export function ButtonLink({
  href,
  variant = "primary",
  compact = false,
  className = "",
  children,
}: {
  href: string;
  variant?: Variant;
  compact?: boolean;
  className?: string;
  children: ReactNode;
}) {
  return (
    <Link
      href={href}
      className={`${base} ${pad(compact)} ${styles[variant]} ${className}`}
    >
      {children}
    </Link>
  );
}
