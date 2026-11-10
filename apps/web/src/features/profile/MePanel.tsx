"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import {
  declareBackground,
  fetchMe,
  MeProfile,
  passTrainingQuiz,
  revokeAllSessions,
  saveVibe,
  submitVerification,
  updateProfile,
  uploadMedia,
} from "@/lib/api";
import { clearAccessToken, getAccessToken } from "@/lib/auth";
import { Locale, t } from "@/lib/i18n";

export function MePanel() {
  const router = useRouter();
  const [locale, setLocale] = useState<Locale>("en");
  const [me, setMe] = useState<MeProfile | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const [form, setForm] = useState({
    displayName: "",
    dateOfBirth: "",
    bio: "",
    genderSelf: "",
    city: "",
    serviceLocalities: "",
    activities: "GYM",
    skillsTags: "",
    modesOffered: "CHAT",
    seekerEnabled: true,
    companionEnabled: false,
    ghostMode: false,
    displayNamePrivacy: true,
    preferWomenCompanions: false,
    photoVisibility: "PUBLIC",
    portfolioUrl: "",
    termsAccepted: true,
    consentVibe: true,
  });

  useEffect(() => {
    const token = getAccessToken();
    if (!token) {
      router.replace("/login");
      return;
    }
    fetchMe(token)
      .then((data) => {
        setMe(data);
        setForm((f) => ({
          ...f,
          displayName: data.displayName || "",
          dateOfBirth: data.dateOfBirth || "",
          bio: data.bio || "",
          genderSelf: data.genderSelf || "",
          city: data.city || "",
          serviceLocalities: data.serviceLocalities || "",
          activities: data.activities || "GYM",
          skillsTags: data.skillsTags || "",
          modesOffered: data.modesOffered || "CHAT",
          seekerEnabled: data.seekerEnabled,
          companionEnabled: data.companionEnabled,
          ghostMode: data.ghostMode,
          displayNamePrivacy: data.displayNamePrivacy,
          preferWomenCompanions: data.preferWomenCompanions,
          photoVisibility: data.photoVisibility || "PUBLIC",
          portfolioUrl: data.portfolioUrl || "",
        }));
      })
      .catch(() => {
        clearAccessToken();
        router.replace("/login");
      });
  }, [router]);

  async function withToken(fn: (token: string) => Promise<MeProfile>) {
    const token = getAccessToken();
    if (!token) return;
    setBusy(true);
    setError(null);
    try {
      const data = await fn(token);
      setMe(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed");
    } finally {
      setBusy(false);
    }
  }

  async function onSave(e: React.FormEvent) {
    e.preventDefault();
    await withToken((token) =>
      updateProfile(token, {
        ...form,
        dateOfBirth: form.dateOfBirth || undefined,
      }),
    );
  }

  if (!me) {
    return <p className="text-[var(--muted)]">{t(locale, "loading")}</p>;
  }

  return (
    <div className="mx-auto max-w-2xl space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="font-[family-name:var(--font-display)] text-4xl font-semibold">
          {t(locale, "profileTitle")}
        </h1>
        <div className="flex gap-2 text-xs">
          <button type="button" onClick={() => setLocale("en")}>
            EN
          </button>
          <button type="button" onClick={() => setLocale("hi")}>
            हिन्दी
          </button>
          {me.role === "ADMIN" ? (
            <Link href="/admin" className="underline">
              Admin
            </Link>
          ) : null}
        </div>
      </div>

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
          <dt className="inline font-medium text-[var(--foreground)]">
            {t(locale, "completeness")}:{" "}
          </dt>
          <dd className="inline">{me.completenessPercent}%</dd>
        </div>
        {me.deleteAfter ? (
          <div className="rounded border border-[var(--accent)]/40 px-3 py-2 text-[var(--accent)]">
            {t(locale, "verifyBy")} {me.hoursUntilDelete} {t(locale, "hoursLeft")} —{" "}
            {t(locale, "orDeleted")}
          </div>
        ) : null}
        {me.rejectReason ? (
          <div className="text-red-300">
            {t(locale, "rejectReason")}: {me.rejectReason}
          </div>
        ) : null}
      </dl>

      <p className="text-sm text-[var(--muted)]">{t(locale, "personalize")}</p>

      <form onSubmit={onSave} className="space-y-3">
        {(
          [
            ["displayName", "Display name"],
            ["dateOfBirth", "Date of birth (YYYY-MM-DD)"],
            ["bio", "Bio"],
            ["genderSelf", "Gender (optional self-describe)"],
            ["city", "City"],
            ["serviceLocalities", "Service localities (not home)"],
            ["activities", "Activities (GYM,STUDY,…)"],
            ["skillsTags", "Skills tags"],
            ["modesOffered", "Modes (CHAT|VOICE|VIDEO|ALL)"],
            ["photoVisibility", "Photo visibility"],
            ["portfolioUrl", "Portfolio URL"],
          ] as const
        ).map(([key, label]) => (
          <label key={key} className="block text-sm">
            {label}
            <input
              value={form[key]}
              onChange={(e) => setForm({ ...form, [key]: e.target.value })}
              className="mt-2 w-full border border-[var(--line)] bg-transparent px-3 py-3 outline-none focus:border-[var(--accent)]"
            />
          </label>
        ))}
        <label className="flex items-center gap-2 text-sm">
          <input
            type="checkbox"
            checked={form.seekerEnabled}
            onChange={(e) => setForm({ ...form, seekerEnabled: e.target.checked })}
          />
          Seeker role
        </label>
        <label className="flex items-center gap-2 text-sm">
          <input
            type="checkbox"
            checked={form.companionEnabled}
            onChange={(e) =>
              setForm({ ...form, companionEnabled: e.target.checked })
            }
          />
          Companion role
        </label>
        <label className="flex items-center gap-2 text-sm">
          <input
            type="checkbox"
            checked={form.ghostMode}
            onChange={(e) => setForm({ ...form, ghostMode: e.target.checked })}
          />
          Ghost mode
        </label>
        <label className="flex items-center gap-2 text-sm">
          <input
            type="checkbox"
            checked={form.displayNamePrivacy}
            onChange={(e) =>
              setForm({ ...form, displayNamePrivacy: e.target.checked })
            }
          />
          Privacy display name (first + last initial)
        </label>
        <label className="flex items-center gap-2 text-sm">
          <input
            type="checkbox"
            checked={form.preferWomenCompanions}
            onChange={(e) =>
              setForm({ ...form, preferWomenCompanions: e.target.checked })
            }
          />
          Prefer women companions (seeker comfort — does not block male earners)
        </label>
        <label className="flex items-center gap-2 text-sm">
          <input
            type="checkbox"
            checked={form.termsAccepted}
            onChange={(e) =>
              setForm({ ...form, termsAccepted: e.target.checked })
            }
          />
          Accept terms {me.termsVersionAccepted || "(current)"}
        </label>
        <button
          type="submit"
          disabled={busy}
          className="bg-[var(--accent)] px-4 py-3 text-sm font-semibold text-[#1a1208]"
        >
          {t(locale, "save")}
        </button>
      </form>

      <div className="space-y-2">
        <label className="block text-sm">
          Avatar / photo
          <input
            type="file"
            accept="image/*"
            className="mt-2 block w-full text-sm"
            onChange={(e) => {
              const file = e.target.files?.[0];
              if (!file) return;
              void withToken((token) => uploadMedia(token, "avatar", file));
            }}
          />
        </label>
        <label className="block text-sm">
          ID document (private)
          <input
            type="file"
            accept="image/*,application/pdf"
            className="mt-2 block w-full text-sm"
            onChange={(e) => {
              const file = e.target.files?.[0];
              if (!file) return;
              void withToken((token) => uploadMedia(token, "id", file));
            }}
          />
        </label>
        <label className="block text-sm">
          Liveness selfie
          <input
            type="file"
            accept="image/*"
            className="mt-2 block w-full text-sm"
            onChange={(e) => {
              const file = e.target.files?.[0];
              if (!file) return;
              void withToken((token) => uploadMedia(token, "liveness", file));
            }}
          />
        </label>
        <label className="block text-sm">
          Intro voice/video note
          <input
            type="file"
            accept="audio/*,video/*"
            className="mt-2 block w-full text-sm"
            onChange={(e) => {
              const file = e.target.files?.[0];
              if (!file) return;
              void withToken((token) => uploadMedia(token, "intro", file));
            }}
          />
        </label>
        <p className="text-xs text-[var(--muted)]">
          ID key: {me.idDocumentKey || "—"} · Avatar: {me.avatarKey || "—"}
        </p>
      </div>

      <div className="flex flex-wrap gap-2">
        <button
          type="button"
          disabled={busy}
          className="border border-[var(--line)] px-3 py-2 text-sm"
          onClick={() => void withToken(passTrainingQuiz)}
        >
          {t(locale, "trainingQuiz")}
        </button>
        <button
          type="button"
          disabled={busy}
          className="border border-[var(--line)] px-3 py-2 text-sm"
          onClick={() => void withToken(declareBackground)}
        >
          {t(locale, "backgroundDecl")}
        </button>
        <button
          type="button"
          disabled={busy}
          className="border border-[var(--line)] px-3 py-2 text-sm"
          onClick={() =>
            void withToken((token) =>
              saveVibe(token, JSON.stringify({ energy: "balanced" }), {}),
            )
          }
        >
          Soft vibe onboarding (save)
        </button>
      </div>

      {me.status === "DRAFT" || me.status === "REJECTED" ? (
        <button
          type="button"
          disabled={busy}
          onClick={() => void withToken(submitVerification)}
          className="border border-[var(--line)] px-4 py-3 text-sm"
        >
          {t(locale, "submitVerify")}
        </button>
      ) : null}

      {error ? <p className="text-sm text-red-300">{error}</p> : null}

      <div className="flex flex-wrap gap-4">
        <button
          type="button"
          className="text-sm text-[var(--muted)] underline"
          onClick={() => {
            clearAccessToken();
            router.push("/login");
          }}
        >
          {t(locale, "logout")}
        </button>
        <button
          type="button"
          className="text-sm text-[var(--muted)] underline"
          onClick={() => {
            const token = getAccessToken();
            if (!token) return;
            void revokeAllSessions(token).then(() => {
              clearAccessToken();
              router.push("/login");
            });
          }}
        >
          {t(locale, "logoutAll")}
        </button>
      </div>
    </div>
  );
}
