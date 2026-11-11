import Link from "next/link";

const NAV = [
  { href: "/legal/terms", label: "Terms" },
  { href: "/legal/privacy", label: "Privacy" },
  { href: "/legal/community", label: "Community" },
  { href: "/legal/refunds", label: "Refunds" },
  { href: "/legal/companion-contractor", label: "Companion T&Cs" },
  { href: "/legal/cookies", label: "Cookies" },
  { href: "/legal/companion-conduct", label: "Companion conduct" },
  { href: "/legal/seeker-conduct", label: "Seeker conduct" },
  { href: "/help", label: "Help" },
  { href: "/status", label: "Status" },
];

export function LegalDoc({
  title,
  children,
}: {
  title: string;
  children: React.ReactNode;
}) {
  return (
    <main className="hero-atmosphere min-h-[100svh] px-6 py-12 md:px-12">
      <div className="mx-auto max-w-3xl space-y-8">
        <div className="flex flex-wrap items-baseline justify-between gap-4">
          <Link
            href="/"
            className="font-[family-name:var(--font-display)] text-2xl font-semibold tracking-tight"
          >
            The Buddies
          </Link>
          <p className="text-sm text-[var(--muted)]">18+ · platonic only · India</p>
        </div>
        <nav className="flex flex-wrap gap-x-4 gap-y-2 border-b border-[var(--line)] pb-4 text-sm text-[var(--muted)]">
          {NAV.map((n) => (
            <Link key={n.href} href={n.href} className="hover:text-[var(--accent)]">
              {n.label}
            </Link>
          ))}
        </nav>
        <h1 className="font-[family-name:var(--font-display)] text-4xl font-semibold md:text-5xl">
          {title}
        </h1>
        <article className="space-y-4 text-base leading-relaxed text-[var(--muted)] [&_h2]:mt-8 [&_h2]:font-[family-name:var(--font-display)] [&_h2]:text-2xl [&_h2]:font-semibold [&_h2]:text-[var(--foreground)] [&_strong]:text-[var(--foreground)]">
          {children}
        </article>
        <p className="border-t border-[var(--line)] pt-6 text-sm text-[var(--muted)]">
          Grievance: grievance@thebuddies.in · Platonic only · Marketplace, not
          an employer
        </p>
      </div>
    </main>
  );
}
