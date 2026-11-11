"use client";

import Image from "next/image";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { useEffect, useState } from "react";

const links = [
  { href: "/help", label: "Help" },
  { href: "/status", label: "Status" },
  { href: "/legal/terms", label: "Legal" },
];

function navClass(active: boolean) {
  return active
    ? "text-sm font-semibold text-[var(--foreground)]"
    : "text-sm text-[var(--muted)] transition hover:text-[var(--foreground)]";
}

export function SiteHeader({
  overHero = false,
}: {
  /** Sits over a full-bleed hero — starts clearer, solidifies on scroll. */
  overHero?: boolean;
}) {
  const pathname = usePathname();
  const [open, setOpen] = useState(false);
  const [scrolled, setScrolled] = useState(false);

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 12);
    onScroll();
    window.addEventListener("scroll", onScroll, { passive: true });
    return () => window.removeEventListener("scroll", onScroll);
  }, []);

  useEffect(() => {
    setOpen(false);
  }, [pathname]);

  useEffect(() => {
    if (!open) return;
    const prev = document.body.style.overflow;
    document.body.style.overflow = "hidden";
    return () => {
      document.body.style.overflow = prev;
    };
  }, [open]);

  const solid = !overHero || scrolled || open;
  const legalActive = pathname.startsWith("/legal");

  return (
    <header
      className={`sticky top-0 z-40 transition-[padding,background] duration-200 ${
        solid ? "bg-[color-mix(in_srgb,var(--background)_82%,white)]/90 backdrop-blur-xl" : "bg-transparent"
      }`}
    >
      <div
        className={`site-frame flex items-center justify-between gap-4 py-3 transition-[padding] ${
          solid ? "md:py-3" : "md:py-4"
        }`}
      >
        <Link
          href="/"
          className="group flex min-w-0 items-center gap-2.5 rounded-[var(--radius)]"
          aria-label="The Buddies home"
        >
          <Image
            src="/images/mark.jpg"
            alt=""
            width={40}
            height={40}
            className="h-9 w-9 rounded-[0.55rem] object-cover shadow-sm ring-1 ring-[var(--line)]"
            priority
          />
          <span className="truncate font-[family-name:var(--font-display)] text-lg font-semibold tracking-tight md:text-xl">
            The Buddies
          </span>
        </Link>

        <nav
          className={`hidden items-center gap-1 rounded-full border px-2 py-1 md:flex ${
            solid
              ? "border-[var(--line)] bg-[var(--panel-solid)]/90 shadow-[var(--shadow-header)]"
              : "border-transparent bg-white/55 shadow-none backdrop-blur-md"
          }`}
          aria-label="Main"
        >
          {links.map((l) => {
            const active =
              l.href === "/legal/terms"
                ? legalActive
                : pathname === l.href || pathname.startsWith(`${l.href}/`);
            return (
              <Link
                key={l.href}
                href={l.href}
                className={`rounded-full px-3.5 py-2 ${navClass(active)} ${
                  active ? "bg-[var(--background)]" : ""
                }`}
              >
                {l.label}
              </Link>
            );
          })}
        </nav>

        <div className="hidden items-center gap-2 md:flex">
          <Link
            href="/login"
            className="rounded-[var(--radius)] bg-[var(--foreground)] px-3.5 py-2 text-sm font-semibold text-[var(--on-ink)] transition hover:bg-[var(--accent)] hover:text-[var(--accent-ink)]"
          >
            Log in
          </Link>
        </div>

        <button
          type="button"
          className="inline-flex items-center gap-2 rounded-[var(--radius)] border border-[var(--line)] bg-[var(--panel-solid)] px-3 py-2 text-sm font-medium md:hidden"
          aria-expanded={open}
          aria-controls="mobile-nav"
          onClick={() => setOpen((v) => !v)}
        >
          <span className="flex w-4 flex-col gap-1" aria-hidden>
            <span className={`h-0.5 w-full bg-[var(--foreground)] transition ${open ? "translate-y-1.5 rotate-45" : ""}`} />
            <span className={`h-0.5 w-full bg-[var(--foreground)] transition ${open ? "opacity-0" : ""}`} />
            <span className={`h-0.5 w-full bg-[var(--foreground)] transition ${open ? "-translate-y-1.5 -rotate-45" : ""}`} />
          </span>
          {open ? "Close" : "Menu"}
        </button>
      </div>

      {open ? (
        <nav
          id="mobile-nav"
          className="motion-drawer border-t border-[var(--line)] bg-[var(--panel-solid)] px-[var(--gutter)] py-5 md:hidden"
          aria-label="Mobile"
        >
          <ul className="flex flex-col gap-1">
            {links.map((l) => {
              const active =
                l.href === "/legal/terms"
                  ? legalActive
                  : pathname === l.href || pathname.startsWith(`${l.href}/`);
              return (
                <li key={l.href}>
                  <Link
                    href={l.href}
                    className={`block rounded-[var(--radius)] px-3 py-3 text-base ${
                      active
                        ? "bg-[var(--background)] font-semibold text-[var(--foreground)]"
                        : "text-[var(--foreground)]"
                    }`}
                    onClick={() => setOpen(false)}
                  >
                    {l.label}
                  </Link>
                </li>
              );
            })}
            <li className="mt-3 border-t border-[var(--line)] pt-4">
              <Link
                href="/login"
                className="block rounded-[var(--radius)] bg-[var(--accent)] px-3 py-3 text-center text-sm font-semibold text-[var(--accent-ink)]"
                onClick={() => setOpen(false)}
              >
                Log in
              </Link>
            </li>
          </ul>
        </nav>
      ) : null}

      {solid && !open ? (
        <div aria-hidden className="h-px bg-[var(--line)]" />
      ) : null}
    </header>
  );
}
