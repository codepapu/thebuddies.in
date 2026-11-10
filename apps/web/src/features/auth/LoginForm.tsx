"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { requestEmailOtp, verifyEmailOtp } from "@/lib/api";
import { saveAccessToken } from "@/lib/auth";

export function LoginForm() {
  const router = useRouter();
  const [email, setEmail] = useState("");
  const [code, setCode] = useState("");
  const [step, setStep] = useState<"email" | "otp">("email");
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  async function onRequestOtp(e: React.FormEvent) {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      const res = await requestEmailOtp(email);
      setMessage(`${res.message}. Local/dev: check API logs for the code.`);
      setStep("otp");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed");
    } finally {
      setBusy(false);
    }
  }

  async function onVerify(e: React.FormEvent) {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      const res = await verifyEmailOtp(email, code);
      saveAccessToken(res.accessToken);
      router.push("/me");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="mx-auto w-full max-w-md">
      <h1 className="font-[family-name:var(--font-display)] text-4xl font-semibold">
        Log in
      </h1>
      <p className="mt-3 text-sm text-[var(--muted)]">
        Email OTP only — no SMS. Google comes next when OAuth keys are set.
      </p>

      {step === "email" ? (
        <form onSubmit={onRequestOtp} className="mt-8 space-y-4">
          <label className="block text-sm">
            Email
            <input
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="mt-2 w-full border border-[var(--line)] bg-transparent px-3 py-3 outline-none focus:border-[var(--accent)]"
              placeholder="you@email.com"
            />
          </label>
          <button
            type="submit"
            disabled={busy}
            className="w-full bg-[var(--accent)] px-4 py-3 text-sm font-semibold text-[#1a1208] disabled:opacity-60"
          >
            {busy ? "Sending…" : "Send email code"}
          </button>
        </form>
      ) : (
        <form onSubmit={onVerify} className="mt-8 space-y-4">
          <p className="text-sm text-[var(--muted)]">{message}</p>
          <label className="block text-sm">
            6-digit code
            <input
              inputMode="numeric"
              pattern="[0-9]{6}"
              required
              value={code}
              onChange={(e) => setCode(e.target.value)}
              className="mt-2 w-full border border-[var(--line)] bg-transparent px-3 py-3 outline-none focus:border-[var(--accent)]"
              placeholder="123456"
            />
          </label>
          <button
            type="submit"
            disabled={busy}
            className="w-full bg-[var(--accent)] px-4 py-3 text-sm font-semibold text-[#1a1208] disabled:opacity-60"
          >
            {busy ? "Checking…" : "Verify & continue"}
          </button>
          <button
            type="button"
            className="w-full text-sm text-[var(--muted)] underline"
            onClick={() => setStep("email")}
          >
            Use a different email
          </button>
        </form>
      )}

      {error ? <p className="mt-4 text-sm text-red-300">{error}</p> : null}
    </div>
  );
}
