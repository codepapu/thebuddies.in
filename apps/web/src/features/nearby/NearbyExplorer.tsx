"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import type { NearbyPin } from "@/features/nearby/NearbyMap";
import { NearbyMapDynamic } from "@/features/nearby/NearbyMapDynamic";
import { PageIntro } from "@/components/site/PageIntro";
import { Button, ButtonLink } from "@/components/ui/Button";
import { controlClass } from "@/components/ui/Field";
import { Notice } from "@/components/ui/Notice";
import { createNearbyWatch, fetchNearby } from "@/lib/api";
import { getAccessToken } from "@/lib/auth";

const DEFAULT: [number, number] = [12.9784, 77.6408];

export function NearbyExplorer() {
  const router = useRouter();
  const [pins, setPins] = useState<NearbyPin[]>([]);
  const [radiusKm, setRadiusKm] = useState(5);
  const [emptyCopy, setEmptyCopy] = useState<string | null>(null);
  const [upgrade, setUpgrade] = useState<string | null>(null);
  const [activity, setActivity] = useState("");
  const [nearMeNow, setNearMeNow] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [watchMsg, setWatchMsg] = useState<string | null>(null);
  const [center, setCenter] = useState<[number, number]>(DEFAULT);

  async function load(lat: number, lng: number, radius?: number) {
    const token = getAccessToken();
    if (!token) {
      router.replace("/login");
      return;
    }
    setError(null);
    try {
      const res = await fetchNearby(token, {
        lat,
        lng,
        activity: activity || undefined,
        nearMeNow,
        radiusKm: radius,
      });
      setRadiusKm(res.radiusKm);
      setPins(res.pins);
      setEmptyCopy(res.empty ? res.emptyCopy || "No companions nearby" : null);
      setUpgrade(res.suggestUpgrade || null);
      setCenter([lat, lng]);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed");
    }
  }

  useEffect(() => {
    void load(DEFAULT[0], DEFAULT[1]);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  return (
    <div className="mx-auto max-w-[var(--max)] space-y-6 px-[var(--gutter)] py-10 md:py-14">
      <PageIntro
        title="Nearby"
        lede="Approximate areas only — never a home pin. Radius follows your plan (about 5 to 25 km)."
      >
        <ButtonLink href="/companions" variant="secondary" compact>
          List browse
        </ButtonLink>
      </PageIntro>
      <div className="flex flex-wrap items-center gap-3 text-sm">
        <input
          value={activity}
          onChange={(e) => setActivity(e.target.value.toUpperCase())}
          placeholder="Activity e.g. GYM"
          className={`${controlClass} max-w-[12rem] py-2.5`}
        />
        <label className="flex items-center gap-2 rounded-[var(--radius)] border border-[var(--line)] bg-[var(--panel-solid)] px-3 py-2.5">
          <input
            type="checkbox"
            checked={nearMeNow}
            onChange={(e) => setNearMeNow(e.target.checked)}
          />
          Near me now
        </label>
        <Button type="button" compact onClick={() => void load(center[0], center[1])}>
          Search
        </Button>
        <Button
          type="button"
          variant="secondary"
          compact
          onClick={async () => {
            const token = getAccessToken();
            if (!token) {
              router.replace("/login");
              return;
            }
            setWatchMsg(null);
            try {
              await createNearbyWatch(token, {
                lat: center[0],
                lng: center[1],
                activity: activity || undefined,
              });
              setWatchMsg(
                "Watch saved — email / Telegram / in-app when someone is available nearby (no SMS).",
              );
            } catch (err) {
              setError(err instanceof Error ? err.message : "Watch failed");
            }
          }}
        >
          Notify when available
        </Button>
        {emptyCopy && upgrade ? (
          <Button
            type="button"
            variant="secondary"
            compact
            onClick={() =>
              void load(
                center[0],
                center[1],
                radiusKm === 5 ? 10 : radiusKm === 10 ? 15 : 25,
              )
            }
          >
            Expand radius / consider {upgrade}
          </Button>
        ) : null}
      </div>
      {error ? <Notice>{error}</Notice> : null}
      {watchMsg ? <p className="text-sm text-[var(--muted)]">{watchMsg}</p> : null}
      {emptyCopy ? <p className="text-sm text-[var(--muted)]">{emptyCopy}</p> : null}
      <div className="map-shell overflow-hidden">
        <NearbyMapDynamic
          center={center}
          radiusKm={radiusKm}
          pins={pins}
          seekerPin={center}
        />
      </div>
      <ul className="space-y-2 text-sm">
        {pins.map((p) => (
          <li key={p.id}>
            <Link href={`/c/${p.id}`} className="font-medium underline underline-offset-2">
              {p.displayName}
            </Link>
            {p.distanceKm != null ? ` · ${p.distanceKm} km` : ""} · {p.activities}
          </li>
        ))}
      </ul>
    </div>
  );
}
