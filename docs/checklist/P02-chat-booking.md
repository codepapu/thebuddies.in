# P02 — Human text chat + booking (online-first)

**Goal:** Verified users can request a platonic online hangout and chat in-app — **no AI**, no paid UPI yet.  
**Exit when:** Request → accept/decline → chat thread → cancel rules work; phone numbers masked.

---

## Must — discovery (online)

- [ ] Browse verified companions only
- [ ] Filter: city, activity (whitelist), language, online-now
- [ ] Companion public card (photo, bio, activities, rating placeholder)
- [ ] Seeker cannot see unverified / deleted
- [ ] Gender equality: all genders appear as earners (optional seeker prefer filter only)
- [ ] “Platonic only” interstitial before first request

## Must — booking lifecycle

- [ ] **Request to book** (default) — not Instant Book yet (or Instant Book Diamond-only stub later)
- [ ] Companion accept / decline
- [ ] Accept SLA: auto-cancel if no response in **2h** + suggest alternates
- [ ] Booking states: PENDING → ACCEPTED → IN_PROGRESS → COMPLETED / CANCELLED / NO_SHOW
- [ ] Duration presets: 1h / 2h / 3h (online session)
- [ ] Reschedule: either party proposes once; other accepts; same segment
- [ ] Cancel windows: free ≥12h; 50% credit 3–12h; &lt;3h no refund except safety (admin)
- [ ] No-show — companion: seeker credit + strike
- [ ] No-show — seeker: companion partial credit + strike
- [ ] Double-book prevention (calendar lock)
- [ ] Max open seeker requests by tier (stub Silver limits OK)
- [ ] Activity must be on **whitelist**; reject blacklist server-side
- [ ] Credits / free hangout mode (no Razorpay yet)

## Must — chat (human only)

- [ ] WebSocket (STOMP) or equivalent real-time text chat
- [ ] Chat only for participants of an accepted/active booking (AuthZ)
- [ ] Message history persisted
- [ ] Phone / UPI / off-platform leak soft-detect (warn)
- [ ] Report message → moderation queue
- [ ] Block user (cannot request/chat)
- [ ] Voice notes optional (size/time limit) — or defer to P03
- [ ] No AI replies in this phase

## Must — notifications

- [ ] Email on: OTP already done; booking request; accept/decline; cancel
- [ ] In-app notification list (basic)
- [ ] No SMS

## Must — web / API surfaces

- [ ] Companion list + detail pages
- [ ] “Request booking” form (activity, time, duration, notes)
- [ ] Booking list (seeker + companion views)
- [ ] Chat UI tied to booking id
- [ ] Empty / loading / forbidden states

## Must — quality

- [ ] API tests for AuthZ (non-participant cannot chat)
- [ ] Semgrep clean
- [ ] Docs updated if behaviour differs from GAPS defaults

## Added from coverage audit

- [ ] Language-first matching (Hindi + English first; more Indic languages phased)
- [ ] Instant match / “connect” style online (optional MVP+)
- [ ] Icebreaker prompts (light get-to-know — not therapy)
- [ ] Favorites / shortlist companions
- [ ] Waitlist when companion slot full
- [ ] Alternate match offers on decline
- [ ] Overtime “extend 30/60 min?” both must accept
- [ ] Who pays food/tickets flag (default each pays own)
- [ ] Dress code / dietary / fitness notes on request
- [ ] Rain check (one free reschedule outdoor)
- [ ] Max bookings/day + soft max hours/week (companion wellbeing)
- [ ] Screenshot warning banner in chat
- [ ] Companion auto-reply / busy (“in session — back at …”)
- [ ] Last-seen privacy toggle
- [ ] Deep link `/b/:id` for booking; `/c/:id` for profile
- [ ] Admin-approved reviews before public (when ratings ship — or with P06)

### FRND rooms (phase this carefully — do not block P02 core)

- [ ] Connect Rooms (1:1 match) — after basic 1:1 chat works
- [ ] Making Rooms / group intro — later in P02+ or P06
- [ ] Radio / live audio rooms — later
- [ ] Mini games (1 OSS game max early) — later
- [ ] Celeb/Creator Connect — much later
- [ ] Damsharas / dumb charades — later with rooms
- [ ] Room rules pinned (platonic + language)
- [ ] Kick / mute by host + appeal
- [ ] Blind match cooldown (anti-harassment loops)

## Second-pass (line-level — do not skip)

- [ ] Home tabs: **Online playground** | **In-person companions**
- [ ] Recently viewed companions (quick rebook)
- [ ] Repeat book / post-session “book again?”
- [ ] Matching score: simple “why recommended” (language, activity, vibe)
- [ ] Response-time badge (“Usually replies in &lt;30 min”)
- [ ] Read receipts / typing indicators (optional + privacy toggle)
- [ ] Media in chat (images moderated; no ID docs; size limit)
- [ ] Rate-limit new chats/day on Free/Silver
- [ ] Safe-word / either party **end session early** (reason logged)
- [ ] Live session timer on active booking
- [ ] Optional **5-min video verify** before first offline (when LiveKit ready — stub OK)
- [ ] Same-day first booking *possible* — show honestly (not guaranteed)
- [ ] Negotiable fee / “waive if activity covers cost” flag (optional, explicit)
- [ ] First **N bookings capped** (e.g. 2/week) until rating threshold
- [ ] Icebreaker routing: high loneliness → Making Room / human icebreakers first
- [ ] Mask phone forever in v1 (in-app only)


## Triple-check before GitHub push

Do **not** push this phase's completion to GitHub until all three pass — even if every Must looks `[x]`.

- [ ] **Check 1 — code:** Must items match real API/UI/AuthZ (no false `[x]`)
- [ ] **Check 2 — checklist/docs + Postman:** Exit criteria + Semgrep 0 + AuthZ tests + **all phase APIs functionally tested** + Postman collection updated
- [ ] **Check 3 — fresh smoke / owner:** End-to-end on clean run; owner agrees phase closed

**Push allowed only when all three are `[x]`.** (Rule: `.cursor/rules/thebuddies-phase-gate.mdc`)

## OUT this phase

- [ ] ~~Voice/video LiveKit~~ → P03  
- [ ] ~~Offline meetup pin / SOS~~ → P04  
- [ ] ~~Silver→Business paid unlocks / coins ledger full~~ → P05 (stub limits OK)  
- [ ] ~~Razorpay~~ → P07  
- [ ] ~~AI talk~~ → P08  
- [ ] ~~Recurring book / session packages / gift a session~~ → P05+ / later  
