"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import {
  adminExtend,
  adminReject,
  adminVerify,
  fetchMe,
  fetchPendingProfiles,
  MeProfile,
} from "@/lib/api";
import { clearAccessToken, getAccessToken } from "@/lib/auth";

export function AdminQueue() {
  const router = useRouter();
  const [items, setItems] = useState<MeProfile[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const [reasons, setReasons] = useState<Record<string, string>>({});

  async function load(token: string) {
    const me = await fetchMe(token);
    if (me.role !== "ADMIN") {
      setError("You need an admin account");
      return;
    }
    const pending = await fetchPendingProfiles(token);
    setItems(pending);
  }

  useEffect(() => {
    const token = getAccessToken();
    if (!token) {
      router.replace("/login");
      return;
    }
    load(token).catch((err) => {
      setError(err instanceof Error ? err.message : "Failed");
      clearAccessToken();
      router.replace("/login");
    });
  }, [router]);

  async function act(fn: (token: string) => Promise<unknown>) {
    const token = getAccessToken();
    if (!token) return;
    setBusy(true);
    setError(null);
    try {
      await fn(token);
      await load(token);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="mx-auto max-w-3xl space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="font-[family-name:var(--font-display)] text-4xl font-semibold">
          Verify queue
        </h1>
        <div className="flex gap-4 text-sm">
          <Link href="/admin/trust" className="underline">
            Trust ops
          </Link>
          <Link href="/me" className="underline">
            Back to profile
          </Link>
        </div>
      </div>

      {error ? <p className="text-sm text-red-300">{error}</p> : null}

      {items.length === 0 && !error ? (
        <p className="text-[var(--muted)]">No pending profiles</p>
      ) : null}

      <ul className="space-y-6">
        {items.map((p) => (
          <li
            key={p.id}
            className="space-y-3 border border-[var(--line)] px-4 py-4"
          >
            <div className="text-sm">
              <p className="font-medium text-[var(--foreground)]">
                {p.displayName || p.email}
              </p>
              <p className="text-[var(--muted)]">{p.email}</p>
              <p className="text-[var(--muted)]">
                City: {p.city || "—"} · Completeness: {p.completenessPercent}%
              </p>
              <p className="text-[var(--accent)]">
                Delete in ~{p.hoursUntilDelete}h ({p.deleteAfter || "n/a"})
              </p>
              <p className="text-[var(--muted)]">
                ID media: {p.idDocumentKey || "missing"}
              </p>
            </div>
            <textarea
              className="w-full border border-[var(--line)] bg-transparent px-3 py-2 text-sm"
              placeholder="Reject reason"
              value={reasons[p.id] || ""}
              onChange={(e) =>
                setReasons({ ...reasons, [p.id]: e.target.value })
              }
            />
            <div className="flex flex-wrap gap-2">
              <button
                type="button"
                disabled={busy}
                className="rounded-[var(--radius)] bg-[var(--accent)] px-3 py-2 text-sm font-semibold text-[var(--accent-ink)]"
                onClick={() => void act((token) => adminVerify(token, p.id))}
              >
                Verify
              </button>
              <button
                type="button"
                disabled={busy}
                className="border border-[var(--line)] px-3 py-2 text-sm"
                onClick={() =>
                  void act((token) =>
                    adminReject(
                      token,
                      p.id,
                      reasons[p.id] || "Does not meet guidelines",
                    ),
                  )
                }
              >
                Reject
              </button>
              <button
                type="button"
                disabled={busy}
                className="border border-[var(--line)] px-3 py-2 text-sm"
                onClick={() => void act((token) => adminExtend(token, p.id))}
              >
                Extend 24h once
              </button>
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
}
