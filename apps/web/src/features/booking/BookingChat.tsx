"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { ActivityStill } from "@/components/media/stills";
import { Button } from "@/components/ui/Button";
import { TextInput } from "@/components/ui/Field";
import { LoadingLine, Notice } from "@/components/ui/Notice";
import { CallRoom } from "@/features/booking/CallRoom";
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

export function BookingChat({ bookingId }: { bookingId: string }) {
  const router = useRouter();
  const [booking, setBooking] = useState<Booking | null>(null);
  const [meId, setMeId] = useState("");
  const [messages, setMessages] = useState<
    { id: string; body: string; senderId: string; leakWarned: boolean; warning?: string }[]
  >([]);
  const [text, setText] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [tick, setTick] = useState(0);
  const [callMode, setCallMode] = useState<"VOICE" | "VIDEO" | null>(null);
  const [note, setNote] = useState<string | null>(null);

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
      .catch((err) => setError(err instanceof Error ? err.message : "Couldn’t open this booking."))
      .finally(() => setLoading(false));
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
      setError(err instanceof Error ? err.message : "Message didn’t send.");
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
    <div className="flex flex-col gap-5">
      <div className="flex items-center justify-between text-sm">
        <Link href="/bookings" className="text-[var(--muted)] underline-offset-4 hover:underline">
          Bookings
        </Link>
        <span className="text-[var(--muted)]">
          {booking?.status ?? "…"}
          {booking?.status === "IN_PROGRESS" ? ` · ${elapsed} min` : ""}
        </span>
      </div>

      <div className="overflow-hidden surface-panel">
        <ActivityStill
          activity={booking?.activity}
          className="h-40 w-full object-cover"
        />
        <div className="space-y-2 p-4">
          <h1 className="font-[family-name:var(--font-display)] text-3xl font-semibold">
            {booking?.activity || (loading ? "Opening chat…" : "Chat")}
          </h1>
          <p className="text-sm text-[var(--muted)]">
            Don’t screenshot private chats. Phone numbers are masked. Stay on The
            Buddies — no SMS.
          </p>
        </div>
      </div>

      {error ? <Notice>{error}</Notice> : null}
      {note ? <Notice tone="ok">{note}</Notice> : null}
      {loading && !booking ? <LoadingLine label="Loading messages…" /> : null}

      {canCall && !callMode ? (
        <div className="flex flex-wrap gap-2">
          <Button type="button" compact onClick={() => setCallMode("VOICE")}>
            Join voice
          </Button>
          <Button type="button" variant="secondary" compact onClick={() => setCallMode("VIDEO")}>
            Join video
          </Button>
        </div>
      ) : null}

      {booking?.mode === "OFFLINE" ? (
        <div className="flex flex-wrap gap-2">
          <Button
            type="button"
            variant="secondary"
            compact
            onClick={() => {
              const token = getAccessToken();
              if (!token) return;
              void bookingCheckIn(token, bookingId).then(() => setTick((t) => t + 1));
            }}
          >
            I’ve arrived
          </Button>
          <Button
            type="button"
            variant="secondary"
            compact
            onClick={() => {
              const token = getAccessToken();
              if (!token) return;
              void bookingCheckOut(token, bookingId).then(() => setTick((t) => t + 1));
            }}
          >
            Session ended
          </Button>
          <Button
            type="button"
            variant="danger"
            compact
            onClick={() => {
              const token = getAccessToken();
              if (!token) return;
              void triggerSos(token, bookingId, { message: "SOS from booking" }).then(() =>
                setNote("SOS sent."),
              );
            }}
          >
            SOS
          </Button>
          <Button
            type="button"
            variant="ghost"
            compact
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
            Add to calendar
          </Button>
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

      <ul className="surface-panel min-h-56 space-y-3 p-4" aria-live="polite">
        {messages.length === 0 ? (
          <li className="text-sm text-[var(--muted)]">No messages yet. Say hi about the plan.</li>
        ) : null}
        {messages.map((m) => {
          const mine = meId && m.senderId === meId;
          return (
            <li key={m.id} className={mine ? "flex justify-end" : "flex justify-start"}>
              <div
                className={`max-w-[85%] px-3 py-2 text-sm leading-relaxed ${
                  mine
                    ? "bg-[var(--foreground)] text-[var(--background)]"
                    : "border border-[var(--line)] bg-[var(--background)]"
                }`}
              >
                <p className="mb-1 text-[0.65rem] uppercase tracking-wide opacity-70">
                  {mine ? "You" : "Them"}
                </p>
                <p>{m.body}</p>
                {m.leakWarned ? (
                  <p className="mt-1 text-xs text-[var(--accent)]">
                    Contact hidden — keep phone, email, and other apps out of chat.
                  </p>
                ) : null}
                {m.warning ? (
                  <p className="mt-1 text-xs opacity-80">{m.warning}</p>
                ) : null}
              </div>
            </li>
          );
        })}
      </ul>

      <form onSubmit={onSend} className="flex gap-2">
        <TextInput
          value={text}
          onChange={(e) => setText(e.target.value)}
          placeholder="Message about the plan…"
          aria-label="Message"
        />
        <Button type="submit">Send</Button>
      </form>

      <div className="flex gap-4 text-sm">
        <button
          type="button"
          className="text-[var(--muted)] underline-offset-4 hover:underline"
          onClick={() => {
            const token = getAccessToken();
            if (!token || !otherUserId) return;
            void blockUser(token, otherUserId).then(() => setNote("Blocked."));
          }}
        >
          Block
        </button>
        <button
          type="button"
          className="text-[var(--muted)] underline-offset-4 hover:underline"
          onClick={() => {
            const token = getAccessToken();
            if (!token || !otherUserId) return;
            void reportUser(token, {
              bookingId,
              targetUserId: otherUserId,
              reason: "OTHER",
              details: "Reported from chat",
            }).then(() => setNote("Report sent."));
          }}
        >
          Report
        </button>
      </div>
    </div>
  );
}
