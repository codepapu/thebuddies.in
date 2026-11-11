# J02 — Unverified blocked + 24h delete path

**Personas:** F + M (continue from J01 or fresh).  
**State:** Unverified.  
**Exit:** Reminders fire; admin extend works once; cleanup anonymizes/deletes after TTL (or test job).

## Story

1. Incomplete or complete-but-not-submitted profile stays **unverified**.  
2. Attempt companion discovery, Nearby, create booking → denied.  
3. Upload ID / media allowed; submit verification → pending queue.  
4. Wait for reminder notice (or trigger job).  
5. Admin **extend 24h once** → deadline moves.  
6. On TTL without verify → profile gone / anonymized; can signup again.

## Checklist

| Step | Expected | F | M | Notes |
|------|----------|---|---|-------|
| 1 Unverified `/me` | status not VERIFIED | [ ] | [ ] | |
| 2 Nearby 403/empty gate | Fail closed | [ ] | [ ] | |
| 3 Booking create denied | 403 | [ ] | [ ] | |
| 4 Submit verification | PENDING | [ ] | [ ] | |
| 5 Reminder notice | Email/log | [ ] | [ ] | |
| 6 Admin extend once | New deleteAfter | [ ] | [ ] | |
| 7 Cleanup after TTL | Account cleared (test env) | [ ] | [ ] | |

**Sign-off:** ________ · Date: ________ · Build: ________
