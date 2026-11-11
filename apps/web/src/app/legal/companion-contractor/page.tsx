import { LegalDoc } from "@/features/legal/LegalDoc";

export default function CompanionContractorPage() {
  return (
    <LegalDoc title="Companion terms">
      <p>
        If you earn on The Buddies, you’re an independent companion — not our
        employee. You choose when you’re free, which modes you offer, and your
        rate inside the published S-bands.
      </p>
      <h2>Getting paid</h2>
      <p>
        Platform fee is drafted around 18%. Public UPI and KYC payouts come in a
        later phase, after the company entity exists. Until then we track what
        you’ve earned in the ledger so nothing is lost when payouts open.
      </p>
      <h2>How you show up</h2>
      <p>
        Finish the training quiz and background declaration. Keep things
        platonic. Don’t ask people to pay you outside the app. A few low ratings
        in a row may trigger a short tip from us — reply faster, confirm the
        pin, stay public.
      </p>
      <h2>Responsibility</h2>
      <p>
        We’re a marketplace, not your boss, and we don’t cover venue accidents.
        A panic button / insurance partner is on the roadmap for a later
        version — not this one.
      </p>
    </LegalDoc>
  );
}
