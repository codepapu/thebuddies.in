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
import { Button } from "@/components/ui/Button";
import { Field, TextInput } from "@/components/ui/Field";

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
      .catch(() =>
        setProviders({ google: false, telegram: false, googleAuthUrl: "" }),
      );
  }, []);

  async function onRequestOtp(e: React.FormEvent) {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      const res = await requestEmailOtp(email);
      setMessage(
        `${res.message} On this machine, the code is also in the API terminal.`,
      );
      setStep("otp");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Couldn’t send the code.");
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
      setError(err instanceof Error ? err.message : "Couldn’t verify that code.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="mx-auto w-full max-w-md">
      <div className="mb-6 flex gap-3 text-xs">
        <button
          type="button"
          className={
            locale === "en"
              ? "font-semibold text-[var(--foreground)]"
              : "text-[var(--muted)]"
          }
          onClick={() => setLocale("en")}
        >
          English
        </button>
        <button
          type="button"
          className={
            locale === "hi"
              ? "font-semibold text-[var(--foreground)]"
              : "text-[var(--muted)]"
          }
          onClick={() => setLocale("hi")}
        >
          हिन्दी
        </button>
      </div>

      <h2 className="font-[family-name:var(--font-display)] text-2xl font-semibold md:text-3xl">
        {t(locale, "loginTitle")}
      </h2>
      <p className="mt-2 text-sm text-[var(--muted)]">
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
          className="mt-6 flex w-full items-center justify-center rounded-[var(--radius)] border border-[var(--line)] bg-[var(--background)] px-4 py-3 text-sm font-medium transition hover:border-[var(--foreground)]/30"
        >
          {t(locale, "google")}
        </a>
      ) : null}

      {providers?.google ? (
        <p className="my-5 flex items-center gap-3 text-center text-[0.68rem] font-bold uppercase tracking-[0.14em] text-[var(--muted)]">
          <span className="h-px flex-1 bg-[var(--line)]" aria-hidden />
          or email
          <span className="h-px flex-1 bg-[var(--line)]" aria-hidden />
        </p>
      ) : (
        <div className="mt-6" />
      )}

      {step === "email" ? (
        <form onSubmit={onRequestOtp} className="space-y-4">
          <Field label={t(locale, "email")}>
            <TextInput
              type="email"
              required
              autoComplete="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="you@email.com"
            />
          </Field>
          <p className="text-xs leading-relaxed text-[var(--muted)]">
            You must be 18 or older. Hangouts stay platonic — gym, study, café —
            not dating-for-hire.{" "}
            <a href="/legal/terms" className="underline hover:text-[var(--accent)]">
              Read the terms
            </a>
            .
          </p>
          <Button type="submit" disabled={busy} className="w-full">
            {busy ? t(locale, "sending") : t(locale, "sendCode")}
          </Button>
        </form>
      ) : (
        <form onSubmit={onVerify} className="space-y-4">
          {message ? (
            <p className="text-sm text-[var(--muted)]">{message}</p>
          ) : null}
          <Field label={t(locale, "code")}>
            <TextInput
              inputMode="numeric"
              pattern="[0-9]{6}"
              required
              autoComplete="one-time-code"
              value={code}
              onChange={(e) => setCode(e.target.value)}
              placeholder="123456"
            />
          </Field>
          <Field label={t(locale, "captcha")} hint={t(locale, "captchaHint")}>
            <TextInput
              value={captchaStub}
              onChange={(e) => setCaptchaStub(e.target.value)}
              placeholder="pass"
            />
          </Field>
          <Button type="submit" disabled={busy} className="w-full">
            {busy ? t(locale, "checking") : t(locale, "verify")}
          </Button>
          <Button
            type="button"
            variant="ghost"
            className="w-full"
            onClick={() => setStep("email")}
          >
            {t(locale, "differentEmail")}
          </Button>
        </form>
      )}

      {error ? (
        <p className="mt-4 text-sm text-[var(--danger)]" role="alert">
          {error}
        </p>
      ) : null}
    </div>
  );
}
