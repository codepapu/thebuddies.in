# J22 — Chat safety, block, report

**Personas:** Seeker + companion in ACCEPTED booking; third user.  
**Also run:** [`J23-contact-nsfw-safety.md`](./J23-contact-nsfw-safety.md) for full contact + NSFW matrix (chat **and** calls).  
**Exit:** Leak soft-warn + mask, NSFW hard-block, read receipts, block both ways, report queue.

## Story

1. Send phone / email / WhatsApp / Telegram / UPI text → masked + `leakWarned` (see J23).  
2. Send sexual/nude ask → **400** blocked.  
3. Mark message **read**; other sees read state if API exposes.  
4. **Block** user → mutual hide; cannot message.  
5. **Report** user/message → admin queue (J14).  
6. If chat implies under-18 → freeze/review.

## Checklist

| Step | Expected | Pass | Notes |
|------|----------|------|-------|
| 1 Contact leak mask+warn | Phone/email/social/UPI | [ ] | Detail in J23 |
| 2 NSFW/sexual text | 400 | [ ] | |
| 3 Read receipt | OK | [ ] | |
| 4 Block both ways | Hidden + 403 chat | [ ] | |
| 5 Report → admin queue | Visible | [ ] | |
| 6 Stranger still 403 | OK | [ ] | |
| 7 Minor imply freeze | Freeze or documented | [ ] | |

**Sign-off:** ________ · Date: ________ · Build: ________
