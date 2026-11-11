import { NearbyMapDynamic } from "@/features/nearby/NearbyMapDynamic";
import { fetchApiHealth } from "@/lib/api";

export default async function HomePage() {
  const health = await fetchApiHealth();

  return (
    <main>
      <section className="hero-atmosphere relative min-h-[100svh] overflow-hidden px-6 pb-16 pt-10 md:px-12">
        <div className="mx-auto flex min-h-[calc(100svh-6rem)] max-w-6xl flex-col justify-end gap-8 md:justify-center">
          <p className="font-[family-name:var(--font-display)] text-5xl font-semibold tracking-tight text-[var(--foreground)] md:text-7xl lg:text-8xl">
            The Buddies
          </p>
          <h1 className="max-w-2xl text-2xl font-medium leading-snug text-[var(--foreground)] md:text-3xl">
            Platonic company for gym, dinner, and real-world hangouts.
          </h1>
          <p className="max-w-xl text-base leading-relaxed text-[var(--muted)] md:text-lg">
            18+ India marketplace — verified profiles, public meetups, chat and
            calls. No romance-for-hire.
          </p>
          <div className="flex flex-wrap items-center gap-4 pt-2">
            <a
              href="/login"
              className="inline-flex items-center justify-center bg-[var(--accent)] px-6 py-3 text-sm font-semibold text-[#1a1208] transition hover:brightness-110"
            >
              Log in with email
            </a>
            <a
              href="/companions"
              className="inline-flex items-center justify-center border border-[var(--line)] px-6 py-3 text-sm font-semibold transition hover:border-[var(--accent)]"
            >
              Browse companions
            </a>
            <a
              href="/nearby"
              className="inline-flex items-center justify-center border border-[var(--line)] px-6 py-3 text-sm font-semibold transition hover:border-[var(--accent)]"
            >
              Nearby
            </a>
            <a
              href="/billing"
              className="inline-flex items-center justify-center border border-[var(--line)] px-6 py-3 text-sm font-semibold transition hover:border-[var(--accent)]"
            >
              Plans & coins
            </a>
            <a
              href="/money"
              className="inline-flex items-center justify-center border border-[var(--line)] px-6 py-3 text-sm font-semibold transition hover:border-[var(--accent)]"
            >
              Money & KYC
            </a>
            <span className="text-sm text-[var(--muted)]">
              API:{" "}
              {health
                ? `${health.status} · ${health.service}`
                : "offline (start apps/api)"}
            </span>
          </div>
          <p className="flex flex-wrap gap-x-4 gap-y-1 text-sm text-[var(--muted)]">
            <a href="/help" className="hover:text-[var(--accent)]">
              Help
            </a>
            <a href="/legal/terms" className="hover:text-[var(--accent)]">
              Terms
            </a>
            <a href="/legal/privacy" className="hover:text-[var(--accent)]">
              Privacy
            </a>
            <a href="/legal/community" className="hover:text-[var(--accent)]">
              Community
            </a>
            <a href="/status" className="hover:text-[var(--accent)]">
              Status
            </a>
          </p>
        </div>
      </section>

      <section id="nearby" className="px-6 py-16 md:px-12">
        <div className="mx-auto max-w-6xl">
          <h2 className="font-[family-name:var(--font-display)] text-3xl font-semibold md:text-4xl">
            Nearby
          </h2>
          <p className="mt-3 max-w-2xl text-[var(--muted)]">
            OpenStreetMap + Leaflet — approximate meetup pins only. Google Maps
            stays out of v1.
          </p>
          <div className="map-shell mt-8 overflow-hidden">
            <NearbyMapDynamic />
          </div>
        </div>
      </section>
    </main>
  );
}
