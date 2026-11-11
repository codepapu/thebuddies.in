# J12 — Offline meetup → stub pay → escrow → dual checkout → payout

**Personas:** Mixed genders; both verified; companion payout KYC done.  
**Tier:** any; paid offline needs strong KYC / ID path.  
**Exit:** Stub Razorpay capture → HELD escrow → both check out → RELEASED → payout balance; 72h path noted.

## Story

1. DigiLocker stub or ID uploaded → strong KYC / gate satisfied.  
2. Create **OFFLINE** public venue booking (lat/lng approx pin).  
3. Seeker `POST /payments/booking` + confirm stub → CAPTURED; escrow HELD.  
4. Earnings preview shows companion ₹ after 18% fee; whoPays EACH_OWN or SEEKER_TREATS.  
5. Check-in → share-trip optional (R7–R8) → SOS smoke optional (R9).  
6. Seeker check-out then companion check-out → dual release (or wait 72h job).  
7. Companion `/payouts/me` balance up; statement/tax CSV download.  
8. Live Razorpay / company entity still **blocked** without gates — confirm status API.

## Checklist

| Step | Expected | Pass | Notes |
|------|----------|------|-------|
| 1 Strong KYC / ID | Gate pass | [ ] | |
| 2 Offline book public venue | ACCEPTED path | [ ] | |
| 3 Stub pay + escrow HELD | CAPTURED/HELD | [ ] | |
| 4 Non-seeker pay | 403 | [ ] | |
| 5 Dual checkout release | RELEASED / PENDING_KYC | [ ] | |
| 6 Payout KYC required before cash out | Enforced | [ ] | |
| 7 Gender-equal release amount | Same fee % | [ ] | |
| 8 Live checkout without company entity | Blocked | [ ] | |

**Sign-off:** ________ · Date: ________ · Build: ________
