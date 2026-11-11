"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { PageIntro } from "@/components/site/PageIntro";
import { Notice } from "@/components/ui/Notice";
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
    <div className="mx-auto max-w-2xl space-y-8 px-[var(--gutter)] py-10 md:py-14">
      <PageIntro
        kicker="Public"
        title="Status"
        lede="Live service flags for The Buddies. If something’s off, check here first."
      />
      {error ? <Notice>{error}</Notice> : null}
      {data ? (
        <div className="surface-panel space-y-4 p-5 md:p-7">
          <p className="text-lg">
            {data.brand}:{" "}
            <span
              className={
                data.status === "OK"
                  ? "font-semibold text-[var(--ok)]"
                  : "font-semibold text-[var(--accent)]"
              }
            >
              {data.status}
            </span>
          </p>
          {data.backupRetention ? (
            <p className="text-sm text-[var(--muted)]">{data.backupRetention}</p>
          ) : null}
          <ul className="divide-y divide-[var(--line)] text-sm">
            {(data.flags ?? []).map((f) => (
              <li key={f.key} className="flex flex-wrap items-baseline gap-x-2 py-3 first:pt-0 last:pb-0">
                <span className="font-medium text-[var(--foreground)]">{f.key}</span>
                <span className="text-[var(--muted)]">{f.enabled ? "on" : "off"}</span>
                {f.note ? <span className="text-[var(--muted)]">· {f.note}</span> : null}
              </li>
            ))}
          </ul>
        </div>
      ) : !error ? (
        <p className="text-sm text-[var(--muted)]">Checking…</p>
      ) : null}
      <p className="text-sm text-[var(--muted)]">
        Something broken for you?{" "}
        <Link href="/help" className="font-medium text-[var(--foreground)] underline underline-offset-4">
          Help Center
        </Link>
        {" · "}
        <a
          href="mailto:grievance@thebuddies.in"
          className="font-medium text-[var(--foreground)] underline underline-offset-4"
        >
          grievance@thebuddies.in
        </a>
      </p>
    </div>
  );
}
