"use client";

import { useEffect, useState } from "react";

/** Graceful offline notice for booking / trust actions. */
export function OfflineBanner() {
  const [offline, setOffline] = useState(false);

  useEffect(() => {
    const sync = () => setOffline(!navigator.onLine);
    sync();
    window.addEventListener("online", sync);
    window.addEventListener("offline", sync);
    return () => {
      window.removeEventListener("online", sync);
      window.removeEventListener("offline", sync);
    };
  }, []);

  if (!offline) return null;
  return (
    <p
      role="status"
      className="border border-amber-400/40 bg-amber-950/40 px-3 py-2 text-sm text-amber-100"
    >
      You’re offline right now. Booking buttons won’t work until you’re back online.
    </p>
  );
}
