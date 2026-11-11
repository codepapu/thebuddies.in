# J07 — Gold upgrade (seeker + companion)

**Personas:** Run F seeker + M companion (or reverse). Start Silver → change-plan **GOLD**.  
**Exit:** Radius **10 km**; bands **S1–S3**; upgrade immediate; coin wallet still closed-loop.

## Story

1. Verified Silver user opens Plans (`/billing`).  
2. Upgrade to Gold → `/billing/me` tier GOLD, radiusKm 10, instantBook false.  
3. Nearby returns wider set than Silver run (same pin).  
4. Companion on Gold can set dinner in S3 band.  
5. Downgrade to Silver → stays Gold until period end (`pendingTier` SILVER).

## Checklist

| Step | Expected | Seeker F | Seeker M | Comp F | Comp M |
|------|----------|----------|----------|--------|--------|
| 1 Upgrade GOLD | Immediate unlock | [ ] | [ ] | [ ] | [ ] |
| 2 radiusKm 10 | Entitlement | [ ] | [ ] | [ ] | [ ] |
| 3 S1–S3 book/set | Allowed | [ ] | [ ] | [ ] | [ ] |
| 4 Downgrade scheduled | pendingTier SILVER | [ ] | [ ] | [ ] | [ ] |
| 5 Notify plan updated | Notice fired | [ ] | [ ] | [ ] | [ ] |

**Sign-off:** ________ · Date: ________ · Build: ________
