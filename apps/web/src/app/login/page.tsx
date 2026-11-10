import { LoginForm } from "@/features/auth/LoginForm";

export default function LoginPage() {
  return (
    <main className="hero-atmosphere min-h-[100svh] px-6 py-16 md:px-12">
      <div className="mx-auto max-w-6xl">
        <p className="mb-10 font-[family-name:var(--font-display)] text-2xl font-semibold">
          The Buddies
        </p>
        <LoginForm />
      </div>
    </main>
  );
}
