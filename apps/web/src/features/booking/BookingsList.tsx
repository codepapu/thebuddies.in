"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { PageIntro } from "@/components/site/PageIntro";
import { Button, ButtonLink } from "@/components/ui/Button";
import { EmptyState } from "@/components/ui/EmptyState";
import { LoadingLine, Notice } from "@/components/ui/Notice";
import { OfflineBanner } from "@/features/trust/OfflineBanner";
import { Booking, bookingAction, fetchBookings, fetchMe } from "@/lib/api";
import { getAccessToken } from "@/lib/auth";

function whenLabel(iso: string) {
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return iso;
  return d.toLocaleString("en-IN", {
    day: "numeric",
    month: "short",
    hour: "numeric",
    minute: "2-digit",
  });
}

export function BookingsList() {
  const router = useRouter();
  const [items, setItems] = useState<Booking[]>([]);
  const [meId, setMeId] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  async function reload(token: string) {
    const [list, me] = await Promise.all([fetchBookings(token), fetchMe(token)]);
    setItems(list);
    setMeId(me.id);
  }

  useEffect(() => {
    const token = getAccessToken();
    if (!token) {
      router.replace("/login");
      return;
    }
    reload(token)
      .catch((err) => setError(err instanceof Error ? err.message : "Couldn’t load bookings."))
      .finally(() => setLoading(false));
  }, [router]);

  async function act(id: string, action: string, body?: Record<string, unknown>) {
    const token = getAccessToken();
    if (!token) return;
    try {
      await bookingAction(token, id, action, body);
      await reload(token);
    } catch (err) {
      setError(err instanceof Error ? err.message : "That didn’t go through.");
    }
  }

  return (
    <div className="space-y-6">
      <PageIntro
        title="Bookings"
        lede="Requests you’ve sent, and ones waiting on you. Open a booking for chat and calls."
      >
        <ButtonLink href="/companions" variant="secondary" compact>
          Find companions
        </ButtonLink>
      </PageIntro>
      <OfflineBanner />
      {error ? <Notice>{error}</Notice> : null}
      {loading ? <LoadingLine label="Loading bookings…" /> : null}
      {!loading && items.length === 0 ? (
        <EmptyState
          still="study"
          title="No bookings yet"
          body="When you want a plan, pick someone under Companions and send a request."
          action={
            <ButtonLink href="/companions" compact>
              Browse companions
            </ButtonLink>
          }
        />
      ) : null}
      <ul className="divide-y divide-[var(--line)] border-y border-[var(--line)]">
        {items.map((b) => {
          const asCompanion = b.companionId === meId;
          return (
            <li key={b.id} className="py-5">
              <div className="min-w-0 space-y-3">
                <div className="flex flex-wrap items-baseline justify-between gap-2">
                  <Link
                    href={`/b/${b.id}`}
                    className="font-[family-name:var(--font-display)] text-2xl font-semibold"
                  >
                    {b.activity}
                  </Link>
                  <span className="text-sm text-[var(--muted)]">{b.status}</span>
                </div>
                <p className="text-sm text-[var(--muted)]">
                  {whenLabel(b.startsAt)} · {b.durationHours}h
                  {b.mode ? ` · ${b.mode}` : ""}
                  {b.sameDayHonest ? " · same-day possible, not guaranteed" : ""}
                </p>
                {b.meetupName ? (
                  <p className="text-sm">
                    {b.meetupName}
                    {b.meetupVenueType ? ` · ${b.meetupVenueType}` : ""}
                  </p>
                ) : null}
                <div className="flex flex-wrap gap-2">
                  <ButtonLink href={`/b/${b.id}`} variant="secondary" compact>
                    Open chat
                  </ButtonLink>
                  {asCompanion && b.status === "PENDING" ? (
                    <>
                      <Button type="button" compact onClick={() => void act(b.id, "accept")}>
                        Accept
                      </Button>
                      <Button
                        type="button"
                        variant="secondary"
                        compact
                        onClick={() => void act(b.id, "decline")}
                      >
                        Decline
                      </Button>
                    </>
                  ) : null}
                  {b.status === "ACCEPTED" || b.status === "PENDING" ? (
                    <Button
                      type="button"
                      variant="ghost"
                      compact
                      onClick={() => void act(b.id, "cancel", { reason: "Changed plans" })}
                    >
                      Cancel
                    </Button>
                  ) : null}
                  {b.status === "ACCEPTED" ? (
                    <Button type="button" compact onClick={() => void act(b.id, "start")}>
                      Start
                    </Button>
                  ) : null}
                  {b.status === "IN_PROGRESS" ? (
                    <Button type="button" compact onClick={() => void act(b.id, "complete")}>
                      Complete
                    </Button>
                  ) : null}
                </div>
              </div>
            </li>
          );
        })}
      </ul>
    </div>
  );
}
