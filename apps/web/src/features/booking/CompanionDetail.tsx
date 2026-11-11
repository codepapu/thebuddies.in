"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import { ActivityStill } from "@/components/media/stills";
import { Button } from "@/components/ui/Button";
import { Field, Select, TextArea, TextInput } from "@/components/ui/Field";
import { LoadingLine, Notice } from "@/components/ui/Notice";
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
  const [saved, setSaved] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const [loading, setLoading] = useState(true);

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
          setActivity(c.activities.split(",")[0]?.trim() || "GYM");
        }
      })
      .catch((err) => setError(err instanceof Error ? err.message : "Couldn’t load this profile."))
      .finally(() => setLoading(false));
  }, [companionId, router]);

  async function onRequest(e: React.FormEvent) {
    e.preventDefault();
    const token = getAccessToken();
    if (!token) return;
    if (!platonicAck) {
      setError("Tick the platonic box before you send the request.");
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
      setError(err instanceof Error ? err.message : "Couldn’t send the request.");
    } finally {
      setBusy(false);
    }
  }

  if (loading && !error) {
    return <LoadingLine label="Opening profile…" />;
  }

  return (
    <div className="space-y-6">
      <Link href="/companions" className="text-sm text-[var(--muted)] underline-offset-4 hover:underline">
        Back to companions
      </Link>
      {error && !card ? <Notice>{error}</Notice> : null}
      {card ? (
        <div className="grid items-start gap-8 lg:grid-cols-[minmax(0,1.15fr)_minmax(0,0.85fr)]">
          <div className="space-y-5">
            <ActivityStill
              activity={card.activities || activity}
              className="aspect-[4/3] w-full object-cover"
              priority
            />
            <div>
              <h1 className="font-[family-name:var(--font-display)] text-4xl font-semibold">
                {card.displayName || "Companion"}
              </h1>
              <p className="mt-2 text-sm text-[var(--muted)]">
                {[card.city, card.activities, card.languages].filter(Boolean).join(" · ")}
              </p>
            </div>
            {card.bio ? (
              <p className="max-w-xl leading-relaxed text-[var(--foreground)]">{card.bio}</p>
            ) : null}
            {card.sameDayHonestCopy ? (
              <p className="text-sm text-[var(--accent)]">{card.sameDayHonestCopy}</p>
            ) : null}
            {card.whyRecommended ? (
              <p className="text-sm leading-relaxed">{card.whyRecommended}</p>
            ) : null}
            <div className="flex flex-wrap items-center gap-3">
              <Button
                type="button"
                variant="secondary"
                compact
                onClick={() => {
                  const token = getAccessToken();
                  if (!token) return;
                  void favoriteCompanion(token, companionId)
                    .then(() => setSaved("Saved to your shortlist."))
                    .catch((err) =>
                      setError(err instanceof Error ? err.message : "Couldn’t save."),
                    );
                }}
              >
                Save to shortlist
              </Button>
              {saved ? <span className="text-sm text-[var(--ok)]">{saved}</span> : null}
            </div>
            {ice.length > 0 ? (
              <div className="surface-panel p-4">
                <p className="text-sm font-semibold">If you need a first line</p>
                <ul className="mt-3 space-y-2 text-sm text-[var(--muted)]">
                  {ice.map((q) => (
                    <li key={q}>{q}</li>
                  ))}
                </ul>
              </div>
            ) : null}
          </div>

          <form onSubmit={onRequest} className="surface-panel space-y-4 p-5">
            <div>
              <p className="font-[family-name:var(--font-display)] text-2xl font-semibold">
                Request a session
              </p>
              <p className="mt-1 text-sm text-[var(--muted)]">
                Online for now. Same-day is possible, not promised.
              </p>
            </div>
            <label className="flex items-start gap-2 text-sm leading-relaxed">
              <input
                type="checkbox"
                className="mt-1"
                checked={platonicAck}
                onChange={(e) => setPlatonicAck(e.target.checked)}
                required
              />
              I agree this is platonic company only — not dating or escorting.
            </label>
            <Field label="Activity">
              <TextInput
                value={activity}
                onChange={(e) => setActivity(e.target.value)}
                required
              />
            </Field>
            <Field label="Start">
              <TextInput
                type="datetime-local"
                value={startsAt}
                onChange={(e) => setStartsAt(e.target.value)}
                required
              />
            </Field>
            <Field label="Hours">
              <Select
                value={durationHours}
                onChange={(e) => setDurationHours(Number(e.target.value))}
              >
                <option value={1}>1 hour</option>
                <option value={2}>2 hours</option>
                <option value={3}>3 hours</option>
              </Select>
            </Field>
            <Field label="Notes" hint="Dress, food, or anything they should know.">
              <TextArea value={notes} onChange={(e) => setNotes(e.target.value)} />
            </Field>
            <Button type="submit" disabled={busy} className="w-full">
              {busy ? "Sending…" : "Send request"}
            </Button>
            {error && card ? <Notice>{error}</Notice> : null}
          </form>
        </div>
      ) : null}
    </div>
  );
}
