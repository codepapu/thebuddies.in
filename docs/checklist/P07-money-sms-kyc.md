# P07 — Money + SMS + KYC (funded only)

**Goal:** Real INR via Razorpay; SMS OTP if needed; DigiLocker / stronger KYC.  
**Do not start** until P02–P06 core is solid and you have budget.  
**Exit when:** Pay → escrow → release; SMS optional; KYC before payout.

**Status:** Scaffolding shipped (stub Razorpay by default). Live keys + company entity + lawyer/CA remain **ops gates** — do not fake-complete.

---

## Must — payments (India)

- [x] Razorpay orders (UPI / cards) — stub gateway default; `LiveRazorpayGateway` when `app.payments.razorpay-enabled=true` + company entity
- [x] Webhook signature verify — `X-Razorpay-Signature` when live; public `/api/v1/public/payments/razorpay/webhook`
- [x] Escrow hold on booking pay
- [x] Release after dual check-out **or** auto-release 72h if no dispute
- [x] Dispute freezes payout
- [x] Platform commission % (owner locked via `app.payments.commission-percent`, default 18)
- [x] Invoice PDF — plain-text invoice download (`/payments/invoices/{id}/text`) + GST/TDS notes (binary PDF later OK)
- [x] GST/TDS notes for CA
- [x] Chargeback handling (freeze + review)
- [x] Failed payment retry (15 min pending then drop)
- [x] Currency INR only
- [x] Idempotent payment intents

## Must — companion payouts

- [x] PAN + bank/UPI KYC before first payout
- [x] Penny-drop / account check when funded — stub `STUB_OK` locally; live path stays PENDING until funded
- [x] Min payout threshold (e.g. ₹500) — `min-payout-paise` default 50000
- [x] Payout schedule (instant vs weekly)
- [x] Platform = marketplace not employer (T&Cs + API note)

## Must — SMS / phone (only if you choose)

- [ ] Msg91 / Firebase Blaze + DLT registration — **funded ops** (not in repo)
- [x] SMS OTP as **optional** add-on (email/Google/Telegram remain) — env-gated stub + email mirror
- [x] Never remove email path
- [x] Cost alerts / budget cap — `sms-budget-cap-per-day`

## Must — DigiLocker / KYC

- [x] DigiLocker or equivalent age KYC before first **paid** offline booking — stub mark + gate; live DigiLocker when `digilocker-enabled`
- [x] Manual ID path remains for fallback

## Must — quality

- [x] No secrets in repo; webhook secrets in env
- [x] Payment AuthZ tests — `PaymentAuthzTest`
- [x] Semgrep clean
- [ ] Lawyer review before public paid launch — **ops / owner**

## Added from coverage audit

- [x] Tips after session (near-100% to companion; small fee optional) — `POST /api/v1/payments/tips`
- [x] “Who pays venue” flag: each pays own (default) vs seeker treats (explicit) — `whoPays` on booking
- [x] Show companion “You earn ₹X after fee” before accept — preview API + accept payload when `amountPaise` set
- [x] Referral credits after first completed paid booking — fires on escrow release
- [x] Spending limits (daily/weekly coin/INR cap — opt-in)
- [ ] SMS booking/payment receipts (only if SMS vendor funded)
- [ ] Wallet / PPI compliance note with CA before stored-value coins at scale — **CA ops**
- [x] Refund policy page tied to cancel windows (public) — `/legal/refunds`
- [x] Partial refund outcomes from disputes wired to Razorpay — stub/log until live keys
- [x] Companion payout statement / tax export CSV

## Second-pass (line-level — do not skip)

- [x] Payment methods when funded: UPI · cards · net banking · wallets — listed on `/payments/status` when live
- [ ] Company entity + lawyer + CA sign-off before public paid launch — `company-entity-ready` gate
- [x] Instant UPI payout after dual confirm (same rules all genders) — schedule + equal rules; live UPI blocked until company entity


## Triple-check before GitHub push

Do **not** push this phase's completion to GitHub until all three pass — even if every Must looks `[x]`.

- [x] **Check 1 — code:** Must items match real API/UI/AuthZ (no false `[x]`) — stub Razorpay/escrow/dual-checkout/dispute freeze/payout KYC/DigiLocker stub/SMS optional; ops items left open (Msg91, lawyer, company entity, PPI, SMS receipts)
- [x] **Check 2 — checklist/docs + Postman:** Exit criteria + Semgrep 0 + `PaymentAuthzTest` + Postman P07 folder + style match + **copy pass** (`thebuddies-copy` on `/money`, `/legal/refunds`, MoneyPanel) + TECH-STACK / APPROVAL docs sync
- [x] **Check 3 — fresh smoke / owner:** Owner YES 2026-11-11 — phase closed as env-gated scaffolding (live paid launch still gated)

**Push allowed only when all three are `[x]`.** (Rule: `.cursor/rules/thebuddies-phase-gate.mdc`)

## OUT this phase

- [x] ~~AI features~~ → P08  
- [x] ~~Guaranteed income marketing~~ NEVER  
