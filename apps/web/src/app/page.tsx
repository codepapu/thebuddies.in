import { NearbyMapDynamic } from "@/features/nearby/NearbyMapDynamic";
import { ACTIVITIES, ActivityStill, STILLS } from "@/components/media/stills";
import { SiteShell } from "@/components/site/SiteShell";
import { ButtonLink } from "@/components/ui/Button";
import { fetchApiHealth } from "@/lib/api";
import Image from "next/image";
import Link from "next/link";

const rhythm = [
  "col-span-12 md:col-span-7",
  "col-span-8 md:col-span-4 md:col-start-9 md:mt-24",
  "col-span-7 md:col-span-5",
  "col-span-12 md:col-span-6 md:col-start-7",
] as const;

const steps = [
  {
    n: "01",
    title: "Verify once",
    body: "Email sign-in, then finish your profile. Unverified accounts don’t stay.",
  },
  {
    n: "02",
    title: "Pick a plan",
    body: "Gym, café, study, walk — platonic activities only, chosen before you book.",
  },
  {
    n: "03",
    title: "Meet in public",
    body: "Nearby shows approximate areas. Chat in-app, meet somewhere open.",
  },
] as const;

export default async function HomePage() {
  const health = await fetchApiHealth();

  return (
    <SiteShell hero>
      <main>
        <section className="relative overflow-hidden lg:min-h-[calc(100svh-4.5rem)]">
          <div className="site-frame grid items-stretch gap-10 pb-14 pt-6 md:pb-20 md:pt-10 lg:grid-cols-2 lg:gap-12 lg:pb-16">
            <div className="flex flex-col justify-end lg:min-h-[min(70vh,40rem)]">
              <p className="motion-rise kicker">India · 18+ · Platonic</p>
              <p className="motion-rise-delay mt-4 font-[family-name:var(--font-display)] text-5xl font-semibold tracking-tight md:text-7xl lg:text-[4.75rem] lg:leading-[0.95]">
                The Buddies
              </p>
              <h1 className="motion-rise-delay mt-6 max-w-md text-xl font-medium leading-snug text-[var(--foreground)] md:text-2xl">
                Find a verified gym or café buddy near you.
              </h1>
              <p className="motion-rise-delay-2 mt-4 max-w-sm text-sm leading-relaxed text-[var(--muted)]">
                Public meetups only. No dating-for-hire. All genders earn the same
                when they companion.
              </p>
              <div className="motion-rise-delay-2 mt-9 flex flex-wrap items-center gap-3">
                <ButtonLink href="/login">Get started</ButtonLink>
                <ButtonLink href="/login" variant="secondary">
                  Browse after you log in
                </ButtonLink>
              </div>
            </div>

            <figure className="motion-fade relative min-h-[22rem] overflow-hidden rounded-[var(--radius-xl)] shadow-[var(--shadow-soft)] ring-1 ring-[var(--line)] md:min-h-[28rem] lg:min-h-full">
              <Image
                src={STILLS.hangout.src}
                alt={STILLS.hangout.alt}
                fill
                priority
                sizes="(min-width: 1024px) 42vw, 100vw"
                className="object-cover"
              />
              <div
                aria-hidden
                className="pointer-events-none absolute inset-0 bg-gradient-to-t from-[rgba(15,28,22,0.5)] via-transparent to-transparent"
              />
              <figcaption className="absolute bottom-0 left-0 right-0 p-5 text-sm text-white/90 md:p-6">
                Verified hangouts · Approximate areas on the map
              </figcaption>
            </figure>
          </div>
        </section>

        <section className="border-y border-[var(--line)] bg-[var(--panel-solid)]/70">
          <div className="site-frame grid gap-8 py-10 md:grid-cols-3 md:gap-6 md:py-12">
            {steps.map((step) => (
              <div key={step.n} className="md:pr-4">
                <p className="font-mono text-xs font-semibold tracking-widest text-[var(--accent)]">
                  {step.n}
                </p>
                <h2 className="mt-3 font-[family-name:var(--font-display)] text-2xl font-semibold tracking-tight">
                  {step.title}
                </h2>
                <p className="mt-2 text-sm leading-relaxed text-[var(--muted)]">
                  {step.body}
                </p>
              </div>
            ))}
          </div>
        </section>

        <section className="px-[var(--gutter)] py-16 md:py-24">
          <div className="mx-auto max-w-[var(--max)]">
            <div className="section-rule flex items-baseline justify-between gap-4 pb-4">
              <h2 className="font-[family-name:var(--font-display)] text-4xl font-semibold tracking-tight md:text-5xl">
                Plans
              </h2>
              <p className="text-sm text-[var(--muted)]">{ACTIVITIES.length} activities</p>
            </div>
            <ul className="mt-12 grid grid-cols-12 items-start gap-x-4 gap-y-12 md:gap-x-8">
              {ACTIVITIES.map((item, index) => (
                <li key={item.code} className={rhythm[index]}>
                  <div className="block">
                    <ActivityStill
                      still={item.still}
                      className={
                        item.still === "walk"
                          ? "aspect-[3/4] w-full rounded-[var(--radius-lg)] object-cover"
                          : "aspect-[4/3] w-full rounded-[var(--radius-lg)] object-cover"
                      }
                    />
                    <p className="mt-3 font-[family-name:var(--font-display)] text-2xl font-semibold tracking-tight md:text-3xl">
                      {item.label}
                    </p>
                    <p className="mt-1 text-sm text-[var(--muted)]">{item.blurb}</p>
                  </div>
                </li>
              ))}
            </ul>
            <p className="mt-10 max-w-md text-sm text-[var(--muted)]">
              Log in to browse verified companions for these activities.{" "}
              <Link
                href="/login"
                className="font-medium text-[var(--foreground)] underline underline-offset-4"
              >
                Get started
              </Link>
            </p>
          </div>
        </section>

        <section className="border-t border-[var(--line)] bg-[color-mix(in_srgb,var(--wash)_45%,white)] px-[var(--gutter)] py-16 md:py-20">
          <div className="mx-auto max-w-[var(--max)]">
            <div className="section-rule flex items-baseline justify-between gap-4 pb-4">
              <h2 className="font-[family-name:var(--font-display)] text-4xl font-semibold tracking-tight">
                Nearby
              </h2>
              <p className="text-sm text-[var(--muted)]">
                API {health ? health.status : "offline"}
              </p>
            </div>
            <p className="mt-6 max-w-md text-sm leading-relaxed text-[var(--muted)]">
              Approximate areas on OpenStreetMap. Never a home pin. Full Nearby
              search opens after you log in.
            </p>
            <div className="map-shell mt-8 overflow-hidden">
              <NearbyMapDynamic />
            </div>
            <div className="mt-6">
              <ButtonLink href="/login" variant="secondary">
                Log in for Nearby
              </ButtonLink>
            </div>
          </div>
        </section>
      </main>
    </SiteShell>
  );
}
