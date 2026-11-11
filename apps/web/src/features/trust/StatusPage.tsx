"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { fetchPublicStatus } from "@/lib/api";

export function StatusPage() {
  const [data, setData] = useState<{
    status: string;
    brand: string;
    backupRetention?: string;
    flags?: { key: string; enabled: boolean; note: string }[];
  } | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetchPublicStatus()
      .then(setData)
      .catch((e) => setError(e instanceof Error ? e.message : "Failed"));
  }, []);

  return (
    <main className="hero-atmosphere min-h-[100svh] px-6 py-12 md:px-12">
      <div className="mx-auto max-w-2xl space-y-8">
        <Link
          href="/"
          className="font-[family-name:var(--font-display)] text-2xl font-semibold"
        >
          The Buddies
        </Link>
        <h1 className="font-[family-name:var(--font-display)] text-4xl font-semibold">
          Status
        </h1>
        {error ? <p className="text-sm text-red-300">{error}</p> : null}
        {data ? (
          <>
            <p className="text-lg">
              {data.brand}:{" "}
              <span
                className={
                  data.status === "OK" ? "text-emerald-300" : "text-amber-300"
                }
              >
                {data.status}
              </span>
            </p>
            <p className="text-sm text-[var(--muted)]">{data.backupRetention}</p>
            <ul className="space-y-2 text-sm text-[var(--muted)]">
              {(data.flags ?? []).map((f) => (
                <li key={f.key}>
                  {f.key}: {f.enabled ? "on" : "off"}
                  {f.note ? ` — ${f.note}` : ""}
                </li>
              ))}
            </ul>
          </>
        ) : !error ? (
          <p className="text-[var(--muted)]">Checking…</p>
        ) : null}
      </div>
    </main>
  );
}
