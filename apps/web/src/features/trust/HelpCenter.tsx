"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { PageIntro } from "@/components/site/PageIntro";
import { Button } from "@/components/ui/Button";
import { controlClass } from "@/components/ui/Field";
import { Notice } from "@/components/ui/Notice";
import { fetchPublicHelp, HelpArticle } from "@/lib/api";

export function HelpCenter() {
  const [articles, setArticles] = useState<HelpArticle[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [email, setEmail] = useState("");
  const [city, setCity] = useState("");
  const [waitMsg, setWaitMsg] = useState<string | null>(null);

  useEffect(() => {
    fetchPublicHelp()
      .then(setArticles)
      .catch((e) => setError(e instanceof Error ? e.message : "Failed"));
  }, []);

  async function joinWaitlist(e: React.FormEvent) {
    e.preventDefault();
    setWaitMsg(null);
    try {
      const { joinCityWaitlist } = await import("@/lib/api");
      const r = await joinCityWaitlist(email, city);
      setWaitMsg(`Joined waitlist for ${r.city}`);
    } catch (err) {
      setWaitMsg(err instanceof Error ? err.message : "Failed");
    }
  }

  return (
    <div className="mx-auto max-w-3xl space-y-10 px-[var(--gutter)] py-10 md:py-14">
      <PageIntro
        kicker="Public · India"
        title="Help Center"
        lede="Short answers on safety, bookings, coins, and cancellations. Formal grievance: grievance@thebuddies.in"
      />
      {error ? <Notice>{error}</Notice> : null}
      <ul className="space-y-8">
        {articles.map((a) => (
          <li key={a.slug} className="border-t border-[var(--line)] pt-6">
            <p className="kicker">{a.category}</p>
            <h2 className="mt-2 font-[family-name:var(--font-display)] text-2xl font-semibold tracking-tight">
              {a.title}
            </h2>
            <p className="mt-2 leading-relaxed text-[var(--muted)]">{a.body}</p>
          </li>
        ))}
        {articles.length === 0 && !error ? (
          <p className="text-[var(--muted)]">Loading articles…</p>
        ) : null}
      </ul>
      <section className="surface-panel p-5 md:p-7">
        <h2 className="font-[family-name:var(--font-display)] text-2xl font-semibold tracking-tight">
          City waitlist
        </h2>
        <p className="mt-2 text-sm text-[var(--muted)]">
          We’re not in your city yet? Drop your email and we’ll remember.
        </p>
        <form onSubmit={joinWaitlist} className="mt-4 flex flex-wrap gap-3">
          <input
            type="email"
            required
            placeholder="you@email.com"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            className={`${controlClass} min-w-[12rem] flex-1`}
          />
          <input
            type="text"
            required
            placeholder="City"
            value={city}
            onChange={(e) => setCity(e.target.value)}
            className={`${controlClass} min-w-[8rem]`}
          />
          <Button type="submit">Join</Button>
        </form>
        {waitMsg ? <p className="mt-3 text-sm text-[var(--muted)]">{waitMsg}</p> : null}
      </section>
      <div className="flex flex-wrap gap-x-5 gap-y-2 text-sm text-[var(--muted)]">
        <Link href="/legal/community" className="font-medium text-[var(--foreground)] underline underline-offset-4">
          Community guidelines
        </Link>
        <Link href="/status" className="font-medium text-[var(--foreground)] underline underline-offset-4">
          Service status
        </Link>
        <Link href="/login" className="font-medium text-[var(--foreground)] underline underline-offset-4">
          Log in for account tools
        </Link>
      </div>
    </div>
  );
}
