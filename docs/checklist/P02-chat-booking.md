# P02 — Human text chat + booking (online-first)

**Goal:** Verified users can request a platonic online hangout and chat in-app — **no AI**, no paid UPI yet.  
**Exit when:** Request → accept/decline → chat thread → cancel rules work; phone numbers masked.

---

## Must — discovery (online)

- [x] Browse verified companions only
- [x] Filter: city, activity (whitelist), language, online-now
- [x] Companion public card (photo, bio, activities, rating placeholder)
- [x] Seeker cannot see unverified / deleted
- [x] Gender equality: all genders appear as earners (optional seeker prefer filter only)
- [x] “Platonic only” interstitial before first request

## Must — booking lifecycle

- [x] **Request to book** (default) — not Instant Book yet (or Instant Book Diamond-only stub later)
- [x] Companion accept / decline
- [x] Accept SLA: auto-cancel if no response in **2h** + suggest alternates
- [x] Booking states: PENDING → ACCEPTED → IN_PROGRESS → COMPLETED / CANCELLED / NO_SHOW
- [x] Duration presets: 1h / 2h / 3h (online session)
- [x] Reschedule: either party proposes once; other accepts; same segment
- [x] Cancel windows: free ≥12h; 50% credit 3–12h; &lt;3h no refund except safety (admin)
- [x] No-show — companion: seeker credit + strike
- [x] No-show — seeker: companion partial credit + strike
- [x] Double-book prevention (calendar lock)
- [x] Max open seeker requests by tier (stub Silver limits OK)
- [x] Activity must be on **whitelist**; reject blacklist server-side
- [x] Credits / free hangout mode (no Razorpay yet)

## Must — chat (human only)

- [x] WebSocket (STOMP) or equivalent real-time text chat
- [x] Chat only for participants of an accepted/active booking (AuthZ)
- [x] Message history persisted
- [x] Phone / UPI / off-platform leak soft-detect (warn)
- [x] Report message → moderation queue
- [x] Block user (cannot request/chat)
- [x] Voice notes optional (size/time limit) — deferred to P03
- [x] No AI replies in this phase

## Must — notifications

- [x] Email on: OTP already done; booking request; accept/decline; cancel
- [x] In-app notification list (basic)
- [x] No SMS

## Must — web / API surfaces

- [x] Companion list + detail pages
- [x] “Request booking” form (activity, time, duration, notes)
- [x] Booking list (seeker + companion views)
- [x] Chat UI tied to booking id
- [x] Empty / loading / forbidden states

## Must — quality

- [x] API tests for AuthZ (non-participant cannot chat)
- [x] Semgrep clean
- [x] Docs updated if behaviour differs from GAPS defaults

## Added from coverage audit

- [x] Language-first matching (Hindi + English first; more Indic languages phased)
- [ ] Instant match / “connect” style online (optional MVP+)
- [x] Icebreaker prompts (light get-to-know — not therapy)
- [x] Favorites / shortlist companions
- [ ] Waitlist when companion slot full
- [x] Alternate match offers on decline
- [x] Overtime “extend 30/60 min?” both must accept
- [x] Who pays food/tickets flag (default each pays own)
- [x] Dress code / dietary / fitness notes on request
- [x] Rain check (one free reschedule outdoor)
- [x] Max bookings/day + soft max hours/week (companion wellbeing)
- [x] Screenshot warning banner in chat
- [x] Companion auto-reply / busy (“in session — back at …”)
- [x] Last-seen privacy toggle
- [x] Deep link `/b/:id` for booking; `/c/:id` for profile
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
- [x] Matching score: simple “why recommended” (language, activity, vibe)
- [x] Response-time badge (“Usually replies in &lt;30 min”)
- [x] Read receipts / typing indicators (optional + privacy toggle)
- [ ] Media in chat (images moderated; no ID docs; size limit)
- [x] Rate-limit new chats/day on Free/Silver
- [x] Safe-word / either party **end session early** (reason logged)
- [x] Live session timer on active booking
- [ ] Optional **5-min video verify** before first offline (when LiveKit ready — stub OK)
- [x] Same-day first booking *possible* — show honestly (not guaranteed)
- [x] Negotiable fee / “waive if activity covers cost” flag (optional, explicit)
- [ ] First **N bookings capped** (e.g. 2/week) until rating threshold
- [ ] Icebreaker routing: high loneliness → Making Room / human icebreakers first
- [x] Mask phone forever in v1 (in-app only)


## Triple-check before GitHub push

Do **not** push this phase's completion to GitHub until all three pass — even if every Must looks `[x]`.

- [x] **Check 1 — code:** Must items match real API/UI/AuthZ (no false `[x]`) — verified vs `booking/`, `chat/`, `social/`, web `/companions` `/c/[id]` `/bookings` `/b/[id]`
- [x] **Check 2 — checklist/docs + Postman:** Exit criteria + Semgrep 0 + `BookingChatAuthzTest` green + live curl smoke (request→accept→chat AuthZ→leak mask→start/complete→cancel) + Postman P02 Discovery/Booking/Chat folders regenerated
- [x] **Check 3 — fresh smoke / owner:** End-to-end on clean run; owner agrees phase closed

**Push allowed only when all three are `[x]`.** (Rule: `.cursor/rules/thebuddies-phase-gate.mdc`)

## OUT this phase

- [ ] ~~Voice/video LiveKit~~ → P03  
- [ ] ~~Offline meetup pin / SOS~~ → P04  
- [ ] ~~Silver→Business paid unlocks / coins ledger full~~ → P05 (stub limits OK)  
- [ ] ~~Razorpay~~ → P07  
- [ ] ~~AI talk~~ → P08  
- [ ] ~~Recurring book / session packages / gift a session~~ → P05+ / later  
