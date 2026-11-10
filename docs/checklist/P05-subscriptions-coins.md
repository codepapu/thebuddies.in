# P05 — Subscriptions (Silver→Business) + coins

**Goal:** Entitlements unlock S-bands, Nearby radius, booking limits; coins as closed-loop credits (no cash-out).  
**Exit when:** Tier changes change features immediately (upgrade) / at period end (downgrade); coins ledger consistent.

---

## Must — subscription plans

- [ ] Plans: **Silver · Gold · Platinum · Diamond · Business**
- [ ] Feature matrix: browse bands, book limits, voice/video minutes, Nearby radius, Instant Book (Diamond+)
- [ ] Upgrade: immediate unlock
- [ ] Downgrade: at period end (or clamp rates)
- [ ] Cancel sub: benefits until period end
- [ ] Failed payment grace 3 days → downgrade (when payments exist; stub until P07)
- [ ] Renewal reminder email 3 days before
- [ ] Business: seats, contract dates, custom SLA fields
- [ ] Free browse before Silver? (owner decision — implement chosen rule)
- [ ] Admin grant/comp subscription for testing

## Must — coins / credits (pre-UPI OK)

- [ ] Coin wallet (closed-loop — not withdrawable cash)
- [ ] Ledger: credit / debit / booking hold / release
- [ ] Recharge UI (manual admin grant until Razorpay)
- [ ] Spending limits optional (daily/weekly cap)
- [ ] Promo / launch credits (admin gift)
- [ ] Referral credits after first completed booking
- [ ] Tips stub (optional — owner: tips in v1?)

## Must — ranking / fairness

- [ ] Silver companions still discoverable in S1–S2 Nearby
- [ ] No pay-only burial of entry tier
- [ ] Featured / premium slots documented (not dark patterns)

## Must — quality

- [ ] Entitlement checks on API (not UI-only)
- [ ] Tests for upgrade unlock + downgrade clamp
- [ ] Semgrep clean

## Added from coverage audit

- [ ] Online coin price matrix (chat/voice/video minutes per APPROVAL §2.2)
- [ ] Coin rules: not cash, not transferable, expiry (e.g. 6 months), wiped on account delete
- [ ] Order / recharge history UI
- [ ] Host credits / “Yellow Roses”-style earn → payout later (ledger stub)
- [ ] Featured profiles (admin) — labeled, not dark pattern
- [ ] Premium profile cosmetics (frames etc.) — optional later within this phase
- [ ] Instant Book entitlement (Diamond+) wired to booking API
- [ ] New-companion time-boxed boost then quality ranking
- [ ] Surge/festival: notify high demand — **no silent gouge** beyond city bands
- [ ] Loyalty points → coin bonus (optional; don’t add 3rd confusing currency early)
- [ ] Recurring book / session packages / gift-a-session (Diamond/Business or later)

## Second-pass (line-level — do not skip)

- [ ] Proration = optional later; v1 = full month charge on upgrade (document rule)
- [ ] Premium badge on companion/seeker card when sub active
- [ ] Earnings calculator (illustrative only — **no income promise**)
- [ ] Coin uses matrix: gifts · blind/random match · exclusive rooms · games/digital goods
- [ ] S5 elite only with rating gate + admin flag
- [ ] Companion downgrade → rate auto-clamp into new max band + notify
- [ ] Business lead form → admin custom quote (not self-serve slider only)


## Triple-check before GitHub push

Do **not** push this phase's completion to GitHub until all three pass — even if every Must looks `[x]`.

- [ ] **Check 1 — code:** Must items match real API/UI/AuthZ (no false `[x]`)
- [ ] **Check 2 — checklist/docs + Postman:** Exit criteria + Semgrep 0 + AuthZ tests + **all phase APIs functionally tested** + Postman collection updated
- [ ] **Check 3 — fresh smoke / owner:** End-to-end on clean run; owner agrees phase closed

**Push allowed only when all three are `[x]`.** (Rule: `.cursor/rules/thebuddies-phase-gate.mdc`)

## OUT this phase

- [ ] ~~Real Razorpay UPI capture~~ → P07  
- [ ] ~~SMS receipts~~ → P07  
- [ ] ~~AI paid personas~~ → P08  
