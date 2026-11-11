"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import {
  deleteMyAccount,
  exportMyData,
  postBanAppeal,
  postFeedback,
  postSupportTicket,
  redeemPromo,
  rateBooking,
} from "@/lib/api";
import { clearAccessToken, getAccessToken } from "@/lib/auth";

export function TrustPanel() {
  const router = useRouter();
  const [msg, setMsg] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [exportJson, setExportJson] = useState<string | null>(null);
  const [support, setSupport] = useState({
    email: "",
    category: "GENERAL",
    subject: "",
    body: "",
  });
  const [promo, setPromo] = useState("");
  const [appeal, setAppeal] = useState("");
  const [feedback, setFeedback] = useState({ kind: "BUG", body: "" });
  const [rating, setRating] = useState({
    bookingId: "",
    stars: 5,
    reviewText: "",
    feltSafe: true,
  });

  useEffect(() => {
    if (!getAccessToken()) router.replace("/login");
  }, [router]);

  async function run(fn: (token: string) => Promise<unknown>, ok?: string) {
    const token = getAccessToken();
    if (!token) return;
    setBusy(true);
    setError(null);
    setMsg(null);
    try {
      const r = await fn(token);
      setMsg(ok ?? JSON.stringify(r));
      return r;
    } catch (e) {
      setError(e instanceof Error ? e.message : "Failed");
    } finally {
      setBusy(false);
    }
  }

  const [busy, setBusy] = useState(false);

  return (
    <div className="mx-auto max-w-2xl space-y-10 px-[var(--gutter)] py-10 md:py-14">
        <div className="section-rule flex flex-wrap items-end justify-between gap-4 pb-6">
          <div>
            <h1 className="font-[family-name:var(--font-display)] text-4xl font-semibold tracking-tight">
              Trust & your data
            </h1>
            <p className="mt-2 text-sm text-[var(--muted)]">
              Export, delete, support, promo codes, and safety feedback.
            </p>
          </div>
          <Link
            href="/me"
            className="rounded-[var(--radius)] border border-[var(--line)] bg-[var(--panel-solid)] px-3.5 py-2 text-sm font-semibold"
          >
            Profile
          </Link>
        </div>
        {error ? <p className="text-sm text-[var(--danger)]" role="alert">{error}</p> : null}
        {msg ? <p className="text-sm text-[var(--ok)]">{msg}</p> : null}

        <section className="space-y-3 border-t border-[var(--line)] pt-6">
          <h2 className="font-[family-name:var(--font-display)] text-2xl">Your data</h2>
          <div className="flex flex-wrap gap-3">
            <button
              type="button"
              disabled={busy}
              className="rounded-[var(--radius)] border border-[var(--line)] bg-[var(--panel-solid)] px-4 py-2 text-sm font-semibold"
              onClick={() =>
                run(async (t) => {
                  const data = await exportMyData(t);
                  setExportJson(JSON.stringify(data, null, 2));
                  return data;
                }, "Export ready")
              }
            >
              Download my data
            </button>
            <button
              type="button"
              disabled={busy}
              className="border border-red-400/40 px-4 py-2 text-sm text-red-200"
              onClick={() => {
                if (!confirm("Delete your account? This can’t be undone.")) return;
                run(async (t) => {
                  const r = await deleteMyAccount(t);
                  clearAccessToken();
                  router.replace("/");
                  return r;
                });
              }}
            >
              Delete account
            </button>
          </div>
          {exportJson ? (
            <pre className="max-h-64 overflow-auto border border-[var(--line)] p-3 text-xs text-[var(--muted)]">
              {exportJson}
            </pre>
          ) : null}
        </section>

        <section className="space-y-3 border-t border-[var(--line)] pt-6">
          <h2 className="font-[family-name:var(--font-display)] text-2xl">Rate a session</h2>
          <input
            className="w-full border border-[var(--line)] bg-transparent px-3 py-2 text-sm"
            placeholder="Booking UUID"
            value={rating.bookingId}
            onChange={(e) => setRating({ ...rating, bookingId: e.target.value })}
          />
          <div className="flex gap-3">
            <input
              type="number"
              min={1}
              max={5}
              className="w-20 border border-[var(--line)] bg-transparent px-3 py-2 text-sm"
              value={rating.stars}
              onChange={(e) =>
                setRating({ ...rating, stars: Number(e.target.value) })
              }
            />
            <label className="flex items-center gap-2 text-sm text-[var(--muted)]">
              <input
                type="checkbox"
                checked={rating.feltSafe}
                onChange={(e) =>
                  setRating({ ...rating, feltSafe: e.target.checked })
                }
              />
              Felt safe?
            </label>
          </div>
          <textarea
            className="w-full border border-[var(--line)] bg-transparent px-3 py-2 text-sm"
            placeholder="Optional note (we hide harsh language)"
            value={rating.reviewText}
            onChange={(e) => setRating({ ...rating, reviewText: e.target.value })}
          />
          <button
            type="button"
            disabled={busy || !rating.bookingId}
            className="rounded-[var(--radius)] bg-[var(--accent)] px-4 py-2 text-sm font-semibold text-[var(--accent-ink)]"
            onClick={() =>
              run((t) =>
                rateBooking(t, {
                  bookingId: rating.bookingId,
                  stars: rating.stars,
                  reviewText: rating.reviewText,
                  feltSafe: rating.feltSafe,
                }),
              )
            }
          >
            Send rating
          </button>
        </section>

        <section className="space-y-3 border-t border-[var(--line)] pt-6">
          <h2 className="font-[family-name:var(--font-display)] text-2xl">Support</h2>
          <input
            className="w-full border border-[var(--line)] bg-transparent px-3 py-2 text-sm"
            placeholder="Email"
            value={support.email}
            onChange={(e) => setSupport({ ...support, email: e.target.value })}
          />
          <input
            className="w-full border border-[var(--line)] bg-transparent px-3 py-2 text-sm"
            placeholder="Subject"
            value={support.subject}
            onChange={(e) => setSupport({ ...support, subject: e.target.value })}
          />
          <textarea
            className="w-full border border-[var(--line)] bg-transparent px-3 py-2 text-sm"
            placeholder="Body"
            value={support.body}
            onChange={(e) => setSupport({ ...support, body: e.target.value })}
          />
          <button
            type="button"
            disabled={busy}
            className="rounded-[var(--radius)] border border-[var(--line)] bg-[var(--panel-solid)] px-4 py-2 text-sm font-semibold"
            onClick={() => run((t) => postSupportTicket(t, support))}
          >
            Open ticket
          </button>
        </section>

        <section className="space-y-3 border-t border-[var(--line)] pt-6">
          <h2 className="font-[family-name:var(--font-display)] text-2xl">Promo / feedback / appeal</h2>
          <div className="flex gap-2">
            <input
              className="flex-1 border border-[var(--line)] bg-transparent px-3 py-2 text-sm"
              placeholder="Promo code"
              value={promo}
              onChange={(e) => setPromo(e.target.value)}
            />
            <button
              type="button"
              disabled={busy || !promo}
              className="border border-[var(--line)] px-3 py-2 text-sm"
              onClick={() => run((t) => redeemPromo(t, promo))}
            >
              Redeem
            </button>
          </div>
          <textarea
            className="w-full border border-[var(--line)] bg-transparent px-3 py-2 text-sm"
            placeholder="Ban appeal — one chance if you’re suspended"
            value={appeal}
            onChange={(e) => setAppeal(e.target.value)}
          />
          <button
            type="button"
            disabled={busy || !appeal}
            className="rounded-[var(--radius)] border border-[var(--line)] bg-[var(--panel-solid)] px-4 py-2 text-sm font-semibold"
            onClick={() => run((t) => postBanAppeal(t, appeal))}
          >
            Send appeal
          </button>
          <textarea
            className="w-full border border-[var(--line)] bg-transparent px-3 py-2 text-sm"
            placeholder="Found a bug or have a thought? Write it here."
            value={feedback.body}
            onChange={(e) => setFeedback({ ...feedback, body: e.target.value })}
          />
          <button
            type="button"
            disabled={busy || !feedback.body}
            className="rounded-[var(--radius)] border border-[var(--line)] bg-[var(--panel-solid)] px-4 py-2 text-sm font-semibold"
            onClick={() => run((t) => postFeedback(t, feedback.kind, feedback.body))}
          >
            Send note
          </button>
        </section>
    </div>
  );
}
