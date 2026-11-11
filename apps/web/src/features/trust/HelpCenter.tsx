"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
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
    <main className="hero-atmosphere min-h-[100svh] px-6 py-12 md:px-12">
      <div className="mx-auto max-w-3xl space-y-10">
        <div className="flex items-baseline justify-between gap-4">
          <Link
            href="/"
            className="font-[family-name:var(--font-display)] text-2xl font-semibold"
          >
            The Buddies
          </Link>
          <Link href="/legal/terms" className="text-sm underline">
            Legal
          </Link>
        </div>
        <h1 className="font-[family-name:var(--font-display)] text-4xl font-semibold md:text-5xl">
          Help Center
        </h1>
        <p className="text-[var(--muted)]">
          Short answers on safety, bookings, coins, and cancellations. Formal
          grievance: grievance@thebuddies.in
        </p>
        {error ? <p className="text-sm text-red-300">{error}</p> : null}
        <ul className="space-y-8">
          {articles.map((a) => (
            <li key={a.slug} className="border-t border-[var(--line)] pt-6">
              <p className="text-xs uppercase tracking-wide text-[var(--accent)]">
                {a.category}
              </p>
              <h2 className="mt-1 font-[family-name:var(--font-display)] text-2xl font-semibold">
                {a.title}
              </h2>
              <p className="mt-2 leading-relaxed text-[var(--muted)]">{a.body}</p>
            </li>
          ))}
          {articles.length === 0 && !error ? (
            <p className="text-[var(--muted)]">Loading articles…</p>
          ) : null}
        </ul>
        <section className="border-t border-[var(--line)] pt-8">
          <h2 className="font-[family-name:var(--font-display)] text-2xl font-semibold">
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
              className="min-w-[12rem] flex-1 border border-[var(--line)] bg-transparent px-3 py-2 text-sm"
            />
            <input
              type="text"
              required
              placeholder="City"
              value={city}
              onChange={(e) => setCity(e.target.value)}
              className="min-w-[8rem] border border-[var(--line)] bg-transparent px-3 py-2 text-sm"
            />
            <button
              type="submit"
              className="bg-[var(--accent)] px-4 py-2 text-sm font-semibold text-[#1a1208]"
            >
              Join
            </button>
          </form>
          {waitMsg ? <p className="mt-2 text-sm text-[var(--muted)]">{waitMsg}</p> : null}
        </section>
        <p className="text-sm">
          <Link href="/trust" className="underline">
            Account trust tools
          </Link>{" "}
          (export, delete, support, promo, feedback)
        </p>
      </div>
    </main>
  );
}
