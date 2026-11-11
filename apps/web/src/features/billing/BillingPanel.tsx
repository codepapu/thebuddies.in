"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import {
  cancelSubscription,
  changePlan,
  fetchBillingMe,
  fetchPlans,
  fetchWallet,
  postBusinessLead,
  postEarningsCalc,
} from "@/lib/api";
import { getAccessToken } from "@/lib/auth";

type Plan = {
  tier: string;
  radiusKm: number;
  bands: string[];
  maxOpenBookings: number;
  instantBook: boolean;
  voiceFreeMinutesPerDay: number;
  videoFreeMinutesPerDay: number;
};

export function BillingPanel() {
  const router = useRouter();
  const [plans, setPlans] = useState<Plan[]>([]);
  const [sub, setSub] = useState<Record<string, unknown> | null>(null);
  const [wallet, setWallet] = useState<Record<string, unknown> | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [msg, setMsg] = useState<string | null>(null);
  const [earn, setEarn] = useState<Record<string, unknown> | null>(null);
  const [lead, setLead] = useState({ companyName: "", contactEmail: "", cities: "Bengaluru", monthlyHours: 20, notes: "" });

  async function reload() {
    const token = getAccessToken();
    if (!token) {
      router.replace("/login");
      return;
    }
    setError(null);
    const [p, s, w] = await Promise.all([
      fetchPlans(token),
      fetchBillingMe(token),
      fetchWallet(token),
    ]);
    setPlans(p as Plan[]);
    setSub(s);
    setWallet(w);
  }

  useEffect(() => {
    void reload().catch((e) => setError(e instanceof Error ? e.message : "Failed"));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  return (
    <div className="mx-auto max-w-5xl space-y-10 px-[var(--gutter)] py-10 md:py-14">
      <div className="section-rule pb-6">
        <h1 className="font-[family-name:var(--font-display)] text-4xl font-semibold tracking-tight">
          Plans & coins
        </h1>
        <p className="mt-2 text-sm text-[var(--muted)] md:text-base">
          Silver→Business entitlements · closed-loop coins (not cash)
        </p>
        <div className="mt-4 flex flex-wrap gap-3 text-sm">
          <Link
            href="/money"
            className="rounded-[var(--radius)] border border-[var(--line)] bg-[var(--panel-solid)] px-3.5 py-2 font-semibold"
          >
            Money & KYC (INR)
          </Link>
          <Link
            href="/me"
            className="rounded-[var(--radius)] px-3.5 py-2 font-medium text-[var(--muted)] underline-offset-4 hover:underline"
          >
            Back to profile
          </Link>
        </div>
      </div>

      {error ? <p className="text-sm text-[var(--danger)]" role="alert">{error}</p> : null}
      {msg ? <p className="text-sm text-[var(--muted)]">{msg}</p> : null}

      {sub ? (
        <section className="space-y-2">
          <h2 className="text-xl font-semibold">Your plan</h2>
          <p>
            <span className="font-semibold">{String(sub.tier)}</span>
            {sub.premiumBadge ? " · Premium badge" : ""}
            {sub.pendingTier ? ` · pending → ${String(sub.pendingTier)}` : ""}
          </p>
          <p className="text-sm text-[var(--muted)]">
            Period end: {String(sub.periodEnd || "—")} · {String(sub.prorationRule)}
          </p>
          <button
            type="button"
            className="rounded-[var(--radius)] border border-[var(--line)] bg-[var(--panel-solid)] px-4 py-2 text-sm font-semibold"
            onClick={async () => {
              const token = getAccessToken();
              if (!token) return;
              await cancelSubscription(token);
              setMsg("Cancel scheduled — benefits until period end");
              await reload();
            }}
          >
            Cancel at period end
          </button>
        </section>
      ) : null}

      <section className="space-y-4">
        <h2 className="text-xl font-semibold">Plans</h2>
        <div className="grid gap-4 md:grid-cols-2">
          {plans.map((p) => (
            <div key={p.tier} className="border border-[var(--line)] p-4">
              <p className="text-lg font-semibold">{p.tier}</p>
              <p className="mt-1 text-sm text-[var(--muted)]">
                Nearby {p.radiusKm} km · bands {p.bands.join(", ")} · max open{" "}
                {p.maxOpenBookings}
                {p.instantBook ? " · Instant Book" : ""}
              </p>
              <p className="mt-1 text-sm text-[var(--muted)]">
                Free voice {p.voiceFreeMinutesPerDay}m / video {p.videoFreeMinutesPerDay}m / day
              </p>
              {p.tier === "BUSINESS" ? (
                <p className="mt-2 text-sm">Custom quote — use Business lead form</p>
              ) : (
                <button
                  type="button"
                  className="mt-3 rounded-[var(--radius)] bg-[var(--accent)] px-4 py-2 text-sm font-semibold text-[var(--accent-ink)]"
                  onClick={async () => {
                    const token = getAccessToken();
                    if (!token) return;
                    try {
                      await changePlan(token, p.tier);
                      setMsg(`Plan change applied / scheduled: ${p.tier}`);
                      await reload();
                    } catch (e) {
                      setError(e instanceof Error ? e.message : "Plan change failed");
                    }
                  }}
                >
                  Select {p.tier}
                </button>
              )}
            </div>
          ))}
        </div>
        <p className="text-sm text-[var(--muted)]">
          Silver companions stay discoverable in S1–S2 Nearby — no pay-only burial. Featured slots are
          admin-labeled.
        </p>
      </section>

      {wallet ? (
        <section className="space-y-3">
          <h2 className="text-xl font-semibold">Coin wallet</h2>
          <p className="text-3xl font-semibold">{String(wallet.balance)}</p>
          <p className="text-sm text-[var(--muted)]">
            Closed-loop · not withdrawable · not transferable · promo credits expire in 6 months
          </p>
          <pre className="overflow-x-auto text-xs text-[var(--muted)]">
            {JSON.stringify(wallet.priceMatrix, null, 2)}
          </pre>
          <h3 className="font-semibold">Ledger / recharge history</h3>
          <ul className="max-h-64 space-y-1 overflow-y-auto text-sm">
            {((wallet.ledger as { type: string; amount: number; reason: string; createdAt: string }[]) || []).map(
              (row, i) => (
                <li key={i}>
                  {row.type} {row.amount > 0 ? "+" : ""}
                  {row.amount} · {row.reason}
                </li>
              ),
            )}
          </ul>
          <p className="text-sm text-[var(--muted)]">
            Recharge: admin grant until Razorpay (P07). Ask admin for promo/launch credits.
          </p>
        </section>
      ) : null}

      <section className="space-y-3">
        <h2 className="text-xl font-semibold">Business lead</h2>
        <p className="text-sm text-[var(--muted)]">
          Not a self-serve slider — admin custom quote (seats, SLA, contract).
        </p>
        <div className="grid gap-2 md:grid-cols-2">
          <input
            className="border border-[var(--line)] bg-transparent px-3 py-2"
            placeholder="Company"
            value={lead.companyName}
            onChange={(e) => setLead({ ...lead, companyName: e.target.value })}
          />
          <input
            className="border border-[var(--line)] bg-transparent px-3 py-2"
            placeholder="Contact email"
            value={lead.contactEmail}
            onChange={(e) => setLead({ ...lead, contactEmail: e.target.value })}
          />
          <input
            className="border border-[var(--line)] bg-transparent px-3 py-2"
            placeholder="Cities"
            value={lead.cities}
            onChange={(e) => setLead({ ...lead, cities: e.target.value })}
          />
          <input
            className="border border-[var(--line)] bg-transparent px-3 py-2"
            type="number"
            placeholder="Monthly hours"
            value={lead.monthlyHours}
            onChange={(e) => setLead({ ...lead, monthlyHours: Number(e.target.value) })}
          />
        </div>
        <textarea
          className="w-full border border-[var(--line)] bg-transparent px-3 py-2"
          placeholder="Notes"
          value={lead.notes}
          onChange={(e) => setLead({ ...lead, notes: e.target.value })}
        />
        <button
          type="button"
          className="rounded-[var(--radius)] border border-[var(--line)] bg-[var(--panel-solid)] px-4 py-2 text-sm font-semibold"
          onClick={async () => {
            const token = getAccessToken();
            if (!token) return;
            await postBusinessLead(token, lead);
            setMsg("Business lead submitted");
          }}
        >
          Submit for custom quote
        </button>
      </section>

      <section className="space-y-3">
        <h2 className="text-xl font-semibold">Earnings calculator</h2>
        <p className="text-sm text-[var(--muted)]">Illustrative only — not an income promise.</p>
        <button
          type="button"
          className="rounded-[var(--radius)] bg-[var(--accent)] px-4 py-2 text-sm font-semibold text-[var(--accent-ink)]"
          onClick={async () => {
            const token = getAccessToken();
            if (!token) return;
            const r = await postEarningsCalc(token, {
              sessionsPerWeek: 4,
              hoursPerSession: 2,
              hourlyRateInr: 499,
              platformFeePercent: 18,
            });
            setEarn(r);
          }}
        >
          Estimate (4×2h @ ₹499)
        </button>
        {earn ? (
          <p className="text-sm">
            Weekly net ₹{String(earn.weeklyNetInr)} · monthly ~₹{String(earn.monthlyNetInr)} —{" "}
            {String(earn.disclaimer)}
          </p>
        ) : null}
      </section>
    </div>
  );
}
