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

## OUT this phase

- [ ] ~~Voice/video LiveKit~~ → P03  
- [ ] ~~Offline meetup pin / SOS~~ → P04  
- [ ] ~~Silver→Business paid unlocks / coins ledger full~~ → P05 (stub limits OK)  
- [ ] ~~Razorpay~~ → P07  
- [ ] ~~AI talk~~ → P08  
