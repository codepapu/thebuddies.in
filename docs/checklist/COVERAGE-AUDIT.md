# Checklist coverage audit

**Checked against:** `FEATURES-FROM-FRND-AND-RENTAFRIEND.md` · `APPROVAL-AND-PRICING.md` · `GAPS-AND-MISSING.md` · `MASTER-CHECKLIST.md` · `README.md`  
**Date:** 2026-11-10  
**Passes:** (1) first fold ~40 thin items · (2) line-level re-scan of **231** must-have phrases → **52** still missing → folded under **“Second-pass (line-level)”** in P00–P07

## Verdict

| Area | Covered in phase files? |
|------|-------------------------|
| Auth (email/Google/Telegram, no SMS) | Yes — P01 |
| 24h verify delete | Yes — P01 (+ reminders/extend/liveness/consent) |
| Chat + booking lifecycle | Yes — P02 (+ recently viewed, book-again, timer, rooms ops) |
| Voice/video LiveKit | Yes — P03 |
| Nearby + offline + SOS | Yes — P04 (+ first-meet, whitelist expansions) |
| Silver→Business + coins | Yes — P05 (+ proration rule, S5 gate, Business lead) |
| Disputes / legal / ratings | Yes — P06 (+ NPS, CMS, v2 deferrals, CoCs) |
| Razorpay / SMS / DigiLocker | Yes — P07 |
| AI later | Yes — P08 |
| FRND rooms / radio / games / damsharas | Yes — P02 phased + P06 |
| Soft psych onboarding + re-take / gates | Yes — P01 second-pass |
| Growth / SEO / success stories / streaks | Yes — P06 second-pass |
| Owner open decisions | Tracked in P00 + MASTER §D |

**Conclusion (pass 2):** After the line-level re-scan, every product line from the five plan sources maps to a phase checkbox, an explicit **v2 / later** defer, or an intentional **NEVER**. Use phase files as the build source of truth.

## Second-pass finds (were missing — now in phases)

| Phase | Examples added |
|-------|----------------|
| P00 | Dinner bill-separate default; review publish rule; Business sales path |
| P01 | Liveness, ghost mode, photo controls, logout-all, vibe re-take 90d, fitness/safety gates, badge taxonomy |
| P02 | Recently viewed, book-again, matching score, response-time badge, read receipts, media chat, session timer, damsharas/room ops, first-N cap |
| P03 | Report mid-call ends call; captions/NSFW defer notes |
| P04 | First-meet 2h; 1am–5am block; compassion cancel; library/sports/pet/airport whitelist |
| P05 | Proration rule; premium badge; earnings calculator; S5 admin gate; Business lead form |
| P06 | Fake-report reward; CMS; company entity; SEO; NPS; streaks; quality school; group/insurance/campus = v2 |
| P07 | UPI/cards/netbanking/wallets; entity+lawyer gate; equal-gender instant payout |

## Explicit NEVER / OUT (still correct — not “missed”)

Escort / overnight / under-18 / caste-religion filters / body marketplace filters / SMS as only auth / Google Maps in v1 / AI as therapist / multi-country before India works / guaranteed income / cloning FRND or RentAFriend brands.

## How to re-verify

Re-run a keyword pass of bold items from `GAPS` + `MASTER` + `FEATURES` + `APPROVAL` + `README` against `docs/checklist/P*.md`. Target: **0 missing** product lines (deferrals must still appear as named checkboxes).
