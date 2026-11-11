import { LegalDoc } from "@/features/legal/LegalDoc";

export default function PrivacyPage() {
  return (
    <LegalDoc title="Privacy Policy">
      <p>
        We keep only what we need to run The Buddies safely — under India’s DPDP
        ideas of purpose, consent, and your right to see or delete your data.
      </p>
      <h2>What we hold</h2>
      <p>
        Your email (or Google / Telegram sign-in), profile details, age
        confirmation, photos you upload, booking history, a rough area for
        Nearby (never your exact home pin on a public map), and a light device
        hint if we need to spot ban-dodging.
      </p>
      <h2>Why, and for how long</h2>
      <p>
        Unfinished, unverified profiles go away within about a day. Verified
        accounts stay until you ask us to delete them. We may keep stripped-down
        safety signals after deletion so fraud doesn’t just come back.
      </p>
      <h2>Your controls</h2>
      <p>
        Download what we have on you from Trust → Export, or call{" "}
        <strong>/api/v1/trust/me/export</strong>. Delete from the same place —
        we wipe personal details and sign you out everywhere.
      </p>
      <h2>Who else sees data</h2>
      <p>
        We don’t sell profiles. Tools that send email, store files, or run
        calls only get what they need to work. We don’t use SMS one-time codes.
      </p>
      <h2>Talk to us</h2>
      <p>
        Privacy or grievance questions: grievance@thebuddies.in
      </p>
    </LegalDoc>
  );
}
