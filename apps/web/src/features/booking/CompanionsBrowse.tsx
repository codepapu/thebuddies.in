"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { CompanionCard, fetchCompanions } from "@/lib/api";
import { getAccessToken } from "@/lib/auth";

export function CompanionsBrowse() {
  const router = useRouter();
  const [items, setItems] = useState<CompanionCard[]>([]);
  const [city, setCity] = useState("");
  const [activity, setActivity] = useState("");
  const [language, setLanguage] = useState("");
  const [onlineNow, setOnlineNow] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [tab, setTab] = useState<"online" | "inperson">("online");

  useEffect(() => {
    const token = getAccessToken();
    if (!token) {
      router.replace("/login");
      return;
    }
    fetchCompanions(token, { city, activity, language, onlineNow })
      .then(setItems)
      .catch((err) => setError(err instanceof Error ? err.message : "Failed"));
  }, [router, city, activity, language, onlineNow]);

  return (
    <div className="mx-auto max-w-3xl space-y-6">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <h1 className="font-[family-name:var(--font-display)] text-4xl font-semibold">
          Companions
        </h1>
        <div className="flex gap-2 text-sm">
          <button
            type="button"
            className={tab === "online" ? "underline" : "text-[var(--muted)]"}
            onClick={() => setTab("online")}
          >
            Online playground
          </button>
          <button
            type="button"
            className={tab === "inperson" ? "underline" : "text-[var(--muted)]"}
            onClick={() => setTab("inperson")}
          >
            In-person companions
          </button>
          <Link href="/bookings" className="underline">
            My bookings
          </Link>
        </div>
      </div>

      <p className="text-sm text-[var(--muted)]">
        Verified only · platonic activity partners · {tab === "online" ? "chat/voice later" : "public meetups in P04"}
      </p>

      <div className="grid gap-3 sm:grid-cols-2">
        <input
          placeholder="City"
          value={city}
          onChange={(e) => setCity(e.target.value)}
          className="border border-[var(--line)] bg-transparent px-3 py-2 text-sm"
        />
        <input
          placeholder="Activity e.g. GYM"
          value={activity}
          onChange={(e) => setActivity(e.target.value)}
          className="border border-[var(--line)] bg-transparent px-3 py-2 text-sm"
        />
        <input
          placeholder="Language e.g. hi"
          value={language}
          onChange={(e) => setLanguage(e.target.value)}
          className="border border-[var(--line)] bg-transparent px-3 py-2 text-sm"
        />
        <label className="flex items-center gap-2 text-sm">
          <input
            type="checkbox"
            checked={onlineNow}
            onChange={(e) => setOnlineNow(e.target.checked)}
          />
          Online now
        </label>
      </div>

      {error ? <p className="text-sm text-red-300">{error}</p> : null}
      {!error && items.length === 0 ? (
        <p className="text-[var(--muted)]">No companions match — try another city or activity.</p>
      ) : null}

      <ul className="space-y-4">
        {items.map((c) => (
          <li key={c.id} className="border border-[var(--line)] px-4 py-4">
            <Link href={`/c/${c.id}`} className="block space-y-1">
              <p className="font-medium">{c.displayName || "Companion"}</p>
              <p className="text-sm text-[var(--muted)]">
                {c.city} · {c.activities} · {c.languages}
              </p>
              <p className="text-sm text-[var(--muted)]">{c.whyRecommended}</p>
              <p className="text-xs text-[var(--accent)]">{c.responseTimeBadge}</p>
            </Link>
          </li>
        ))}
      </ul>
    </div>
  );
}
