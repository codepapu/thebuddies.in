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

## OUT this phase

- [ ] ~~Real Razorpay UPI capture~~ → P07  
- [ ] ~~SMS receipts~~ → P07  
- [ ] ~~AI paid personas~~ → P08  
