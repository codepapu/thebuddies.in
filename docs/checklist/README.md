# The Buddies — phase checklists

**Rule:** Finish one phase file before starting the next. Do **not** skip checkboxes.  
**Brand:** The Buddies · `thebuddies.in`  
**Sources:** `docs/README.md` · `FEATURES-*.md` · `APPROVAL-AND-PRICING.md` · `GAPS-AND-MISSING.md` · `MASTER-CHECKLIST.md`  
**GitHub push gate:** [`.cursor/rules/thebuddies-phase-gate.mdc`](../../.cursor/rules/thebuddies-phase-gate.mdc) — **3 checks** + **functional test all APIs** + **Postman collection** ([`thebuddies-postman-api.mdc`](../../.cursor/rules/thebuddies-postman-api.mdc) · [`postman/`](../../postman/)).

## How to use

1. Open the **current** phase file only.  
2. Tick `[x]` only when the item works end-to-end (API + UI + AuthZ where needed).  
3. Items marked **DONE** are already shipped in repo — re-verify, don’t re-build blindly.  
4. Items marked **OUT** belong to a later phase — do not implement early.  
5. When every **Must** box in a phase is `[x]`, run the **triple-check** (below) — even if it already looks complete.  
6. **Functionally test all phase APIs** and update **Postman** (`postman/`) — Peopleboards-style.  
7. Only after Check 1 + 2 + 3 are `[x]` → Semgrep 0 → `git push` phase work to GitHub.  
8. Then move to the next phase file.

## Triple-check before GitHub push (every phase)

Copy into each phase file (already present on P01+; add if missing):

```markdown
## Triple-check before GitHub push

- [ ] **Check 1 — code:** Must items match real API/UI/AuthZ (no false [x])
- [ ] **Check 2 — checklist/docs + Postman:** Exit criteria + Semgrep 0 + AuthZ tests + **all phase APIs functionally tested** + Postman collection updated
- [ ] **Check 3 — fresh smoke / owner:** End-to-end on clean run; owner agrees phase closed

**Push allowed only when all three are [x].**
```

## Phase order (do in sequence)

| # | File | Outcome |
|---|------|---------|
| 0 | [`P00-foundation.md`](./P00-foundation.md) | Spec, brand, stack, repo scaffold, Semgrep |
| 1 | [`P01-auth-profiles.md`](./P01-auth-profiles.md) | Email/Google/Telegram auth, 18+, verify, 24h delete |
| 2 | [`P02-chat-booking.md`](./P02-chat-booking.md) | Human text chat + request-to-book (online) |
| 3 | [`P03-voice-video.md`](./P03-voice-video.md) | LiveKit voice/video + report/block |
| 4 | [`P04-nearby-offline.md`](./P04-nearby-offline.md) | Nearby map, city/S-bands, public meetup + SOS |
| 5 | [`P05-subscriptions-coins.md`](./P05-subscriptions-coins.md) | Silver→Business entitlements + coins (credits) |
| 6 | [`P06-trust-legal-ops.md`](./P06-trust-legal-ops.md) | Disputes, ratings, legal pages, admin ops pack |
| 7 | [`P07-money-sms-kyc.md`](./P07-money-sms-kyc.md) | Razorpay UPI, SMS OTP, DigiLocker (**funded**) |
| 8 | [`P08-ai-later.md`](./P08-ai-later.md) | Ollama AI chat / AI video talk (**after core**) |
| — | [`COVERAGE-AUDIT.md`](./COVERAGE-AUDIT.md) | Did we miss any plan function? |
| — | [`../journeys/`](../journeys/) | **E2E user-journey stories + Notion sign-off** (gender × tier × state) |

## Current pointer

**Phases P00–P07 closed** (build). Next build phase: **P08** AI later (only when ready).  
**Journeys:** run [`docs/journeys/`](../journeys/) J01–J22 + Board G (edges) before claiming full functional sign-off. See [`COVERAGE-AUDIT.md`](../journeys/COVERAGE-AUDIT.md).

## Coverage

Full plan vs checklists: [`COVERAGE-AUDIT.md`](./COVERAGE-AUDIT.md) — gaps found were folded into each phase under **“Added from coverage audit”**.  
Personas / E2E stories: [`docs/journeys/INDEX.md`](../journeys/INDEX.md).
