"use client";

import dynamic from "next/dynamic";
import type { NearbyPin } from "@/features/nearby/NearbyMap";

const NearbyMap = dynamic(
  () => import("@/features/nearby/NearbyMap").then((m) => m.NearbyMap),
  {
    ssr: false,
    loading: () => (
      <div className="flex h-[min(62vh,560px)] items-center justify-center text-sm text-[var(--muted)]">
        Loading map…
      </div>
    ),
  },
);

export function NearbyMapDynamic(props: {
  center?: [number, number];
  radiusKm?: number;
  pins?: NearbyPin[];
  seekerPin?: [number, number] | null;
}) {
  return <NearbyMap {...props} />;
}
