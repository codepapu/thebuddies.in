# P05 — Subscriptions (Silver→Business) + coins

**Goal:** Entitlements unlock S-bands, Nearby radius, booking limits; coins as closed-loop credits (no cash-out).  
**Exit when:** Tier changes change features immediately (upgrade) / at period end (downgrade); coins ledger consistent.

---

## Must — subscription plans

- [x] Plans: **Silver · Gold · Platinum · Diamond · Business**
- [x] Feature matrix: browse bands, book limits, voice/video minutes, Nearby radius, Instant Book (Diamond+)
- [x] Upgrade: immediate unlock
- [x] Downgrade: at period end (or clamp rates)
- [x] Cancel sub: benefits until period end
- [x] Failed payment grace 3 days → downgrade (when payments exist; stub until P07)
- [x] Renewal reminder email 3 days before
- [x] Business: seats, contract dates, custom SLA fields
- [x] Free browse before Silver? (owner decision — implement chosen rule) — Verified users start on **Silver** entry entitlements
- [x] Admin grant/comp subscription for testing

## Must — coins / credits (pre-UPI OK)

- [x] Coin wallet (closed-loop — not withdrawable cash)
- [x] Ledger: credit / debit / booking hold / release
- [x] Recharge UI (manual admin grant until Razorpay)
- [x] Spending limits optional (daily/weekly cap)
- [x] Promo / launch credits (admin gift)
- [x] Referral credits after first completed booking
- [x] Tips stub (optional — owner: tips in v1?) — stub host credits; payout later

## Must — ranking / fairness

- [x] Silver companions still discoverable in S1–S2 Nearby
- [x] No pay-only burial of entry tier
- [x] Featured / premium slots documented (not dark patterns)

## Must — quality

- [x] Entitlement checks on API (not UI-only)
- [x] Tests for upgrade unlock + downgrade clamp
- [x] Semgrep clean

## Added from coverage audit

- [x] Online coin price matrix (chat/voice/video minutes per APPROVAL §2.2)
- [x] Coin rules: not cash, not transferable, expiry (e.g. 6 months), wiped on account delete
- [x] Order / recharge history UI
- [x] Host credits / “Yellow Roses”-style earn → payout later (ledger stub)
- [x] Featured profiles (admin) — labeled, not dark pattern
- [x] Premium profile cosmetics (frames etc.) — optional later within this phase — deferred (badge only)
- [x] Instant Book entitlement (Diamond+) wired to booking API
- [x] New-companion time-boxed boost then quality ranking
- [x] Surge/festival: notify high demand — **no silent gouge** beyond city bands — policy documented; no auto-price gouge
- [x] Loyalty points → coin bonus (optional; don’t add 3rd confusing currency early) — **skipped** (no 3rd currency)
- [x] Recurring book / session packages / gift-a-session (Diamond/Business or later) — deferred to later

## Second-pass (line-level — do not skip)

- [x] Proration = optional later; v1 = full month charge on upgrade (document rule)
- [x] Premium badge on companion/seeker card when sub active
- [x] Earnings calculator (illustrative only — **no income promise**)
- [x] Coin uses matrix: gifts · blind/random match · exclusive rooms · games/digital goods — gifts/tips + call metering wired; rooms/games later
- [x] S5 elite only with rating gate + admin flag
- [x] Companion downgrade → rate auto-clamp into new max band + notify
- [x] Business lead form → admin custom quote (not self-serve slider only)


## Triple-check before GitHub push

Do **not** push this phase's completion to GitHub until all three pass — even if every Must looks `[x]`.

- [x] **Check 1 — code:** Must items match real API/UI/AuthZ (no false `[x]`) — `billing/` entitlements, ledger, Instant Book, admin grant, Business lead, Nearby fairness
- [x] **Check 2 — checklist/docs + Postman:** Exit criteria + Semgrep 0 + `SubscriptionAuthzTest` + live API smoke + Postman P05 folder
- [ ] **Check 3 — fresh smoke / owner:** Live smoke passed 2026-11-11 — **say YES to close + push**

**Push allowed only when all three are `[x]`.** (Rule: `.cursor/rules/thebuddies-phase-gate.mdc`)

## OUT this phase

- [ ] ~~Real Razorpay UPI capture~~ → P07  
- [ ] ~~SMS receipts~~ → P07  
- [ ] ~~AI paid personas~~ → P08  
