"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import {
  confirmPayment,
  createBookingPayment,
  fetchEarningsPreview,
  fetchInvoices,
  fetchPaymentStatus,
  fetchPayoutMe,
  fetchPayoutStatement,
  markDigilocker,
  requestPayout,
  setInrCaps,
  submitPayoutKyc,
} from "@/lib/api";
import { getAccessToken } from "@/lib/auth";

export function MoneyPanel() {
  const router = useRouter();
  const [status, setStatus] = useState<Record<string, unknown> | null>(null);
  const [payout, setPayout] = useState<Record<string, unknown> | null>(null);
  const [preview, setPreview] = useState<Record<string, unknown> | null>(null);
  const [invoices, setInvoices] = useState<Record<string, unknown>[]>([]);
  const [statement, setStatement] = useState<Record<string, unknown>[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [msg, setMsg] = useState<string | null>(null);
  const [amountPaise, setAmountPaise] = useState(50000);
  const [bookingId, setBookingId] = useState("");
  const [kyc, setKyc] = useState({
    pan: "",
    upi: "",
    ifsc: "",
    schedule: "WEEKLY",
  });

  async function reload() {
    const token = getAccessToken();
    if (!token) {
      router.replace("/login");
      return;
    }
    setError(null);
    const [s, p, inv, st, prev] = await Promise.all([
      fetchPaymentStatus(),
      fetchPayoutMe(token),
      fetchInvoices(token),
      fetchPayoutStatement(token),
      fetchEarningsPreview(amountPaise, "EACH_OWN"),
    ]);
    setStatus(s);
    setPayout(p);
    setInvoices(inv);
    setStatement(st);
    setPreview(prev);
  }

  useEffect(() => {
    void reload().catch((e) =>
      setError(e instanceof Error ? e.message : "Failed"),
    );
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  return (
    <div className="mx-auto max-w-5xl space-y-10 px-[var(--gutter)] py-10 md:py-14">
      <div className="section-rule pb-6">
        <h1 className="font-[family-name:var(--font-display)] text-4xl font-semibold tracking-tight">
          Money & KYC
        </h1>
        <p className="mt-2 text-sm text-[var(--muted)] md:text-base">
          INR escrow · payout KYC · invoices. Live Razorpay waits on company
          entity + lawyer/CA.
        </p>
        <div className="mt-4 flex flex-wrap gap-3 text-sm">
          <Link
            href="/billing"
            className="rounded-[var(--radius)] border border-[var(--line)] bg-[var(--panel-solid)] px-3.5 py-2 font-semibold"
          >
            Plans & coins
          </Link>
          <Link
            href="/legal/refunds"
            className="rounded-[var(--radius)] px-3.5 py-2 font-medium text-[var(--muted)] underline-offset-4 hover:underline"
          >
            Refund policy
          </Link>
          <Link
            href="/me"
            className="rounded-[var(--radius)] px-3.5 py-2 font-medium text-[var(--muted)] underline-offset-4 hover:underline"
          >
            Profile
          </Link>
        </div>
      </div>

      {error ? <p className="text-sm text-[var(--danger)]" role="alert">{error}</p> : null}
      {msg ? <p className="text-sm text-[var(--muted)]">{msg}</p> : null}

      {status ? (
        <section className="space-y-2">
          <h2 className="text-xl font-semibold">Payment rails</h2>
          <p className="text-sm text-[var(--muted)]">
            Currency {String(status.currency)} · Razorpay{" "}
            {status.razorpayEnabled ? "on" : "stub"} · Live checkout{" "}
            {status.liveCheckoutAllowed ? "allowed" : "blocked"} · Commission{" "}
            {String(status.commissionPercent)}%
          </p>
          <p className="text-sm text-[var(--muted)]">
            Methods: {Array.isArray(status.methods) ? status.methods.join(" · ") : "—"}
          </p>
          <p className="text-sm text-[var(--muted)]">{String(status.lawyerCaGate)}</p>
        </section>
      ) : null}

      {preview ? (
        <section className="space-y-2">
          <h2 className="text-xl font-semibold">You earn after fee</h2>
          <p>
            Gross ₹{(amountPaise / 100).toFixed(0)} → you earn ₹
            {Number(preview.youEarnInr).toFixed(2)} after{" "}
            {String(preview.commissionPercent)}% marketplace fee. Venue:{" "}
            {String(preview.whoPaysVenue)}.
          </p>
          <label className="block text-sm">
            Preview amount (paise)
            <input
              className="mt-1 block w-full max-w-xs border border-[var(--line)] bg-transparent px-3 py-2"
              type="number"
              value={amountPaise}
              onChange={(e) => setAmountPaise(Number(e.target.value))}
            />
          </label>
          <button
            type="button"
            className="rounded-[var(--radius)] border border-[var(--line)] bg-[var(--panel-solid)] px-4 py-2 text-sm font-semibold"
            onClick={() =>
              void fetchEarningsPreview(amountPaise, "EACH_OWN")
                .then(setPreview)
                .catch((e) => setError(e instanceof Error ? e.message : "Preview failed"))
            }
          >
            Refresh preview
          </button>
        </section>
      ) : null}

      {payout ? (
        <section className="space-y-3">
          <h2 className="text-xl font-semibold">Payout KYC</h2>
          <p className="text-sm text-[var(--muted)]">
            Balance ₹{(Number(payout.payoutBalancePaise) / 100).toFixed(2)} · Min ₹
            {(Number(payout.minPayoutPaise) / 100).toFixed(0)} · Verified{" "}
            {payout.verified ? "yes" : "no"} · {String(payout.marketplaceNote)}
          </p>
          <div className="grid max-w-lg gap-2">
            <input
              className="border border-[var(--line)] bg-transparent px-3 py-2"
              placeholder="PAN"
              value={kyc.pan}
              onChange={(e) => setKyc({ ...kyc, pan: e.target.value })}
            />
            <input
              className="border border-[var(--line)] bg-transparent px-3 py-2"
              placeholder="UPI VPA"
              value={kyc.upi}
              onChange={(e) => setKyc({ ...kyc, upi: e.target.value })}
            />
            <input
              className="border border-[var(--line)] bg-transparent px-3 py-2"
              placeholder="IFSC (optional)"
              value={kyc.ifsc}
              onChange={(e) => setKyc({ ...kyc, ifsc: e.target.value })}
            />
            <select
              className="border border-[var(--line)] bg-transparent px-3 py-2"
              value={kyc.schedule}
              onChange={(e) => setKyc({ ...kyc, schedule: e.target.value })}
            >
              <option value="WEEKLY">Weekly</option>
              <option value="INSTANT">Instant (after dual confirm)</option>
            </select>
          </div>
          <div className="flex flex-wrap gap-2">
            <button
              type="button"
              className="rounded-[var(--radius)] border border-[var(--line)] bg-[var(--panel-solid)] px-4 py-2 text-sm font-semibold"
              onClick={() => {
                const token = getAccessToken();
                if (!token) return;
                void submitPayoutKyc(token, kyc)
                  .then((p) => {
                    setPayout(p);
                    setMsg("Payout KYC saved");
                  })
                  .catch((e) =>
                    setError(e instanceof Error ? e.message : "KYC failed"),
                  );
              }}
            >
              Save KYC
            </button>
            <button
              type="button"
              className="rounded-[var(--radius)] border border-[var(--line)] bg-[var(--panel-solid)] px-4 py-2 text-sm font-semibold"
              onClick={() => {
                const token = getAccessToken();
                if (!token) return;
                void requestPayout(token)
                  .then((r) => setMsg(`Payout ${String(r.status)}`))
                  .catch((e) =>
                    setError(e instanceof Error ? e.message : "Payout failed"),
                  );
              }}
            >
              Request payout
            </button>
            <button
              type="button"
              className="rounded-[var(--radius)] border border-[var(--line)] bg-[var(--panel-solid)] px-4 py-2 text-sm font-semibold"
              onClick={() => {
                const token = getAccessToken();
                if (!token) return;
                void markDigilocker(token)
                  .then(() => setMsg("Strong KYC / DigiLocker stub marked"))
                  .catch((e) =>
                    setError(e instanceof Error ? e.message : "KYC failed"),
                  );
              }}
            >
              DigiLocker stub
            </button>
          </div>
        </section>
      ) : null}

      <section className="space-y-3">
        <h2 className="text-xl font-semibold">Pay booking escrow</h2>
        <input
          className="block w-full max-w-lg border border-[var(--line)] bg-transparent px-3 py-2"
          placeholder="Booking UUID"
          value={bookingId}
          onChange={(e) => setBookingId(e.target.value)}
        />
        <button
          type="button"
              className="rounded-[var(--radius)] border border-[var(--line)] bg-[var(--panel-solid)] px-4 py-2 text-sm font-semibold"
          onClick={() => {
            const token = getAccessToken();
            if (!token || !bookingId) return;
            void createBookingPayment(token, {
              bookingId,
              amountPaise,
              idempotencyKey: `web-${bookingId}-${amountPaise}`,
            })
              .then(async (intent) => {
                const id = String(intent.id);
                const confirmed = await confirmPayment(token, id);
                setMsg(`Payment ${String(confirmed.status)} · escrow held`);
                await reload();
              })
              .catch((e) =>
                setError(e instanceof Error ? e.message : "Pay failed"),
              );
          }}
        >
          Create + confirm stub payment
        </button>
      </section>

      <section className="space-y-2">
        <h2 className="text-xl font-semibold">Spending caps (opt-in)</h2>
        <button
          type="button"
              className="rounded-[var(--radius)] border border-[var(--line)] bg-[var(--panel-solid)] px-4 py-2 text-sm font-semibold"
          onClick={() => {
            const token = getAccessToken();
            if (!token) return;
            void setInrCaps(token, {
              dailyInrCapPaise: 200000,
              weeklyInrCapPaise: 1000000,
            })
              .then(() => setMsg("INR caps set (₹2k/day · ₹10k/week)"))
              .catch((e) =>
                setError(e instanceof Error ? e.message : "Caps failed"),
              );
          }}
        >
          Set sample INR caps
        </button>
      </section>

      <section className="space-y-2">
        <h2 className="text-xl font-semibold">Invoices</h2>
        {invoices.length === 0 ? (
          <p className="text-sm text-[var(--muted)]">No invoices yet.</p>
        ) : (
          <ul className="space-y-1 text-sm">
            {invoices.map((i) => (
              <li key={String(i.id)}>
                {String(i.invoiceNumber)} · ₹
                {(Number(i.amountPaise) / 100).toFixed(2)}
              </li>
            ))}
          </ul>
        )}
      </section>

      <section className="space-y-2">
        <h2 className="text-xl font-semibold">Payout statement</h2>
        {statement.length === 0 ? (
          <p className="text-sm text-[var(--muted)]">No ledger rows yet.</p>
        ) : (
          <ul className="space-y-1 text-sm">
            {statement.map((e) => (
              <li key={String(e.id)}>
                {String(e.type)} · ₹{(Number(e.amountPaise) / 100).toFixed(2)} ·{" "}
                {String(e.note)}
              </li>
            ))}
          </ul>
        )}
        <a
          className="inline-block text-sm underline"
          href={`${process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080"}/api/v1/payouts/me/tax.csv`}
          onClick={(e) => {
            const token = getAccessToken();
            if (!token) {
              e.preventDefault();
              return;
            }
            e.preventDefault();
            void fetch(
              `${process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080"}/api/v1/payouts/me/tax.csv`,
              { headers: { Authorization: `Bearer ${token}` } },
            )
              .then((r) => r.text())
              .then((csv) => {
                const blob = new Blob([csv], { type: "text/csv" });
                const url = URL.createObjectURL(blob);
                const a = document.createElement("a");
                a.href = url;
                a.download = "payout-tax.csv";
                a.click();
              })
              .catch((err) =>
                setError(err instanceof Error ? err.message : "CSV failed"),
              );
          }}
        >
          Download tax CSV
        </a>
      </section>
    </div>
  );
}
