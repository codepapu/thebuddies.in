"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import {
  CompanionCard,
  createBooking,
  favoriteCompanion,
  fetchCompanion,
  fetchIcebreakers,
} from "@/lib/api";
import { getAccessToken } from "@/lib/auth";

export function CompanionDetail({ companionId }: { companionId: string }) {
  const router = useRouter();
  const [card, setCard] = useState<CompanionCard | null>(null);
  const [ice, setIce] = useState<string[]>([]);
  const [platonicAck, setPlatonicAck] = useState(false);
  const [activity, setActivity] = useState("GYM");
  const [startsAt, setStartsAt] = useState("");
  const [durationHours, setDurationHours] = useState(1);
  const [notes, setNotes] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    const token = getAccessToken();
    if (!token) {
      router.replace("/login");
      return;
    }
    Promise.all([fetchCompanion(token, companionId), fetchIcebreakers(token)])
      .then(([c, i]) => {
        setCard(c);
        setIce(i);
        if (c.activities) {
          setActivity(c.activities.split(",")[0] || "GYM");
        }
      })
      .catch((err) => setError(err instanceof Error ? err.message : "Failed"));
  }, [companionId, router]);

  async function onRequest(e: React.FormEvent) {
    e.preventDefault();
    const token = getAccessToken();
    if (!token) return;
    if (!platonicAck) {
      setError("Acknowledge platonic-only rules first");
      return;
    }
    setBusy(true);
    setError(null);
    try {
      const booking = await createBooking(token, {
        companionId,
        activity,
        startsAt: new Date(startsAt).toISOString(),
        durationHours,
        mode: "ONLINE",
        notes,
        whoPays: "EACH_OWN",
        platonicAck: true,
      });
      router.push(`/b/${booking.id}`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed");
    } finally {
      setBusy(false);
    }
  }

  if (!card && !error) {
    return <p className="text-[var(--muted)]">Loading…</p>;
  }

  return (
    <div className="mx-auto max-w-xl space-y-6">
      <Link href="/companions" className="text-sm underline">
        Back
      </Link>
      {card ? (
        <>
          <h1 className="font-[family-name:var(--font-display)] text-4xl font-semibold">
            {card.displayName}
          </h1>
          <p className="text-[var(--muted)]">{card.bio}</p>
          <p className="text-sm text-[var(--muted)]">
            {card.city} · {card.activities} · {card.languages}
          </p>
          <p className="text-sm text-[var(--accent)]">{card.sameDayHonestCopy}</p>
          <button
            type="button"
            className="border border-[var(--line)] px-3 py-2 text-sm"
            onClick={() => {
              const token = getAccessToken();
              if (!token) return;
              void favoriteCompanion(token, companionId);
            }}
          >
            Save to shortlist
          </button>
        </>
      ) : null}

      <div>
        <p className="mb-2 text-sm font-medium">Icebreakers</p>
        <ul className="space-y-1 text-sm text-[var(--muted)]">
          {ice.map((q) => (
            <li key={q}>· {q}</li>
          ))}
        </ul>
      </div>

      <form onSubmit={onRequest} className="space-y-3 border border-[var(--line)] p-4">
        <p className="text-sm font-medium">Request to book (online)</p>
        <label className="flex items-start gap-2 text-sm">
          <input
            type="checkbox"
            checked={platonicAck}
            onChange={(e) => setPlatonicAck(e.target.checked)}
            required
          />
          I agree this is platonic company only — not dating or escort services.
        </label>
        <label className="block text-sm">
          Activity
          <input
            value={activity}
            onChange={(e) => setActivity(e.target.value)}
            className="mt-1 w-full border border-[var(--line)] bg-transparent px-3 py-2"
            required
          />
        </label>
        <label className="block text-sm">
          Start (local)
          <input
            type="datetime-local"
            value={startsAt}
            onChange={(e) => setStartsAt(e.target.value)}
            className="mt-1 w-full border border-[var(--line)] bg-transparent px-3 py-2"
            required
          />
        </label>
        <label className="block text-sm">
          Duration hours
          <select
            value={durationHours}
            onChange={(e) => setDurationHours(Number(e.target.value))}
            className="mt-1 w-full border border-[var(--line)] bg-transparent px-3 py-2"
          >
            <option value={1}>1</option>
            <option value={2}>2</option>
            <option value={3}>3</option>
          </select>
        </label>
        <label className="block text-sm">
          Notes / dress / dietary
          <textarea
            value={notes}
            onChange={(e) => setNotes(e.target.value)}
            className="mt-1 w-full border border-[var(--line)] bg-transparent px-3 py-2"
          />
        </label>
        <button
          type="submit"
          disabled={busy}
          className="bg-[var(--accent)] px-4 py-3 text-sm font-semibold text-[#1a1208]"
        >
          Send request
        </button>
      </form>
      {error ? <p className="text-sm text-red-300">{error}</p> : null}
    </div>
  );
}
