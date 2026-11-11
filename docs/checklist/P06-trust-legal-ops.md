# P06 — Trust, legal pages, disputes, admin ops

**Goal:** Every trust/ops feature from GAPS/MASTER that isn’t money/SMS — so nothing is missed before public launch.  
**Exit when:** Ratings, disputes, legal pack, moderation, and grievance path work.

---

## Must — ratings & reviews

- [x] Two-way ratings after COMPLETED booking
- [x] Review text moderation
- [x] Cannot review without completed booking
- [x] Companion + seeker both rate
- [x] Strike system for no-shows (3 → suspend)

## Must — disputes & support

- [x] In-app dispute flow + reason codes + evidence upload
- [x] Peer resolve window 24–48h
- [x] Admin decide: full / partial / none / ban / warning
- [x] Dispute freezes payout/credits
- [x] Help Center FAQ (safety, booking, coins, cancel, platonic)
- [x] Support ticket (email + in-app)
- [x] Grievance officer contact (IT Rules) when public
- [x] Ban appeal form (one appeal)
- [x] Shadow ban capability (soft)

## Must — legal / compliance pages

- [x] Terms of Service
- [x] Privacy Policy (DPDP: consent, purpose, retention, deletion, export)
- [x] Community Guidelines
- [x] Refund / cancel policy
- [x] Companion independent-contractor / payout T&Cs (even if payouts later)
- [x] Cookie / tracking notice if any analytics
- [x] Age 18+ gate copy on signup

## Must — moderation admin

- [x] Report queue (profiles, messages, bookings)
- [x] Ban / suspend / warn actions
- [x] Content keyword blacklist for solicitations
- [x] Audit log of admin actions
- [x] 24h verify queue (from P01) still healthy under load

## Must — FRND-like social (phased — tick only what you ship now)

- [ ] ~~Rooms / lobbies (optional this phase or defer)~~ → defer
- [ ] ~~Gifts ledger (optional)~~ → defer
- [ ] ~~Games (defer unless needed)~~ → defer
- [ ] ~~Radio / RJ host (defer)~~ → defer

## Must — quality

- [x] DPDP: user data export + delete account
- [x] Semgrep clean
- [x] No caste/religion matching filters anywhere
- [x] No body/height marketplace filters

## Added from coverage audit

- [x] Companion Code of Conduct page
- [x] Seeker Code of Conduct page
- [x] Device / ban-evasion signals (best effort)
- [x] City waitlist (email capture)
- [x] Campus ambassador codes / lightweight dashboard
- [x] Influencer / promo codes (admin-issued)
- [x] Demo profiles labeled DEMO
- [x] Press/FAQ “Is this dating?” platonic answer
- [x] Status / downtime page when hosted
- [x] PwD-friendly meetup tags (opt-in)
- [x] Large font / contrast / `prefers-reduced-motion`
- [x] Feature kill switches per city (offline off, video off, …)
- [x] Maintenance mode flag
- [x] Backup retention policy defined
- [x] PWA install before Play Store
- [x] Bug report + feedback widget
- [x] What’s new / changelog
- [x] Admin analytics basics (funnel, report rate, verify SLA)
- [x] Notification matrix: email + Telegram + in-app (channels per event)
- [ ] ~~Translate chat — later Indic (explicit defer OK)~~ → defer

## Second-pass (line-level — do not skip)

- [x] Fake-profile reporting reward (optional credits; anti-abuse carefully)
- [x] Content CMS for Help articles + city launch notes
- [x] Company entity needed before real UPI (track; blocks P07 public pay)
- [x] Trademark: never clone “FRND” / “RentAFriend” brand names
- [x] Play Store / App Store later — web first; 18+ rating questionnaire when mobile
- [x] Insurance disclaimer: marketplace not employer; no venue liability
- [x] Insurance partner + panic-button integration = **v2** (explicit)
- [x] Streaks / soft badges (sessions completed — no dark patterns)
- [x] Companion quality school tips after low ratings
- [x] NPS micro-survey after session (“felt safe?” Y/N)
- [x] Image virus / NSFW scan later; **manual first**
- [ ] ~~SEO city landing pages (“Gym partner in Bengaluru”) — marketing later~~ → defer
- [x] Success stories only with **written consent**
- [x] Rating outliers / revenge-review review (manual adjust/hide)
- [x] Minor detection: chat implies under-18 → freeze + review
- [x] Offline graceful UX (“You’re offline”) on booking actions
- [x] Multi-country later — **ignore until India works** (explicit OUT note)
- [x] Group hangouts (2–4) = **v2**
- [x] University / office campus “study hour” vertical = **v2**
- [x] Woman-safety mode v1.1 option: female companions first / delayed male unlock (does **not** block male earners listing)
- [ ] ~~Star trainers / friendship coaches (growth — phased)~~ → defer
- [ ] ~~Quizzes & short engagement videos (growth — phased)~~ → defer


## Triple-check before GitHub push

Do **not** push this phase's completion to GitHub until all three pass — even if every Must looks `[x]`.

- [x] **Check 1 — code:** Must items match real API/UI/AuthZ (no false `[x]`) — ratings/disputes/DPDP/legal/admin flags/keyword+minor freeze/strike→suspend; web `/legal/*` `/help` `/status` `/trust` `/admin/trust`; AuthZ twin (admin 403)
- [x] **Check 2 — checklist/docs + Postman + style + copy:** Exit criteria + Semgrep 0 + `TrustAuthzTest` + live smoke + Postman P06 + ESLint clean on web + API compile + **copy pass** (`thebuddies-copy` — legal/Help/login/trust/status rewritten). Rules/skills updated for long-term bar.
- [x] **Check 3 — fresh smoke / owner:** End-to-end on clean run; owner agreed phase closed (YES) — includes standards/copy + table-design V10

**Push allowed only when all three are `[x]`.** (Rule: `.cursor/rules/thebuddies-phase-gate.mdc`)

## OUT this phase

- [x] ~~SMS / DigiLocker / Razorpay~~ → P07  
- [x] ~~AI moderation as primary~~ → P08 (optional assist later)  
