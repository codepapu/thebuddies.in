"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import type { NearbyPin } from "@/features/nearby/NearbyMap";
import { NearbyMapDynamic } from "@/features/nearby/NearbyMapDynamic";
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
    <div className="mx-auto max-w-6xl space-y-6 px-6 py-10 md:px-12">
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="font-[family-name:var(--font-display)] text-4xl font-semibold">
            Nearby
          </h1>
          <p className="mt-2 text-[var(--muted)]">
            OSM + Leaflet · approx pins · Silver 5 / Gold 10 / Platinum 15 / Diamond 25 km
          </p>
        </div>
        <Link href="/companions" className="text-sm underline">
          List browse
        </Link>
      </div>
      <div className="flex flex-wrap gap-3 text-sm">
        <input
          value={activity}
          onChange={(e) => setActivity(e.target.value.toUpperCase())}
          placeholder="Activity e.g. GYM"
          className="border border-[var(--line)] bg-transparent px-3 py-2"
        />
        <label className="flex items-center gap-2">
          <input
            type="checkbox"
            checked={nearMeNow}
            onChange={(e) => setNearMeNow(e.target.checked)}
          />
          Near me now
        </label>
        <button
          type="button"
          className="bg-[var(--accent)] px-4 py-2 font-semibold text-[#1a1208]"
          onClick={() => void load(center[0], center[1])}
        >
          Search
        </button>
        <button
          type="button"
          className="border border-[var(--line)] px-4 py-2"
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
        </button>
        {emptyCopy && upgrade ? (
          <button
            type="button"
            className="border px-4 py-2"
            onClick={() => void load(center[0], center[1], radiusKm === 5 ? 10 : radiusKm === 10 ? 15 : 25)}
          >
            Expand radius / consider {upgrade}
          </button>
        ) : null}
      </div>
      {error ? <p className="text-sm text-red-300">{error}</p> : null}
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
            <Link href={`/c/${p.id}`} className="underline">
              {p.displayName}
            </Link>
            {p.distanceKm != null ? ` · ${p.distanceKm} km` : ""} · {p.activities}
          </li>
        ))}
      </ul>
    </div>
  );
}
