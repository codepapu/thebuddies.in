import { LegalDoc } from "@/features/legal/LegalDoc";

export default function CookiesPage() {
  return (
    <LegalDoc title="Cookies & local storage">
      <p>
        We use the basics so you stay signed in and the app remembers a few
        preferences. We are not running third-party ad trackers in this version.
      </p>
      <h2>On your device</h2>
      <p>
        Your access token lives in browser storage so API calls work. Locale,
        if you set one, stays local too. Maps load from OpenStreetMap through
        Leaflet — not Google Maps.
      </p>
      <h2>Numbers we look at</h2>
      <p>
        Admin-side stats (sign-up funnel, report rate, how long verifies take)
        are aggregated. We don’t target anyone by caste or religion.
      </p>
    </LegalDoc>
  );
}
