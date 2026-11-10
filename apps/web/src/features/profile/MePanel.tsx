"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import {
  fetchMe,
  submitVerification,
  updateDisplayName,
} from "@/lib/api";
import { clearAccessToken, getAccessToken } from "@/lib/auth";

type Me = {
  id: string;
  email: string;
  displayName: string;
  role: string;
  status: string;
  deleteAfter: string;
};

export function MePanel() {
  const router = useRouter();
  const [me, setMe] = useState<Me | null>(null);
  const [name, setName] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    const token = getAccessToken();
    if (!token) {
      router.replace("/login");
      return;
    }
    fetchMe(token)
      .then((data) => {
        setMe(data);
        setName(data.displayName || "");
      })
      .catch(() => {
        clearAccessToken();
        router.replace("/login");
      });
  }, [router]);

  async function saveName(e: React.FormEvent) {
    e.preventDefault();
    const token = getAccessToken();
    if (!token) return;
    setBusy(true);
    setError(null);
    try {
      const data = await updateDisplayName(token, name);
      setMe(data as Me);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed");
    } finally {
      setBusy(false);
    }
  }

  async function onSubmitVerify() {
    const token = getAccessToken();
    if (!token) return;
    setBusy(true);
    setError(null);
    try {
      const data = await submitVerification(token);
      setMe(data as Me);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed");
    } finally {
      setBusy(false);
    }
  }

  if (!me) {
    return <p className="text-[var(--muted)]">Loading profile…</p>;
  }

  return (
    <div className="max-w-lg space-y-6">
      <h1 className="font-[family-name:var(--font-display)] text-4xl font-semibold">
        Your profile
      </h1>
      <dl className="space-y-2 text-sm text-[var(--muted)]">
        <div>
          <dt className="inline font-medium text-[var(--foreground)]">Email: </dt>
          <dd className="inline">{me.email}</dd>
        </div>
        <div>
          <dt className="inline font-medium text-[var(--foreground)]">Status: </dt>
          <dd className="inline">{me.status}</dd>
        </div>
        <div>
          <dt className="inline font-medium text-[var(--foreground)]">Role: </dt>
          <dd className="inline">{me.role}</dd>
        </div>
        {me.deleteAfter ? (
          <div>
            <dt className="inline font-medium text-[var(--accent)]">
              Verify by:{" "}
            </dt>
            <dd className="inline">{me.deleteAfter} or profile auto-deletes</dd>
          </div>
        ) : null}
      </dl>

      <form onSubmit={saveName} className="space-y-3">
        <label className="block text-sm">
          Display name
          <input
            value={name}
            onChange={(e) => setName(e.target.value)}
            className="mt-2 w-full border border-[var(--line)] bg-transparent px-3 py-3 outline-none focus:border-[var(--accent)]"
            required
          />
        </label>
        <button
          type="submit"
          disabled={busy}
          className="bg-[var(--accent)] px-4 py-3 text-sm font-semibold text-[#1a1208]"
        >
          Save name
        </button>
      </form>

      {me.status === "DRAFT" || me.status === "REJECTED" ? (
        <button
          type="button"
          disabled={busy}
          onClick={onSubmitVerify}
          className="border border-[var(--line)] px-4 py-3 text-sm"
        >
          Submit for verification
        </button>
      ) : null}

      {error ? <p className="text-sm text-red-300">{error}</p> : null}

      <button
        type="button"
        className="text-sm text-[var(--muted)] underline"
        onClick={() => {
          clearAccessToken();
          router.push("/login");
        }}
      >
        Log out
      </button>
    </div>
  );
}
