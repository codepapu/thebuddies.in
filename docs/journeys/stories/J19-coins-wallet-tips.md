# J19 — Coins wallet, caps, referral, tips (coin + INR)

**Personas:** Seeker + companion; admin grant.  
**Exit:** Closed-loop coins proven; hold/release on booking; caps; referral; coin tip + INR tip; invoices list.

## Story

1. Admin grants coins → wallet balance + ledger entry; **not withdrawable**.  
2. Create booking → **hold** coins; cancel/decline → **release**.  
3. Set daily/weekly **coin caps** and **INR caps**; exceed → 429.  
4. Complete first referred booking → **referral** bonus both sides (if referredBy set).  
5. Coin tip stub (`/billing/me/tips`) + INR tip (`/payments/tips`) near-100% companion.  
6. List invoices after stub pay (J12); download text invoice.  
7. Earnings calculator — illustrative only, no income promise.  
8. Optional SMS status remains off; email path still works.

## Checklist

| Step | Expected | Pass | Notes |
|------|----------|------|-------|
| 1 Admin grant | Balance up | [ ] | |
| 2 Hold on book | Debit HOLD | [ ] | |
| 3 Release on cancel | Credit RELEASE | [ ] | |
| 4 Coin cap trip | 429 | [ ] | |
| 5 INR cap trip | 429 | [ ] | |
| 6 Referral bonus | Both credited | [ ] | |
| 7 Coin tip | Stub OK | [ ] | |
| 8 INR tip | Companion balance | [ ] | |
| 9 Invoice list/text | OK | [ ] | |
| 10 Wallet not cash | Copy + API flag | [ ] | |

**Sign-off:** ________ · Date: ________ · Build: ________
