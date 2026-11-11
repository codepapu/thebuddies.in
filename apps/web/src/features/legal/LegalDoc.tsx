import Link from "next/link";
import { SiteShell } from "@/components/site/SiteShell";

const NAV = [
  { href: "/legal/terms", label: "Terms" },
  { href: "/legal/privacy", label: "Privacy" },
  { href: "/legal/community", label: "Community" },
  { href: "/legal/refunds", label: "Refunds" },
  { href: "/legal/companion-contractor", label: "Companion T&Cs" },
  { href: "/legal/cookies", label: "Cookies" },
  { href: "/legal/companion-conduct", label: "Companion conduct" },
  { href: "/legal/seeker-conduct", label: "Seeker conduct" },
];

export function LegalDoc({
  title,
  children,
}: {
  title: string;
  children: React.ReactNode;
}) {
  return (
    <SiteShell>
      <main className="px-[var(--gutter)] py-10 md:py-14">
        <div className="mx-auto max-w-3xl space-y-8">
          <div>
            <p className="kicker">18+ · platonic · India</p>
            <p className="mt-3 text-sm text-[var(--muted)]">
              Policy pages for The Buddies. Questions:{" "}
              <a
                href="mailto:grievance@thebuddies.in"
                className="font-medium text-[var(--foreground)] underline underline-offset-4"
              >
                grievance@thebuddies.in
              </a>
            </p>
          </div>
          <nav
            className="flex flex-wrap gap-x-4 gap-y-2 border-b border-[var(--line)] pb-4 text-sm text-[var(--muted)]"
            aria-label="Legal"
          >
            {NAV.map((n) => (
              <Link
                key={n.href}
                href={n.href}
                className="transition hover:text-[var(--foreground)]"
              >
                {n.label}
              </Link>
            ))}
          </nav>
          <article className="legal-sheet">
            <h1 className="font-[family-name:var(--font-display)] text-4xl font-semibold tracking-tight text-[var(--foreground)] md:text-5xl">
              {title}
            </h1>
            <div className="mt-6 text-base leading-relaxed text-[var(--muted)]">
              {children}
            </div>
          </article>
          <div className="flex flex-wrap gap-x-5 gap-y-2 text-sm text-[var(--muted)]">
            <Link href="/help" className="font-medium text-[var(--foreground)] underline underline-offset-4">
              Help Center
            </Link>
            <Link href="/status" className="font-medium text-[var(--foreground)] underline underline-offset-4">
              Status
            </Link>
            <Link href="/login" className="font-medium text-[var(--foreground)] underline underline-offset-4">
              Log in
            </Link>
          </div>
          <p className="text-sm text-[var(--muted)]">
            Grievance:{" "}
            <a className="underline underline-offset-4" href="mailto:grievance@thebuddies.in">
              grievance@thebuddies.in
            </a>
            . Platonic only. A marketplace, not an employer.
          </p>
        </div>
      </main>
    </SiteShell>
  );
}
