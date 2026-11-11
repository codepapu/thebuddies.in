# J01 — New signup (any gender)

**Personas:** Run twice — female email + male email.  
**State:** New → profile draft.  
**Tier:** none yet.  
**Exit:** Account exists, JWT works, DOB 18+, countdown visible; product routes still gated.

## Story

1. Open `/login` → request email OTP (Google/Telegram optional if enabled).  
2. Enter OTP → land on profile / me.  
3. Set display name, city (e.g. Bengaluru), DOB ≥ 18. Under-18 must hard-fail.  
4. Accept terms + vibe consent.  
5. See **verify within 24h** countdown (or API `deleteAfter`).  
6. Confirm Nearby / booking without verified status → **403 / blocked UI**.

## Checklist

| Step | Expected | F | M | Notes |
|------|----------|---|---|-------|
| 1 Request OTP | 202; code in mail/log | [ ] | [ ] | |
| 2 Verify OTP | accessToken; `/me` 200 | [ ] | [ ] | |
| 3 DOB under 18 | 400 | [ ] | [ ] | |
| 4 DOB 18+ save | Profile updates | [ ] | [ ] | |
| 5 24h countdown | Shown or deleteAfter set | [ ] | [ ] | |
| 6 Product gate | Nearby/booking denied | [ ] | [ ] | |

**Sign-off:** ________ · Date: ________ · Build: ________
