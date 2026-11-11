# J21 — Public ops, waitlist, kill switches

**Personas:** Anonymous visitor + admin.  
**Exit:** Public pages work; city waitlist; feature flags can disable offline/video; maintenance mode; analytics readable.

## Story

1. Public: help, status, legal-index, changelog, city-waitlist POST.  
2. Admin flags: toggle OFFLINE_MEETS or video kill → booking/call denied with clear message.  
3. Maintenance mode flag → product writes blocked or status shows maintenance.  
4. Admin analytics + audit log readable.  
5. Campus/promo codes create (admin) already in J14/J18 — confirm flags list includes kill keys.  
6. Restore flags after test.

## Checklist

| Step | Expected | Pass | Notes |
|------|----------|------|-------|
| 1 Public help/status/changelog | 200 | [ ] | |
| 2 City waitlist | 200 | [ ] | |
| 3 Kill offline meets | Offline book 403 | [ ] | |
| 4 Kill video | Video token denied | [ ] | |
| 5 Maintenance flag | Honest status | [ ] | |
| 6 Analytics + audit | 200 admin | [ ] | |
| 7 Restore flags | Product back | [ ] | |

**Sign-off:** ________ · Date: ________ · Build: ________
