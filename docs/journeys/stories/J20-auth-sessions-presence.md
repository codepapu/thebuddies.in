# J20 — Auth providers, sessions, presence

**Personas:** F + M.  
**Exit:** Email path always; Google/Telegram when enabled; revoke-all sessions; presence privacy.

## Story

1. `GET /auth/providers` — email true; Google/Telegram flags match env.  
2. If Google enabled: OAuth login → JWT callback. If disabled: N/A.  
3. If Telegram enabled: telegram auth body → JWT. If disabled: N/A.  
4. List sessions; **revoke-all** → old token fails.  
5. Set presence / last-seen privacy if exposed (`/me/presence`).  
6. Confirm SMS is **not** required for login even if SMS add-on on.

## Checklist

| Step | Expected | F | M | Notes |
|------|----------|---|---|-------|
| 1 Providers payload | Email always | [ ] | [ ] | |
| 2 Google path | OK or N/A | [ ] | [ ] | |
| 3 Telegram path | OK or N/A | [ ] | [ ] | |
| 4 Revoke-all | 401 after | [ ] | [ ] | |
| 5 Presence privacy | OK | [ ] | [ ] | |
| 6 Login without SMS | Works | [ ] | [ ] | |

**Sign-off:** ________ · Date: ________ · Build: ________
