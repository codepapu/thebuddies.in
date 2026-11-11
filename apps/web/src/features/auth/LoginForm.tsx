"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import {
  apiBase,
  fetchAuthProviders,
  requestEmailOtp,
  verifyEmailOtp,
} from "@/lib/api";
import { saveAccessToken } from "@/lib/auth";
import { Locale, t } from "@/lib/i18n";

export function LoginForm() {
  const router = useRouter();
  const [locale, setLocale] = useState<Locale>("en");
  const [email, setEmail] = useState("");
  const [code, setCode] = useState("");
  const [captchaStub, setCaptchaStub] = useState("");
  const [step, setStep] = useState<"email" | "otp">("email");
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const [providers, setProviders] = useState<{
    google: boolean;
    telegram: boolean;
    googleAuthUrl: string;
  } | null>(null);

  useEffect(() => {
    fetchAuthProviders()
      .then((p) =>
        setProviders({
          google: p.google,
          telegram: p.telegram,
          googleAuthUrl: p.googleAuthUrl,
        }),
      )
      .catch(() => setProviders({ google: false, telegram: false, googleAuthUrl: "" }));
  }, []);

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
      const res = await verifyEmailOtp(email, code, captchaStub || undefined);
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
      <div className="mb-4 flex gap-2 text-xs">
        <button
          type="button"
          className={locale === "en" ? "underline" : "text-[var(--muted)]"}
          onClick={() => setLocale("en")}
        >
          English
        </button>
        <button
          type="button"
          className={locale === "hi" ? "underline" : "text-[var(--muted)]"}
          onClick={() => setLocale("hi")}
        >
          हिन्दी
        </button>
      </div>
      <h1 className="font-[family-name:var(--font-display)] text-4xl font-semibold">
        {t(locale, "loginTitle")}
      </h1>
      <p className="mt-3 text-sm text-[var(--muted)]">
        {t(locale, "loginSubtitle")}
      </p>

      {!providers ? (
        <p className="mt-6 text-sm text-[var(--muted)]">
          {t(locale, "loadingProviders")}
        </p>
      ) : null}

      {providers?.google ? (
        <a
          href={`${apiBase()}${providers.googleAuthUrl}`}
          className="mt-6 block w-full border border-[var(--line)] px-4 py-3 text-center text-sm"
        >
          {t(locale, "google")}
        </a>
      ) : null}

      {step === "email" ? (
        <form onSubmit={onRequestOtp} className="mt-8 space-y-4">
          <label className="block text-sm">
            {t(locale, "email")}
            <input
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="mt-2 w-full border border-[var(--line)] bg-transparent px-3 py-3 outline-none focus:border-[var(--accent)]"
              placeholder="you@email.com"
            />
          </label>
          <p className="text-xs leading-relaxed text-[var(--muted)]">
            You must be 18 or older. Hangouts stay platonic — gym, study, café —
            not dating-for-hire.{" "}
            <a href="/legal/terms" className="underline">
              Read the terms
            </a>
            .
          </p>
          <button
            type="submit"
            disabled={busy}
            className="w-full bg-[var(--accent)] px-4 py-3 text-sm font-semibold text-[#1a1208] disabled:opacity-60"
          >
            {busy ? t(locale, "sending") : t(locale, "sendCode")}
          </button>
        </form>
      ) : (
        <form onSubmit={onVerify} className="mt-8 space-y-4">
          {message ? (
            <p className="text-sm text-[var(--muted)]">{message}</p>
          ) : null}
          <label className="block text-sm">
            {t(locale, "code")}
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
          <label className="block text-sm">
            {t(locale, "captcha")}
            <input
              value={captchaStub}
              onChange={(e) => setCaptchaStub(e.target.value)}
              className="mt-2 w-full border border-[var(--line)] bg-transparent px-3 py-3 outline-none focus:border-[var(--accent)]"
              placeholder="pass"
            />
          </label>
          <p className="text-xs text-[var(--muted)]">{t(locale, "captchaHint")}</p>
          <button
            type="submit"
            disabled={busy}
            className="w-full bg-[var(--accent)] px-4 py-3 text-sm font-semibold text-[#1a1208] disabled:opacity-60"
          >
            {busy ? t(locale, "checking") : t(locale, "verify")}
          </button>
          <button
            type="button"
            className="w-full text-sm text-[var(--muted)] underline"
            onClick={() => setStep("email")}
          >
            {t(locale, "differentEmail")}
          </button>
        </form>
      )}

      {error ? <p className="mt-4 text-sm text-red-300">{error}</p> : null}
      {error && !email ? (
        <p className="mt-2 text-sm text-[var(--muted)]">Empty state — enter an email to begin.</p>
      ) : null}
    </div>
  );
}
