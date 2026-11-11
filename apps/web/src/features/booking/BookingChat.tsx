"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import {
  Booking,
  blockUser,
  bookingCheckIn,
  bookingCheckOut,
  fetchBooking,
  fetchMe,
  fetchMessages,
  reportUser,
  sendMessage,
  triggerSos,
} from "@/lib/api";
import { getAccessToken } from "@/lib/auth";
import { CallRoom } from "@/features/booking/CallRoom";

export function BookingChat({ bookingId }: { bookingId: string }) {
  const router = useRouter();
  const [booking, setBooking] = useState<Booking | null>(null);
  const [meId, setMeId] = useState("");
  const [messages, setMessages] = useState<
    { id: string; body: string; senderId: string; leakWarned: boolean; warning?: string }[]
  >([]);
  const [text, setText] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [tick, setTick] = useState(0);
  const [callMode, setCallMode] = useState<"VOICE" | "VIDEO" | null>(null);

  useEffect(() => {
    const token = getAccessToken();
    if (!token) {
      router.replace("/login");
      return;
    }
    Promise.all([
      fetchBooking(token, bookingId),
      fetchMessages(token, bookingId),
      fetchMe(token),
    ])
      .then(([b, m, me]) => {
        setBooking(b);
        setMessages(m);
        setMeId(me.id);
      })
      .catch((err) => setError(err instanceof Error ? err.message : "Failed"));
  }, [bookingId, router, tick]);

  useEffect(() => {
    if (!booking || booking.status !== "IN_PROGRESS") return;
    const id = window.setInterval(() => setTick((t) => t + 1), 30000);
    return () => window.clearInterval(id);
  }, [booking]);

  async function onSend(e: React.FormEvent) {
    e.preventDefault();
    const token = getAccessToken();
    if (!token || !text.trim()) return;
    try {
      await sendMessage(token, bookingId, text.trim());
      setText("");
      setTick((t) => t + 1);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed");
    }
  }

  const elapsed =
    booking?.status === "IN_PROGRESS"
      ? Math.max(0, Math.floor((Date.now() - new Date(booking.startsAt).getTime()) / 60000))
      : 0;

  const canCall =
    booking?.status === "ACCEPTED" || booking?.status === "IN_PROGRESS";
  const otherUserId =
    booking && meId
      ? booking.seekerId === meId
        ? booking.companionId
        : booking.seekerId
      : "";

  return (
    <div className="mx-auto flex max-w-xl flex-col gap-4">
      <div className="flex justify-between text-sm">
        <Link href="/bookings" className="underline">
          Bookings
        </Link>
        <span className="text-[var(--muted)]">
          {booking?.status}
          {booking?.status === "IN_PROGRESS" ? ` · ${elapsed} min` : ""}
        </span>
      </div>
      <h1 className="font-[family-name:var(--font-display)] text-3xl font-semibold">
        Chat · {booking?.activity || "…"}
      </h1>
      <p className="rounded border border-[var(--line)] px-3 py-2 text-xs text-[var(--muted)]">
        Screenshot warning: don’t share private chats. Phone numbers are masked. Stay on The Buddies — no SMS.
      </p>
      {error ? <p className="text-sm text-red-300">{error}</p> : null}

      {canCall && !callMode ? (
        <div className="flex flex-wrap gap-2">
          <button
            type="button"
            className="bg-[var(--accent)] px-4 py-2 text-sm font-semibold text-[#1a1208]"
            onClick={() => setCallMode("VOICE")}
          >
            Join voice
          </button>
          <button
            type="button"
            className="border border-[var(--line)] px-4 py-2 text-sm font-semibold"
            onClick={() => setCallMode("VIDEO")}
          >
            Join video
          </button>
        </div>
      ) : null}

      {booking?.mode === "OFFLINE" ? (
        <div className="flex flex-wrap gap-2 text-sm">
          <button
            type="button"
            className="border px-3 py-1"
            onClick={() => {
              const token = getAccessToken();
              if (!token) return;
              void bookingCheckIn(token, bookingId).then(() => setTick((t) => t + 1));
            }}
          >
            I’ve arrived
          </button>
          <button
            type="button"
            className="border px-3 py-1"
            onClick={() => {
              const token = getAccessToken();
              if (!token) return;
              void bookingCheckOut(token, bookingId).then(() => setTick((t) => t + 1));
            }}
          >
            Session ended
          </button>
          <button
            type="button"
            className="border border-red-400/50 px-3 py-1 text-red-200"
            onClick={() => {
              const token = getAccessToken();
              if (!token) return;
              void triggerSos(token, bookingId, { message: "SOS from booking" });
            }}
          >
            SOS
          </button>
          <button
            type="button"
            className="border px-3 py-1"
            onClick={() => {
              const token = getAccessToken();
              if (!token) return;
              void fetch(
                `${process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080"}/api/v1/bookings/${bookingId}/ics`,
                { headers: { Authorization: `Bearer ${token}` } },
              )
                .then((r) => r.blob())
                .then((blob) => {
                  const url = URL.createObjectURL(blob);
                  const a = document.createElement("a");
                  a.href = url;
                  a.download = `booking-${bookingId}.ics`;
                  a.click();
                  URL.revokeObjectURL(url);
                });
            }}
          >
            .ics
          </button>
        </div>
      ) : null}

      {callMode && otherUserId ? (
        <CallRoom
          bookingId={bookingId}
          otherUserId={otherUserId}
          initialMode={callMode}
          onClose={() => setCallMode(null)}
        />
      ) : null}

      <ul className="min-h-48 space-y-2 border border-[var(--line)] p-3">
        {messages.length === 0 ? (
          <li className="text-sm text-[var(--muted)]">No messages yet — say hi.</li>
        ) : null}
        {messages.map((m) => (
          <li key={m.id} className="text-sm">
            <span className="text-[var(--muted)]">{m.senderId.slice(0, 8)}: </span>
            {m.body}
            {m.leakWarned ? (
              <span className="ml-2 text-xs text-[var(--accent)]">
                contact hidden — no phone/email/apps
              </span>
            ) : null}
            {m.warning ? (
              <p className="mt-1 text-xs text-[var(--muted)]">{m.warning}</p>
            ) : null}
          </li>
        ))}
      </ul>
      <form onSubmit={onSend} className="flex gap-2">
        <input
          value={text}
          onChange={(e) => setText(e.target.value)}
          className="flex-1 border border-[var(--line)] bg-transparent px-3 py-2 text-sm"
          placeholder="Message…"
        />
        <button type="submit" className="bg-[var(--accent)] px-4 py-2 text-sm font-semibold text-[#1a1208]">
          Send
        </button>
      </form>
      <div className="flex gap-3 text-sm">
        <button
          type="button"
          className="underline text-[var(--muted)]"
          onClick={() => {
            const token = getAccessToken();
            if (!token || !otherUserId) return;
            void blockUser(token, otherUserId);
          }}
        >
          Block
        </button>
        <button
          type="button"
          className="underline text-[var(--muted)]"
          onClick={() => {
            const token = getAccessToken();
            if (!token || !otherUserId) return;
            void reportUser(token, {
              bookingId,
              targetUserId: otherUserId,
              reason: "OTHER",
              details: "Reported from chat",
            });
          }}
        >
          Report
        </button>
      </div>
    </div>
  );
}
