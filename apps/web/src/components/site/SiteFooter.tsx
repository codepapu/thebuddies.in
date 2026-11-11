import Image from "next/image";
import Link from "next/link";

const company = [
  { href: "/", label: "Home" },
  { href: "/login", label: "Log in" },
  { href: "/help", label: "Help" },
  { href: "/status", label: "Status" },
];

const legal = [
  { href: "/legal/terms", label: "Terms" },
  { href: "/legal/privacy", label: "Privacy" },
  { href: "/legal/community", label: "Community" },
  { href: "/legal/refunds", label: "Refunds" },
  { href: "/legal/cookies", label: "Cookies" },
  { href: "/legal/companion-contractor", label: "Companion terms" },
  { href: "/legal/companion-conduct", label: "Companion conduct" },
  { href: "/legal/seeker-conduct", label: "Seeker conduct" },
];

function Col({
  title,
  items,
}: {
  title: string;
  items: { href: string; label: string }[];
}) {
  return (
    <nav aria-label={title}>
      <p className="text-[0.68rem] font-bold uppercase tracking-[0.16em] text-[var(--ink-muted)]">
        {title}
      </p>
      <ul className="mt-4 space-y-2.5">
        {items.map((item) => (
          <li key={item.href}>
            <Link
              href={item.href}
              className="text-sm text-[#e8ebef] transition hover:text-white"
            >
              {item.label}
            </Link>
          </li>
        ))}
      </ul>
    </nav>
  );
}

export function SiteFooter() {
  return (
    <footer className="mt-auto bg-[var(--ink)] text-[#e8ebef]">
      <div className="site-frame py-14 md:py-16">
        <div className="grid gap-12 md:grid-cols-[1.5fr_minmax(0,1fr)_minmax(0,1.2fr)] md:gap-10">
          <div>
            <Link href="/" className="inline-flex items-center gap-3">
              <Image
                src="/images/mark.jpg"
                alt=""
                width={44}
                height={44}
                className="h-11 w-11 rounded-[0.6rem] object-cover"
              />
              <span className="font-[family-name:var(--font-display)] text-2xl font-semibold tracking-tight text-white">
                The Buddies
              </span>
            </Link>
            <p className="mt-4 max-w-sm text-sm leading-relaxed text-[var(--ink-muted)]">
              Platonic hangouts in India. Verified companions for gym, café,
              study, and walks — 18+ only, meet in public places.
            </p>
            <p className="mt-5 text-sm">
              <a
                href="https://thebuddies.in"
                className="font-medium text-white underline decoration-[var(--ink-line)] underline-offset-4 transition hover:text-[var(--accent)]"
              >
                thebuddies.in
              </a>
            </p>
            <p className="mt-2 text-sm text-[var(--ink-muted)]">
              <a
                href="mailto:grievance@thebuddies.in"
                className="transition hover:text-white"
              >
                grievance@thebuddies.in
              </a>
            </p>
          </div>

          <Col title="Site" items={company} />
          <Col title="Legal" items={legal} />
        </div>
      </div>

      <div className="border-t border-[var(--ink-line)]">
        <div className="site-frame flex flex-col gap-3 py-5 text-xs text-[var(--ink-muted)] md:flex-row md:items-center md:justify-between">
          <p>© {new Date().getFullYear()} The Buddies · India</p>
          <p>18+ · Platonic only · No religion or caste filters</p>
        </div>
      </div>
    </footer>
  );
}
