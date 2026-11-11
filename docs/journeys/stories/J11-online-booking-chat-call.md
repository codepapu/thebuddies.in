# J11 — Online booking → chat → voice/video (realtime)

**Personas (run both directions):**  
A) Female seeker + male companion · B) Male seeker + female companion.  
**Tier:** Gold+ recommended.  
**Exit:** Request→accept→messages→LiveKit voice→video→complete; stranger AuthZ holds.

## Story

1. Seeker creates **ONLINE** GYM/STUDY booking (platonicAck true).  
2. Companion accepts → seeker notification (R3).  
3. Chat: seeker sends message; companion replies; stranger 403 (R1–R2).  
4. Voice: both fetch LiveKit token; join; mute/unmute.  
5. Video: same; mid-call report ends path (R5).  
6. Complete booking → referral/coins hooks if first completed.  
7. Tick matching rows in [`../REALTIME.md`](../REALTIME.md).

## Checklist

| Step | Expected | A F→M | B M→F |
|------|----------|-------|-------|
| 1 Create PENDING | OK | [ ] | [ ] |
| 2 Accept + notify | ACCEPTED | [ ] | [ ] |
| 3 Chat both ways | 200 | [ ] | [ ] |
| 4 Stranger chat | 403 | [ ] | [ ] |
| 5 Voice tokens | Join OK | [ ] | [ ] |
| 6 Video tokens | Join OK | [ ] | [ ] |
| 7 Report/end | Ends call | [ ] | [ ] |
| 8 Complete | COMPLETED | [ ] | [ ] |

**Sign-off:** ________ · Date: ________ · Build: ________
