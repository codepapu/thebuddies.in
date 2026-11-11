# J16 — Booking edge cases (cancel / no-show / reschedule / overtime / SLA)

**Personas:** Mixed F/M seeker↔companion; admin for compassion/force majeure if needed.  
**Why:** Happy-path J11 alone misses cancel windows, strikes, overtime, accept SLA.  
**Exit:** Each edge returns correct status + credits/strikes; AuthZ participant-only.

## Story

1. **Accept SLA:** Create PENDING; do not accept → after SLA (~2h config) auto-cancel / suggest alternates (or job equivalent in test).  
2. **Free cancel ≥12h:** Cancel early → full credit path; no strike.  
3. **Mid window 3–12h:** Cancel → ~50% credit.  
4. **&lt;3h cancel:** No refund except safety/admin compassion flags.  
5. **Decline:** Companion declines → seeker notified; credit released.  
6. **No-show:** Mark no-show against seeker/companion → strike path; 3 strikes → suspend (admin verify).  
7. **Reschedule:** Propose once → other accepts; rain-check outdoor OK.  
8. **Overtime:** After end, propose 30/60 → both accept.  
9. **End early:** Safe-word / end-early reason logged.  
10. **Overlap / max day:** Second overlapping accept blocked; max/day soft-cap.

## Checklist

| Step | Expected | Pass | Notes |
|------|----------|------|-------|
| 1 Accept SLA timeout | Auto-cancel or documented job | [ ] | |
| 2 Free cancel ≥12h | Full credit | [ ] | |
| 3 Cancel 3–12h | ~50% credit | [ ] | |
| 4 Cancel &lt;3h | No credit (unless safety) | [ ] | |
| 5 Decline | Credit back + notify | [ ] | |
| 6 No-show strikes | Strike; 3→suspend | [ ] | |
| 7 Reschedule once | Accepted new time | [ ] | |
| 8 Overtime both-accept | Minutes stored | [ ] | |
| 9 End early | Reason logged | [ ] | |
| 10 Overlap blocked | 409 | [ ] | |
| 11 Stranger cancel | 403 | [ ] | |
| 12 F/M parity on rules | Same outcomes | [ ] | |

**Sign-off:** ________ · Date: ________ · Build: ________
