"use client";

import { useEffect } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { saveAccessToken } from "@/lib/auth";
import { Suspense } from "react";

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

  return <p className="text-[var(--muted)]">Signing you in…</p>;
}

export default function AuthCallbackPage() {
  return (
    <main className="hero-atmosphere min-h-[100svh] px-6 py-16">
      <Suspense fallback={<p>Loading…</p>}>
        <CallbackInner />
      </Suspense>
    </main>
  );
}
