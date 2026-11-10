# P06 — Trust, legal pages, disputes, admin ops

**Goal:** Every trust/ops feature from GAPS/MASTER that isn’t money/SMS — so nothing is missed before public launch.  
**Exit when:** Ratings, disputes, legal pack, moderation, and grievance path work.

---

## Must — ratings & reviews

- [ ] Two-way ratings after COMPLETED booking
- [ ] Review text moderation
- [ ] Cannot review without completed booking
- [ ] Companion + seeker both rate
- [ ] Strike system for no-shows (3 → suspend)

## Must — disputes & support

- [ ] In-app dispute flow + reason codes + evidence upload
- [ ] Peer resolve window 24–48h
- [ ] Admin decide: full / partial / none / ban / warning
- [ ] Dispute freezes payout/credits
- [ ] Help Center FAQ (safety, booking, coins, cancel, platonic)
- [ ] Support ticket (email + in-app)
- [ ] Grievance officer contact (IT Rules) when public
- [ ] Ban appeal form (one appeal)
- [ ] Shadow ban capability (soft)

## Must — legal / compliance pages

- [ ] Terms of Service
- [ ] Privacy Policy (DPDP: consent, purpose, retention, deletion, export)
- [ ] Community Guidelines
- [ ] Refund / cancel policy
- [ ] Companion independent-contractor / payout T&Cs (even if payouts later)
- [ ] Cookie / tracking notice if any analytics
- [ ] Age 18+ gate copy on signup

## Must — moderation admin

- [ ] Report queue (profiles, messages, bookings)
- [ ] Ban / suspend / warn actions
- [ ] Content keyword blacklist for solicitations
- [ ] Audit log of admin actions
- [ ] 24h verify queue (from P01) still healthy under load

## Must — FRND-like social (phased — tick only what you ship now)

- [ ] Rooms / lobbies (optional this phase or defer)
- [ ] Gifts ledger (optional)
- [ ] Games (defer unless needed)
- [ ] Radio / RJ host (defer)

## Must — quality

- [ ] DPDP: user data export + delete account
- [ ] Semgrep clean
- [ ] No caste/religion matching filters anywhere
- [ ] No body/height marketplace filters

## Added from coverage audit

- [ ] Companion Code of Conduct page
- [ ] Seeker Code of Conduct page
- [ ] Device / ban-evasion signals (best effort)
- [ ] City waitlist (email capture)
- [ ] Campus ambassador codes / lightweight dashboard
- [ ] Influencer / promo codes (admin-issued)
- [ ] Demo profiles labeled DEMO
- [ ] Press/FAQ “Is this dating?” platonic answer
- [ ] Status / downtime page when hosted
- [ ] PwD-friendly meetup tags (opt-in)
- [ ] Large font / contrast / `prefers-reduced-motion`
- [ ] Feature kill switches per city (offline off, video off, …)
- [ ] Maintenance mode flag
- [ ] Backup retention policy defined
- [ ] PWA install before Play Store
- [ ] Bug report + feedback widget
- [ ] What’s new / changelog
- [ ] Admin analytics basics (funnel, report rate, verify SLA)
- [ ] Notification matrix: email + Telegram + in-app (channels per event)
- [ ] Translate chat — later Indic (explicit defer OK)

## Second-pass (line-level — do not skip)

- [ ] Fake-profile reporting reward (optional credits; anti-abuse carefully)
- [ ] Content CMS for Help articles + city launch notes
- [ ] Company entity needed before real UPI (track; blocks P07 public pay)
- [ ] Trademark: never clone “FRND” / “RentAFriend” brand names
- [ ] Play Store / App Store later — web first; 18+ rating questionnaire when mobile
- [ ] Insurance disclaimer: marketplace not employer; no venue liability
- [ ] Insurance partner + panic-button integration = **v2** (explicit)
- [ ] Streaks / soft badges (sessions completed — no dark patterns)
- [ ] Companion quality school tips after low ratings
- [ ] NPS micro-survey after session (“felt safe?” Y/N)
- [ ] Image virus / NSFW scan later; **manual first**
- [ ] SEO city landing pages (“Gym partner in Bengaluru”) — marketing later
- [ ] Success stories only with **written consent**
- [ ] Rating outliers / revenge-review review (manual adjust/hide)
- [ ] Minor detection: chat implies under-18 → freeze + review
- [ ] Offline graceful UX (“You’re offline”) on booking actions
- [ ] Multi-country later — **ignore until India works** (explicit OUT note)
- [ ] Group hangouts (2–4) = **v2**
- [ ] University / office campus “study hour” vertical = **v2**
- [ ] Woman-safety mode v1.1 option: female companions first / delayed male unlock (does **not** block male earners listing)
- [ ] Star trainers / friendship coaches (growth — phased)
- [ ] Quizzes & short engagement videos (growth — phased)


## Triple-check before GitHub push

Do **not** push this phase's completion to GitHub until all three pass — even if every Must looks `[x]`.

- [ ] **Check 1 — code:** Must items match real API/UI/AuthZ (no false `[x]`)
- [ ] **Check 2 — checklist/docs + Postman:** Exit criteria + Semgrep 0 + AuthZ tests + **all phase APIs functionally tested** + Postman collection updated
- [ ] **Check 3 — fresh smoke / owner:** End-to-end on clean run; owner agrees phase closed

**Push allowed only when all three are `[x]`.** (Rule: `.cursor/rules/thebuddies-phase-gate.mdc`)

## OUT this phase

- [ ] ~~SMS / DigiLocker / Razorpay~~ → P07  
- [ ] ~~AI moderation as primary~~ → P08 (optional assist later)  
