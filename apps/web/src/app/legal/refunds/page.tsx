import { LegalDoc } from "@/features/legal/LegalDoc";

export default function RefundsPage() {
  return (
    <LegalDoc title="Refunds & cancellations">
      <p>
        Coins live inside the app. Cash refunds over UPI aren’t live yet — that
        waits on company setup and payouts work. Until then we adjust credits
        inside The Buddies when a booking or dispute calls for it.
      </p>
      <h2>Cancelling</h2>
      <p>
        Cancel as early as you can. Skipping a meetup without notice can earn a
        strike. If you’re sick or something outside your control hits, write to
        support — we look at those case by case.
      </p>
      <h2>Disputes</h2>
      <p>
        Starting a dispute freezes the related credits. You get a short window
        to agree with the other person; after that we decide. Outcomes are full
        credit, partial, none, warning, or ban.
      </p>
      <h2>Subscriptions</h2>
      <p>
        Upgrades kick in right away. Downgrades wait until the end of your
        current period. If you cancel, you keep what you paid for until that
        period ends (unless a grace rule says otherwise).
      </p>
    </LegalDoc>
  );
}
