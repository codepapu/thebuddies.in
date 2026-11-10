# P07 — Money + SMS + KYC (funded only)

**Goal:** Real INR via Razorpay; SMS OTP if needed; DigiLocker / stronger KYC.  
**Do not start** until P02–P06 core is solid and you have budget.  
**Exit when:** Pay → escrow → release; SMS optional; KYC before payout.

---

## Must — payments (India)

- [ ] Razorpay orders (UPI / cards)
- [ ] Webhook signature verify
- [ ] Escrow hold on booking pay
- [ ] Release after dual check-out **or** auto-release 72h if no dispute
- [ ] Dispute freezes payout
- [ ] Platform commission % (owner locked)
- [ ] Invoice PDF
- [ ] GST/TDS notes for CA
- [ ] Chargeback handling (freeze + review)
- [ ] Failed payment retry (15 min pending then drop)
- [ ] Currency INR only
- [ ] Idempotent payment intents

## Must — companion payouts

- [ ] PAN + bank/UPI KYC before first payout
- [ ] Penny-drop / account check when funded
- [ ] Min payout threshold (e.g. ₹500)
- [ ] Payout schedule (instant vs weekly)
- [ ] Platform = marketplace not employer (T&Cs)

## Must — SMS / phone (only if you choose)

- [ ] Msg91 / Firebase Blaze + DLT registration
- [ ] SMS OTP as **optional** add-on (email/Google/Telegram remain)
- [ ] Never remove email path
- [ ] Cost alerts / budget cap

## Must — DigiLocker / KYC

- [ ] DigiLocker or equivalent age KYC before first **paid** offline booking
- [ ] Manual ID path remains for fallback

## Must — quality

- [ ] No secrets in repo; webhook secrets in env
- [ ] Payment AuthZ tests
- [ ] Semgrep clean
- [ ] Lawyer review before public paid launch

## Added from coverage audit

- [ ] Tips after session (near-100% to companion; small fee optional)
- [ ] “Who pays venue” flag: each pays own (default) vs seeker treats (explicit)
- [ ] Show companion “You earn ₹X after fee” before accept
- [ ] Referral credits after first completed paid booking
- [ ] Spending limits (daily/weekly coin/INR cap — opt-in)
- [ ] SMS booking/payment receipts (only if SMS vendor funded)
- [ ] Wallet / PPI compliance note with CA before stored-value coins at scale
- [ ] Refund policy page tied to cancel windows (public)
- [ ] Partial refund outcomes from disputes wired to Razorpay
- [ ] Companion payout statement / tax export CSV

## Second-pass (line-level — do not skip)

- [ ] Payment methods when funded: UPI · cards · net banking · wallets
- [ ] Company entity + lawyer + CA sign-off before public paid launch
- [ ] Instant UPI payout after dual confirm (same rules all genders)


## Triple-check before GitHub push

Do **not** push this phase's completion to GitHub until all three pass — even if every Must looks `[x]`.

- [ ] **Check 1 — code:** Must items match real API/UI/AuthZ (no false `[x]`)
- [ ] **Check 2 — checklist/docs + Postman:** Exit criteria + Semgrep 0 + AuthZ tests + **all phase APIs functionally tested** + Postman collection updated
- [ ] **Check 3 — fresh smoke / owner:** End-to-end on clean run; owner agrees phase closed

**Push allowed only when all three are `[x]`.** (Rule: `.cursor/rules/thebuddies-phase-gate.mdc`)

## OUT this phase

- [ ] ~~AI features~~ → P08  
- [ ] ~~Guaranteed income marketing~~ NEVER  
