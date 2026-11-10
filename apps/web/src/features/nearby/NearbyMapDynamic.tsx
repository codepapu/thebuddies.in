"use client";

import dynamic from "next/dynamic";

export const NearbyMapDynamic = dynamic(
  () => import("./NearbyMap").then((m) => m.NearbyMap),
  {
    ssr: false,
    loading: () => (
      <div className="flex h-[min(62vh,560px)] items-center justify-center text-sm text-[var(--muted)]">
        Loading map…
      </div>
    ),
  }
);
