# J14 — Admin ops (needed for every other journey)

**Persona:** `admin@thebuddies.in` (bootstrap).  
**Exit:** Verify/reject/extend, coin grant, flags, report queue, stranger 403 on admin APIs.

## Story

1. Login admin → pending profiles queue.  
2. Verify one F + one M profile.  
3. Reject with reason; extend 24h once on another.  
4. Grant coins to a verified user; stranger cannot.  
5. Trust flags / reports / analytics readable.  
6. Confirm admin actions audited or at least succeed with ROLE_ADMIN only.

## Checklist

| Step | Expected | Pass | Notes |
|------|----------|------|-------|
| 1 Pending queue | 200 | [ ] | |
| 2 Verify F + M | VERIFIED | [ ] | |
| 3 Reject + extend | Works | [ ] | |
| 4 Grant coins | Wallet up | [ ] | |
| 5 Non-admin admin API | 403 | [ ] | |
| 6 Moderation / flags | Readable | [ ] | |

**Sign-off:** ________ · Date: ________ · Build: ________
