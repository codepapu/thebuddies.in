# Checklist coverage audit

**Checked against:** `FEATURES-FROM-FRND-AND-RENTAFRIEND.md` · `APPROVAL-AND-PRICING.md` · `GAPS-AND-MISSING.md` · `MASTER-CHECKLIST.md` · `README.md`  
**Date:** 2026-11-10  

## Verdict

| Area | Covered in phase files? |
|------|-------------------------|
| Auth (email/Google/Telegram, no SMS) | Yes — P01 |
| 24h verify delete | Yes — P01 (reminders/extend added) |
| Chat + booking lifecycle | Mostly — P02 (edge cases added) |
| Voice/video LiveKit | Yes — P03 |
| Nearby + offline + SOS | Mostly — P04 (near-me-now / multi-city added) |
| Silver→Business + coins | Mostly — P05 (coin rules / host credits added) |
| Disputes / legal / ratings | Mostly — P06 (codes of conduct / growth / a11y added) |
| Razorpay / SMS / DigiLocker | Yes — P07 |
| AI later | Yes — P08 |
| FRND rooms / radio / games | **Was thin** — added to P02/P06 as phased |
| Soft psych onboarding | **Was missing** — added P01 |
| Preference chat/voice/video modes | **Was missing** — added P01/P02 |
| Language-first matching | **Was missing** — added P02 |
| Companion go-live training quiz | **Was missing** — added P01 |
| Featured / Instant Book / locality boost | **Was thin** — added P04/P05 |
| Tech NFRs (PWA, deep links, kill switches) | **Was missing** — added P06 |
| Owner open decisions | Tracked in P00 + MASTER §D |

**Conclusion:** Core marketplace path was covered; **~40 plan items** were missing or only implied. They are now folded into phase files under **“Added from coverage audit”** sections. Nothing intentional from the plan should be absent anymore — use phase files as the build source of truth.

## Explicit NEVER (still correct — not “missed”)

Escort / overnight / under-18 / caste-religion filters / body marketplace filters / SMS as only auth / Google Maps in v1 / AI as therapist.
