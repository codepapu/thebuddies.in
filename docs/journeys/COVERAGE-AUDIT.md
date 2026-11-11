# Journeys coverage audit (re-verify)

**Date:** 2026-11-11  
**Checked against:** `docs/checklist/P01–P07` · `MASTER-CHECKLIST` · `GAPS-AND-MISSING` · live `*Controller` routes in `apps/api`  
**First pack:** J01–J15 + REALTIME (happy-path ladder)  
**Second pack:** J16–J22 + this audit (edge / trust / coins / discovery)

## Verdict

| Area | In J01–J15? | Gap fix |
|------|-------------|---------|
| Signup / 18+ / 24h | Yes J01–J02 | — |
| Seeker/companion F+M parity | Yes J03–J06 | — |
| Silver→Business ladder | Yes J07–J10 | — |
| Online chat + LiveKit | Yes J11 + REALTIME | — |
| Offline pay escrow | Yes J12 | — |
| Dispute refund | Yes J13 | — |
| Admin verify/coins | Partial J14 | **J14 expanded + J21** |
| Prefer-gender filter | Yes J15 | — |
| **Cancel / no-show / reschedule / overtime / SLA** | Thin | **J16** |
| **Availability / vacation / Nearby watches / favorites / ICS / QR** | Missing | **J17** |
| **Ratings / DPDP export-delete / Help / legal / promo / ban appeal** | Missing | **J18** |
| **Coin wallet hold/release / caps / referral / coin tips** | Thin | **J19** |
| **Google/Telegram auth · sessions revoke · presence** | Missing | **J20** |
| **Block/report · chat leak soft-warn · read receipts** | Missing | **J22** |
| **Phone/email/social/UPI on chat + calls; nude/sexual restrict** | Thin (phone-ish only) | **J23** + `ContactLeakDetector` + call banners/report |
| **Public waitlist / status / kill switches / maintenance** | Missing | **J21** |
| **Tips INR + invoices + SMS optional status** | Partial J12 | **J12 addendum in J19/J12** |
| P08 AI | OUT | Explicit N/A until P08 |
| Rooms/radio/games | Deferred P06 | Explicit N/A |
| Live Msg91 / DigiLocker / company entity | Ops open | Tracked as Blocked/N/A ops rows |

## Controllers → journey map

See [`FUNCTIONAL-MATRIX.md`](./FUNCTIONAL-MATRIX.md) — every product controller mapped to ≥1 journey step.

## Re-verify rule

Before claiming “journeys green”:

1. Board A–F + **Board G (J16–J22)** all Pass or explicit N/A.  
2. `FUNCTIONAL-MATRIX.md` has no `Unmapped` rows for shipped Must APIs.  
3. Ops-only rows (lawyer, Msg91, company entity) may stay Blocked — not Fail.
