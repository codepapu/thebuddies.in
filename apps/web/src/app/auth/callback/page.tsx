"use client";

import { Suspense, useEffect } from "react";
import Image from "next/image";
import { useRouter, useSearchParams } from "next/navigation";
import { SiteShell } from "@/components/site/SiteShell";
import { saveAccessToken } from "@/lib/auth";

function CallbackInner() {
  const params = useSearchParams();
  const router = useRouter();

  useEffect(() => {
    const token = params.get("accessToken");
    if (token) {
      saveAccessToken(token);
      router.replace("/me");
    } else {
      router.replace("/login");
    }
  }, [params, router]);

  return <p className="mt-4 text-sm text-[var(--muted)]">Signing you in…</p>;
}

export default function AuthCallbackPage() {
  return (
    <SiteShell>
      <main className="auth-atmosphere px-[var(--gutter)] py-24">
        <div className="mx-auto max-w-sm text-center">
          <Image
            src="/images/mark.jpg"
            alt=""
            width={1024}
            height={1024}
            className="mx-auto h-16 w-16 rounded-[0.7rem] object-cover shadow-sm ring-1 ring-[var(--line)]"
          />
          <h1 className="mt-6 font-[family-name:var(--font-display)] text-3xl font-semibold tracking-tight">
            One moment
          </h1>
          <Suspense fallback={<p className="mt-4 text-sm text-[var(--muted)]">Loading…</p>}>
            <CallbackInner />
          </Suspense>
        </div>
      </main>
    </SiteShell>
  );
}
