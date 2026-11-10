import { MePanel } from "@/features/profile/MePanel";

export default function MePage() {
  return (
    <main className="hero-atmosphere min-h-[100svh] px-6 py-16 md:px-12">
      <div className="mx-auto max-w-6xl">
        <p className="mb-10 font-[family-name:var(--font-display)] text-2xl font-semibold">
          The Buddies
        </p>
        <MePanel />
      </div>
    </main>
  );
}
