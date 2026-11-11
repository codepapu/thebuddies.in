# J13 — Dispute freezes escrow → admin outcome

**Personas:** Seeker + companion from a completed/paid booking; admin.  
**Exit:** Dispute opens → credits + escrow frozen → peer window → admin FULL/PARTIAL/NONE → refund stub / release.

## Story

1. After paid session (or coin hold), opener files dispute with reason.  
2. Other party notified; escrow status FROZEN if INR hold exists.  
3. Peer agree → unfreeze/release path.  
4. Peer escalate → admin queue.  
5. Admin PARTIAL → seeker credit + stub Razorpay refund log; companion share adjusted.  
6. Confirm no silent payout while frozen.

## Checklist

| Step | Expected | Pass | Notes |
|------|----------|------|-------|
| 1 Open dispute | PEER; frozen | [ ] | |
| 2 Other notify | DISPUTE | [ ] | |
| 3 Escrow frozen | FROZEN | [ ] | |
| 4 Peer agree | RESOLVED | [ ] | |
| 5 Admin PARTIAL | Refund stub + notify | [ ] | |
| 6 Dual checkout while frozen | Blocked | [ ] | |

**Sign-off:** ________ · Date: ________ · Build: ________
