"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { ACTIVITIES, ActivityStill, stillKeyFor } from "@/components/media/stills";
import { PageIntro } from "@/components/site/PageIntro";
import { ButtonLink } from "@/components/ui/Button";
import { TextInput } from "@/components/ui/Field";
import { EmptyState } from "@/components/ui/EmptyState";
import { LoadingLine, Notice } from "@/components/ui/Notice";
import { CompanionCard, fetchCompanions } from "@/lib/api";
import { getAccessToken } from "@/lib/auth";

export function CompanionsBrowse({
  initialActivity = "",
}: {
  initialActivity?: string;
}) {
  const router = useRouter();
  const [items, setItems] = useState<CompanionCard[]>([]);
  const [city, setCity] = useState("");
  const [activity, setActivity] = useState(initialActivity);
  const [language, setLanguage] = useState("");
  const [onlineNow, setOnlineNow] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const token = getAccessToken();
    if (!token) {
      router.replace("/login");
      return;
    }
    let cancelled = false;
    setLoading(true);
    fetchCompanions(token, { city, activity, language, onlineNow })
      .then((rows) => {
        if (!cancelled) setItems(rows);
      })
      .catch((err) => {
        if (!cancelled) setError(err instanceof Error ? err.message : "Couldn’t load companions.");
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, [router, city, activity, language, onlineNow]);

  const countLabel = loading ? "…" : String(items.length);

  return (
    <div>
      <PageIntro
        title="Companions"
        lede="Verified people for a gym, a café, a walk, or a study hour. Public places. Chat stays in the booking."
      >
        <p className="text-sm text-[var(--muted)]">{countLabel}</p>
      </PageIntro>

      <div
        className="mt-8 flex flex-wrap gap-x-5 gap-y-2 border-b border-[var(--line)] pb-4 text-sm"
        role="group"
        aria-label="Activity"
      >
        <button
          type="button"
          className={activity === "" ? "font-semibold" : "text-[var(--muted)]"}
          onClick={() => setActivity("")}
        >
          Any
        </button>
        {ACTIVITIES.map((item) => {
          const on = activity.toUpperCase() === item.code;
          return (
            <button
              key={item.code}
              type="button"
              className={on ? "font-semibold" : "text-[var(--muted)]"}
              onClick={() => setActivity(item.code)}
            >
              {item.label}
            </button>
          );
        })}
      </div>

      <div className="mt-4 grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
        <TextInput
          placeholder="City, e.g. Bengaluru"
          value={city}
          onChange={(e) => setCity(e.target.value)}
          aria-label="City"
        />
        <TextInput
          placeholder="Activity code"
          value={activity}
          onChange={(e) => setActivity(e.target.value)}
          aria-label="Activity"
        />
        <TextInput
          placeholder="Language"
          value={language}
          onChange={(e) => setLanguage(e.target.value)}
          aria-label="Language"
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

      {error ? (
        <div className="mt-6">
          <Notice>{error}</Notice>
        </div>
      ) : null}
      {loading && !error ? (
        <div className="mt-6">
          <LoadingLine label="Looking up companions…" />
        </div>
      ) : null}

      {!loading && !error && items.length === 0 ? (
        <div className="mt-10">
          <EmptyState
            still={activity ? stillKeyFor(activity) : "walk"}
            title="Nobody matches that yet"
            body="Try another city, or pick a different activity."
            action={
              <ButtonLink href="/nearby" variant="secondary" compact>
                Check Nearby
              </ButtonLink>
            }
          />
        </div>
      ) : null}

      <ul className="mt-10 grid gap-x-4 gap-y-12 sm:grid-cols-2 lg:grid-cols-3">
        {items.map((c) => (
          <li key={c.id}>
            <Link href={`/c/${c.id}`} className="block">
              <ActivityStill
                activity={c.activities}
                className="aspect-square w-full bg-[#e7eee9] object-cover"
              />
              <p className="mt-3 font-[family-name:var(--font-display)] text-2xl font-semibold">
                {c.displayName || "Companion"}
                {c.onlineNow ? (
                  <span className="ml-2 align-middle text-xs font-semibold text-[var(--ok)]">
                    Online
                  </span>
                ) : null}
              </p>
              <p className="mt-1 text-sm text-[var(--muted)]">
                {[c.city, c.activities].filter(Boolean).join(" · ") || "Verified"}
              </p>
              {c.whyRecommended ? (
                <p className="mt-2 text-sm leading-relaxed">{c.whyRecommended}</p>
              ) : null}
            </Link>
          </li>
        ))}
      </ul>
    </div>
  );
}
