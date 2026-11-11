"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { Booking, bookingAction, fetchBookings, fetchMe } from "@/lib/api";
import { getAccessToken } from "@/lib/auth";
import { OfflineBanner } from "@/features/trust/OfflineBanner";

export function BookingsList() {
  const router = useRouter();
  const [items, setItems] = useState<Booking[]>([]);
  const [meId, setMeId] = useState("");
  const [error, setError] = useState<string | null>(null);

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
    reload(token).catch((err) =>
      setError(err instanceof Error ? err.message : "Failed"),
    );
  }, [router]);

  async function act(id: string, action: string, body?: Record<string, unknown>) {
    const token = getAccessToken();
    if (!token) return;
    try {
      await bookingAction(token, id, action, body);
      await reload(token);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed");
    }
  }

  return (
    <div className="mx-auto max-w-2xl space-y-6">
      <div className="flex justify-between">
        <h1 className="font-[family-name:var(--font-display)] text-4xl font-semibold">
          Bookings
        </h1>
        <Link href="/companions" className="text-sm underline">
          Find companions
        </Link>
      </div>
      <OfflineBanner />
      {error ? <p className="text-sm text-red-300">{error}</p> : null}
      {items.length === 0 ? (
        <p className="text-[var(--muted)]">No bookings yet.</p>
      ) : null}
      <ul className="space-y-4">
        {items.map((b) => {
          const asCompanion = b.companionId === meId;
          return (
            <li key={b.id} className="space-y-2 border border-[var(--line)] px-4 py-4">
              <Link href={`/b/${b.id}`} className="font-medium underline">
                {b.activity} · {b.status}
              </Link>
              <p className="text-sm text-[var(--muted)]">
                {b.startsAt} · {b.durationHours}h
                {b.sameDayHonest ? " · same-day possible (not guaranteed)" : ""}
              </p>
              <div className="flex flex-wrap gap-2 text-sm">
                {asCompanion && b.status === "PENDING" ? (
                  <>
                    <button type="button" className="border px-2 py-1" onClick={() => void act(b.id, "accept")}>
                      Accept
                    </button>
                    <button type="button" className="border px-2 py-1" onClick={() => void act(b.id, "decline")}>
                      Decline
                    </button>
                  </>
                ) : null}
                {b.status === "ACCEPTED" || b.status === "PENDING" ? (
                  <button
                    type="button"
                    className="border px-2 py-1"
                    onClick={() => void act(b.id, "cancel", { reason: "Changed plans" })}
                  >
                    Cancel
                  </button>
                ) : null}
                {b.status === "ACCEPTED" ? (
                  <button type="button" className="border px-2 py-1" onClick={() => void act(b.id, "start")}>
                    Start
                  </button>
                ) : null}
                {b.status === "IN_PROGRESS" ? (
                  <button type="button" className="border px-2 py-1" onClick={() => void act(b.id, "complete")}>
                    Complete
                  </button>
                ) : null}
              </div>
            </li>
          );
        })}
      </ul>
    </div>
  );
}
