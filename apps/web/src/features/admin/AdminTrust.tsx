"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import {
  adminDecideDispute,
  adminListDisputes,
  adminListFlags,
  adminListReports,
  adminSetFlag,
  adminSuspendUser,
  adminWarnUser,
  fetchMe,
} from "@/lib/api";
import { clearAccessToken, getAccessToken } from "@/lib/auth";

export function AdminTrust() {
  const router = useRouter();
  const [error, setError] = useState<string | null>(null);
  const [reports, setReports] = useState<Record<string, unknown>[]>([]);
  const [disputes, setDisputes] = useState<Record<string, unknown>[]>([]);
  const [flags, setFlags] = useState<{ key: string; enabled: boolean; note: string }[]>(
    [],
  );
  const [suspendId, setSuspendId] = useState("");

  async function load(token: string) {
    const me = await fetchMe(token);
    if (me.role !== "ADMIN") {
      setError("Admin only");
      return;
    }
    const [r, d, f] = await Promise.all([
      adminListReports(token),
      adminListDisputes(token),
      adminListFlags(token),
    ]);
    setReports(r);
    setDisputes(d);
    setFlags(f as { key: string; enabled: boolean; note: string }[]);
  }

  useEffect(() => {
    const token = getAccessToken();
    if (!token) {
      router.replace("/login");
      return;
    }
    load(token).catch((e) => {
      setError(e instanceof Error ? e.message : "Failed");
      clearAccessToken();
      router.replace("/login");
    });
  }, [router]);

  return (
    <div className="mx-auto max-w-3xl space-y-8 px-6 py-10">
      <div className="flex justify-between gap-4">
        <h1 className="font-[family-name:var(--font-display)] text-4xl font-semibold">
          Trust ops
        </h1>
        <Link href="/admin" className="text-sm underline">
          Verify queue
        </Link>
      </div>
      {error ? <p className="text-sm text-red-300">{error}</p> : null}

      <section className="space-y-3">
        <h2 className="text-xl font-semibold">Reports ({reports.length})</h2>
        <ul className="space-y-2 text-sm text-[var(--muted)]">
          {reports.map((r) => (
            <li key={String(r.id)}>
              {String(r.reason)} · target {String(r.targetUserId || "—")}
            </li>
          ))}
          {reports.length === 0 ? <li>Empty queue</li> : null}
        </ul>
      </section>

      <section className="space-y-3">
        <h2 className="text-xl font-semibold">Disputes admin ({disputes.length})</h2>
        <ul className="space-y-3 text-sm">
          {disputes.map((d) => (
            <li key={String(d.id)} className="border border-[var(--line)] p-3">
              {String(d.reasonCode)} · {String(d.status)}
              <div className="mt-2 flex flex-wrap gap-2">
                {["FULL", "PARTIAL", "NONE", "WARNING", "BAN"].map((dec) => (
                  <button
                    key={dec}
                    type="button"
                    className="border border-[var(--line)] px-2 py-1 text-xs"
                    onClick={async () => {
                      const token = getAccessToken();
                      if (!token) return;
                      await adminDecideDispute(token, String(d.id), dec);
                      await load(token);
                    }}
                  >
                    {dec}
                  </button>
                ))}
              </div>
            </li>
          ))}
          {disputes.length === 0 ? (
            <li className="text-[var(--muted)]">No ADMIN-queue disputes</li>
          ) : null}
        </ul>
      </section>

      <section className="space-y-3">
        <h2 className="text-xl font-semibold">Kill switches</h2>
        <ul className="space-y-2">
          {flags.map((f) => (
            <li key={f.key} className="flex items-center justify-between gap-4 text-sm">
              <span>
                {f.key} {f.note ? `— ${f.note}` : ""}
              </span>
              <button
                type="button"
                className="border border-[var(--line)] px-3 py-1"
                onClick={async () => {
                  const token = getAccessToken();
                  if (!token) return;
                  await adminSetFlag(token, f.key, !f.enabled);
                  await load(token);
                }}
              >
                {f.enabled ? "Disable" : "Enable"}
              </button>
            </li>
          ))}
        </ul>
      </section>

      <section className="space-y-3">
        <h2 className="text-xl font-semibold">Warn / suspend</h2>
        <div className="flex gap-2">
          <input
            className="flex-1 border border-[var(--line)] bg-transparent px-3 py-2 text-sm"
            placeholder="User UUID"
            value={suspendId}
            onChange={(e) => setSuspendId(e.target.value)}
          />
          <button
            type="button"
            className="border border-[var(--line)] px-3 py-2 text-sm"
            onClick={async () => {
              const token = getAccessToken();
              if (!token || !suspendId) return;
              await adminWarnUser(token, suspendId, "Community warning");
            }}
          >
            Warn
          </button>
          <button
            type="button"
            className="border border-red-400/40 px-3 py-2 text-sm text-red-200"
            onClick={async () => {
              const token = getAccessToken();
              if (!token || !suspendId) return;
              await adminSuspendUser(token, suspendId, "Admin suspend");
            }}
          >
            Suspend
          </button>
        </div>
      </section>
    </div>
  );
}
