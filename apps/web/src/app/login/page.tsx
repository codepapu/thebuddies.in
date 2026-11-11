import { LoginForm } from "@/features/auth/LoginForm";
import { SiteShell } from "@/components/site/SiteShell";
import { ActivityStill } from "@/components/media/stills";
import Link from "next/link";

export default function LoginPage() {
  return (
    <SiteShell>
      <main className="auth-atmosphere px-[var(--gutter)] py-12 md:py-20">
        <div className="mx-auto grid max-w-5xl items-center gap-10 lg:grid-cols-[1fr_1.05fr] lg:gap-14">
          <div className="max-w-md">
            <p className="kicker">Sign in</p>
            <p className="mt-3 font-[family-name:var(--font-display)] text-4xl font-semibold tracking-tight md:text-5xl">
              The Buddies
            </p>
            <p className="mt-4 text-sm leading-relaxed text-[var(--muted)] md:text-base">
              Email OTP, Google, or Telegram — no SMS. You must be 18+. Hangouts
              stay platonic: gym, café, study, walks in public places.
            </p>
            <figure className="mt-8 hidden overflow-hidden rounded-[var(--radius-lg)] ring-1 ring-[var(--line)] sm:block">
              <ActivityStill
                still="cafe"
                className="aspect-[16/10] w-full object-cover"
              />
            </figure>
            <p className="mt-6 text-sm text-[var(--muted)]">
              Companions, Nearby, and bookings open after you log in.{" "}
              <Link
                href="/help"
                className="font-medium text-[var(--foreground)] underline underline-offset-4"
              >
                Read Help first
              </Link>
              .
            </p>
          </div>
          <div className="auth-panel">
            <LoginForm />
          </div>
        </div>
      </main>
    </SiteShell>
  );
}
