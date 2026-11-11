# The Buddies — Postman flow index

Regenerate collection after API changes:

```bash
python3 postman/scripts/generate-thebuddies-collection.py
```

| Folder | Phase | Covers |
|--------|-------|--------|
| P01 — Auth | P01 | providers, email OTP request/verify, health |
| P01 — Profile | P01 | `/me` update, 18+ gate, media, vibe, quiz, submit, sessions |
| P01 — Admin verify | P01 | pending, verify, reject, extend-24h |
| P01 — Discovery | P01 | companions VERIFIED-only |
| P02 — Discovery | P02 | filters, detail, icebreakers, favorites |
| P02 — Booking | P02 | request / accept / start / complete / cancel |
| P02 — Chat | P02 | messages AuthZ, report, notifications |
| P03 — LiveKit call | P03 | VOICE/VIDEO tokens, audit, report-end |
| P04 — Nearby / offline | P04 | Nearby radius, City1, offline meetup, SOS, nearby-watches + presence notify |
| P05 — Subscriptions / coins | P05 | Plans, upgrade/downgrade, wallet ledger, admin grant, Business lead |
| P06 — Trust / legal / ops | P06 | Public help/status/legal, DPDP, ratings/disputes, admin flags + moderation |
| P07 — Money / SMS / KYC | P07 | Payment status, earnings preview, payout KYC, booking escrow stub, invoices, webhook |

## Run order (P01)

1. **Request email OTP** → copy 6-digit code from API logs (`LoggingOtpMailer`) into env `otpCode`
2. **Verify email OTP** → saves `accessToken`
3. Profile PUTs → upload ID → training + background → submit
4. Admin pending → verify
5. Companions list

## Later phases

Add folders `P02 — Chat/Booking`, `P03 — Voice/Video`, … in the generator when those phases ship — before GitHub push of that phase.
