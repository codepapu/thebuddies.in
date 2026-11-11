import { LegalDoc } from "@/features/legal/LegalDoc";

export default function RefundsPage() {
  return (
    <LegalDoc title="Refunds & cancellations">
      <p>
        Cancel windows below apply to bookings. Coins stay closed-loop inside
        the app. INR escrow refunds go through Razorpay once the company entity
        and lawyer/CA gates are open — until then we queue stub refunds and
        adjust credits when a dispute calls for it.
      </p>
      <h2>Cancel windows</h2>
      <ul>
        <li>Free cancel ≥ 12 hours before start.</li>
        <li>50% credit if you cancel 3–12 hours before.</li>
        <li>
          No refund under 3 hours, except safety emergencies decided by admin.
        </li>
      </ul>
      <h2>Escrow & disputes</h2>
      <p>
        Paid sessions hold INR in escrow until both people check out, or for 72
        hours with no dispute. Opening a dispute freezes payout. Admin outcomes
        are full, partial, or none — partial/full wire to Razorpay when live.
      </p>
      <h2>Subscriptions</h2>
      <p>
        Upgrades kick in right away. Downgrades wait until the end of your
        current period. If you cancel, you keep what you paid for until that
        period ends.
      </p>
    </LegalDoc>
  );
}
