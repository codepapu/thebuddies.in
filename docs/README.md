# The Buddies — Build Plan

**Brand:** **The Buddies** · **`thebuddies.in`**  
**Status:** planning draft (not legal advice)  
**Audience:** product + engineering  
**Hard rule:** 18+ only · platonic companionship only · India-law-first  
**Budget:** ₹0 launch — **all open source / free tiers only** (no paid SMS, KYC vendors, or SaaS)  
**Locked decisions:** brand **The Buddies** · zero-cost auth (see §7a OTP) · **AI chat / AI video-call talk = later** (not v1) · **maps = OpenStreetMap + Leaflet** (no Google/Delhivery)  
**Cut from v1:** mobile **SMS OTP**, **missed-call / flash-call**, and any **phone-call verification** (all cost money)  
**Build status:** **DO NOT CODE** until the owner explicitly says to start development — plan / understanding only  

**Full feature inventory (FRND + rentafriend.rent + coins/subscription/rental/onboarding psych):** [`FEATURES-FROM-FRND-AND-RENTAFRIEND.md`](./FEATURES-FROM-FRND-AND-RENTAFRIEND.md)  
**Approval checklists + price segments + subscription rules:** [`APPROVAL-AND-PRICING.md`](./APPROVAL-AND-PRICING.md)  
**Gaps filled beyond original scope (cancel/no-show/dispute/SOS/calendar/legal/…):** [`GAPS-AND-MISSING.md`](./GAPS-AND-MISSING.md)  
**Final master checklist (covered + second-pass fills — “don’t miss anything”):** [`MASTER-CHECKLIST.md`](./MASTER-CHECKLIST.md)  
**App name + domain shortlist (~₹3k / 3yr):** [`DOMAIN-NAME-IDEAS.md`](./DOMAIN-NAME-IDEAS.md)  
**Latest best open-source tech stack:** [`TECH-STACK.md`](./TECH-STACK.md)  
**Cloned stack repos (category-wise):** [`../resource/thebuddies-resources/`](../resource/thebuddies-resources/) *(local only — gitignored)*  
**Cursor skills / agent guide:** [`../AGENTS.md`](../AGENTS.md) · [`SKILLS-FROM-BOOKMARKS.md`](./SKILLS-FROM-BOOKMARKS.md) · [`PEOPLEBOARDS-SKILLS-MAP.md`](./PEOPLEBOARDS-SKILLS-MAP.md) · `../.cursor/skills/thebuddies-*` · `../.cursor/rules/thebuddies-*.mdc`  
**SAST (Semgrep):** [`SEMGREP.md`](./SEMGREP.md) · `./scripts/git/semgrep-gate.sh` before push

**The Buddies** fills the gap between viral “rent a boyfriend” posters and unsafe/illegal escort-adjacent apps — a platonic buddy marketplace Indian Gen Z (and next gen) will actually use, without breaking Indian law.

---

## 0. One-sentence product

**The Buddies** is a verified, 18+ India app where people book platonic buddies for public hangouts, events, study/gym sessions, and safe voice/text company — never romance-for-hire, never sexual services.

**Brand (locked everywhere):** **The Buddies**  
**Domain:** **`thebuddies.in`** · optional spare `thebuddies.co.in` · (`thebuddies.com` taken — skip)  
**Usage:** UI/marketing = “The Buddies” · package/repo/urls = `thebuddies` / `thebuddies.in`

---

## 1. What we are / are not (non-negotiable)

### We ARE
- Platonic **friend / activity companion** marketplace
- **Gender equality (locked):** women, men, and all genders allowed under Indian law as **seekers and earners** — not a women-only income app; male companions earn the same way; same price segments, subscriptions, and approval rules apply regardless of gender
- Gender-inclusive: boys, girls, and all 18+ adults as **seekers** and **companions**
- Event buddy, café hangout, movie, study session, gym, airport pickup *meet-and-greet in public*, language practice, city walk
- **Activity-partner bookings** (same product, different intent): e.g. **book a gym partner**, **book a dinner partner** (public restaurant), walk partner, study partner, movie partner, mall/shopping partner, temple/fair outing partner — user picks activity → sees matching companions
- Safety-first: age gate, public-place default, SOS, reporting (manual ID review until funded KYC) — safety tools (SOS, prefer filters) are **optional preferences**, not a ban on any gender earning
- **AI later (not v1):** AI chat companion, AI talk on video calls, soft icebreaker practice — see §7b / phase **P-AI**

### We are NOT
- Escort / intimate partner rental
- Dating app with paid “dates” that imply romance/sex
- Therapy / clinical mental-health treatment
- Anything involving minors (&lt;18)
- “Cure depression by renting a boyfriend” medical claims

If marketing or UX drifts into “boyfriend for hire / girlfriend rental / overnight / private room,” **stop and redesign**. That is the legal cliff.

---

## 2. Indian law & compliance frame (build around this)

> Not legal advice. Engage an India tech lawyer before launch and paid marketing.

| Area | Requirement for the product |
|------|-----------------------------|
| **Age** | Hard **18+**. Aadhaar/DigiLocker or equivalent age KYC before first booking. No under-18 profiles ever. |
| **ITPA / trafficking / sex work solicitation** | Zero facilitation of sexual services. Ban private residences as default meetup; ban “intimate,” “overnight,” “physical,” “massage” categories. Auto-moderation + human review. |
| **IT Act + Intermediary Guidelines** | Grievance officer, takedown SLA, content moderation, report button, publish compliance contacts. |
| **DPDP Act 2023** | Consent, purpose limitation, data minimization, retention policy, deletion, India data residency preference. |
| **BNS / obscenity / harassment** | Clear community guidelines; ban NSFW; fast ban for harassment; cooperate with lawful orders. |
| **Consumer / ads** | No false “therapy/cure” claims; transparent pricing; refund policy. |
| **Labour / payouts** | Companions are independent contractors; GST/TDS as advised by CA; clear payout T&Cs. |
| **Maps / meetup** | Prefer public venues; share live location only with consent during active booking. |

**Safe category whitelist (v1) — activity partners users can book:**

| Activity partner | Meaning (platonic, public) |
|------------------|----------------------------|
| **Gym partner** | Workout / spotter company at a gym or park fitness |
| **Dinner partner** | Meal company at a **public restaurant / food court** (not home, not hotel room) |
| Café / chai partner | Sit and talk at a café |
| Walk / jog partner | Public park or street walk |
| Movie partner | Cinema hall |
| Study partner | Library / college common / coworking |
| Shopping / mall partner | Public mall |
| Event guest | Wedding/party *as friend* (not fake spouse docs) |
| Language exchange | Public place or online voice/video |
| Tourist city walk | Daytime public sightseeing |
| Online voice/video hangout | In-app only |

**Hard blacklist:** Private home dinner · Hotel room · Overnight · Physical/intimate “date” packaging · Fake document / fake spouse for fraud · Minors · Sexual content · Alcohol-only “party partner” without venue rules · “Dinner at my place”.

---

## 3. Who we serve (requirements by persona)

### Shared needs (all 18+)
- Loneliness without wanting a relationship
- Fear of judgment from family/friends
- Need company for *social proof* (events) or *activity* (study/gym)
- Safety > price
- Vernacular + English (Hindi first; then Tamil, Telugu, Kannada, Marathi, Bengali)
- UPI payments, low hourly prices for Tier-2/3

### Seeker — young women (18–28)
- Strong safety: woman-prefer filters, verified photo, SOS, share-trip with trusted contact
- Public places only by default
- Prefer female companions OR highly rated verified male companions with extra checks
- Chat first → short call → meet

### Seeker — young men (18–28)
- Study buddy, gym, gaming voice, event company
- Less stigma language (“book a peer,” not “rent a girlfriend”)
- Clear rules so they don’t treat it as dating

### Seeker — 28–40+
- Wedding/guest companion, travel day company, hobby buddy
- Higher willingness to pay; want professionalism

### Companion (supply side) — all genders 18+ (equal earn)
- **Men, women, and other genders** can all list, get bookings, and earn — equal access to Silver→Business, S1–S5, Featured (by quality/subscription, **not** by gender)
- Side income, flexible hours
- Training: boundaries, consent, safety script (same curriculum for everyone)
- Instant UPI payout after session confirmation (same rules)
- Rating protection against unfair reviews
- Insurance / incident support path (v2)
- Marketing must not say “only girls earn” / “rent a boyfriend jobs only for women” — **equality-first copy**

### Upcoming generation (Gen Alpha aging into 18)
- Design for **voice rooms + short sessions** (FRND-like), not long forms
- AI practice companion before real meet — **later phase** (confidence layer)
- Strong digital literacy + even stronger safety UX

---

## 4. Core user journeys

### A. Book in-person companion (incl. gym / dinner / etc.)
1. Age KYC → profile  
2. Choose **activity partner type** from whitelist (e.g. Gym partner, Dinner partner, Study partner…)  
3. Filters: gender preference, language, city, price, rating, “offers this activity”  
4. Chat (in-app only) → optional 5-min video verify  
5. Pay escrow (UPI) *or credits in ₹0 v1*  
6. Meetup at **public pin** (gym entrance / restaurant name — never private home) · live session timer  
7. Both confirm end → payout · ratings · optional tip  

**Examples of the same flow:** “Book a gym partner for 7pm Gold’s Gym” · “Book a dinner partner for Saturday 8pm at a mall food court”.

### B. Online-only company (lower risk launch wedge)
1. Book 15/30/60 min voice or video  
2. Coins or time packs  
3. Moderated rooms + report  
4. No offline address exchange until both unlock after N successful online sessions (trust ladder)

### C. Companion onboarding
1. 18+ KYC + liveness selfie  
2. Background self-declaration + police-verify later (v2 cities)  
3. Boundary quiz + short training video  
4. Choose **subscription plan** → unlocks **price segment** (S1–S5); set rate **only inside** that band per activity (gym/dinner/…)  
5. Admin profile approval → soft launch with capped bookings until rating threshold  

Detail: [`APPROVAL-AND-PRICING.md`](./APPROVAL-AND-PRICING.md)

---

## 5. Product requirements (MVP → v2)

### MVP (must ship) — ₹0
- [ ] 18+ gate (DOB + manual ID review; no paid DigiLocker yet)
- [ ] Dual roles: Seeker + Companion on one account
- [ ] City launch: **1 metro first** (Bengaluru or Hyderabad or Pune)
- [ ] Activity whitelist + blacklist enforcement
- [ ] In-app chat only first (mask phone); LiveKit voice later
- [ ] **No UPI yet** — free hangouts or internal credits
- [ ] SOS + trusted contact share (when offline meets ship)
- [ ] Report / block / ban
- [ ] Hindi + English UI
- [ ] Community guidelines + “platonic only” interstitial every booking
- [ ] Admin moderation console (you approve IDs)
- [ ] **Auto-delete profile within 24h if not marked Verified** (unverified never appear in Nearby/search)

### v1.1
- [ ] Woman-safety mode (female companions first, delayed male unlock)
- [ ] Trust ladder (online → offline)
- [ ] Vernacular languages 2–3
- [ ] Companion training certification badge

### MVP also includes (locked)
- [ ] Auth = **email OTP + Google OAuth + optional Telegram only** (see §7a)
- [ ] **No** mobile number OTP, **no** SMS, **no** missed-call / flash-call verify
- [ ] Human chat / voice / video only in early phases (no AI talk yet)

### Later — AI pack (explicitly deferred)
- [ ] Soft AI icebreaker chat (“practice saying hi”) via **Ollama**
- [ ] **AI chat** companion (labeled AI; not therapist)
- [ ] **AI video-call talk** (AI on call / AI conversation assist)
- [ ] Stronger AI personas / quiet-hours companion
- [ ] AI video moderation / face blur (optional)

### v2 (when you have money)
- [ ] SMS OTP / DigiLocker KYC / paid UPI escrow
- [ ] Group hangouts (2–4 people)
- [ ] University / office campus “study hour” vertical
- [ ] Insurance partner + panic button integration
- [ ] Tier-2 city expansion

### Explicitly deferred / never
- Fake relationship for parents with forged stories sold as fraud tools
- Overnight packages
- “Boyfriend rental” as brand name in India ads (use **The Buddies** + companion / buddy / activity partner)

---

## 6. Positioning & naming (culture fit)

**Product:** The Buddies · **thebuddies.in**

| Bad (legal + brand risk) | Better (The Buddies voice) |
|--------------------------|----------------------------|
| Rent a Boyfriend | Book a buddy on The Buddies |
| Cure loneliness / depression | Company for your plans |
| Girlfriend for hire | Activity partner / hangout buddy |
| Private date | Public hangout |

**Brand promise:** “Show up with a buddy you chose — safely, briefly, respectfully.” · The Buddies.

---

## 7. Zero-rupee open-source architecture (locked for v1)

**Full tech explanation:** [`TECH-STACK.md`](./TECH-STACK.md)  
**Picked from your `resource/README.md` bookmarks** + current best OSS (2026).

**Locked primary stack:**

| Layer | Tech |
|-------|------|
| UI | **Next.js 15** + React 19 + **Tailwind** + **shadcn/ui** |
| API | **Spring Boot 3** + **Java 21** (locked — not NestJS) |
| Data | **PostgreSQL** + **Redis** + **Spring Data JPA** + **MinIO** |
| Chat / calls | Spring WebSocket chat + **LiveKit** (voice/video) |
| Maps | **OpenStreetMap** + **Leaflet** (**locked**) |
| Auth | Spring Security · Email OTP + Google + Telegram (no SMS) |
| Run | **Docker Compose** |
| Later | **Ollama** (AI) · **Razorpay** (UPI) · **Expo** (mobile) |

```
Browser / PWA (Next.js 15 + shadcn)
   │
   ▼
Spring Boot 3 API (Java 21)
   ├── Auth · bookings · Silver→Business · approvals · 24h verify delete
   ├── WebSocket chat · LiveKit rooms
   └── PostgreSQL + Redis + MinIO
```

No paid SaaS in v1. Not Peopleboards / Liferay.

| Need | Paid later | OSS now |
|------|------------|---------|
| Auth | Msg91 SMS | Email OTP + Google + Telegram |
| Video | Agora | **LiveKit** |
| Maps | Google / Delhivery Maps | **OSM + Leaflet (locked)** |
| AI | OpenAI | **Ollama** (later phase) |
| Pay | Razorpay | Credits only in v1 |

Study refs: `resource/README.md/spring-boot/` · `react-frontend/` · `databases/` · LiveKit.

---

## 7a. How OTP verification works (₹0 path)

### Cut (costs money — do not build in v1)

| Method | Why cut |
|--------|---------|
| **SMS OTP** to mobile | DLT + SMS gateway = paid |
| **Voice / phone-call OTP** (“you will get a call”) | Telephony minutes = paid |
| **Missed-call / flash-call verify** | Still needs a paid telecom/API vendor in India |
| **WhatsApp Cloud OTP** | Free starter then Meta charges |

Phone number can be an **optional profile field** later (user types it, no verify). Do **not** use it for login until funded.

### Truth first
**Any “verify by calling / SMS to Indian mobile” path costs money.** We cut all of that for v1.

### v1 auth stack only (combine these — all ₹0)

| Method | Cost | How it works | Best for |
|--------|------|--------------|----------|
| **1. Email OTP** | ₹0 | App generates 6-digit code, stores hash + expiry in DB, sends via free SMTP | Everyone with Gmail/college mail |
| **2. Google Sign-In** | ₹0 | OAuth 2.0 — Google proves the account | Fastest signup |
| **3. Telegram OTP / Login** | ₹0 | Bot from `@BotFather` DMs the code; user must `/start` bot once | Chat-app verify without SMS |

**Mobile SMS / call OTP:** only after revenue (Msg91 / Firebase Blaze / DLT). Not in MVP.

### Email OTP — step by step (you build this)

1. User enters email → `POST /auth/otp/request`  
2. Server checks rate limit (e.g. max 3 / hour / email)  
3. Generate random 6-digit code; store **bcrypt/argon2 hash** + `expires_at` (5 min); never store plain OTP long-term  
4. Send email:  
   - **Dev:** [Mailpit](https://github.com/axllent/mailpit) or Mailhog (Docker, catches mail locally)  
   - **Prod ₹0:** Brevo / Resend free tier, or Gmail App Password SMTP (low volume only)  
5. User submits code → `POST /auth/otp/verify`  
6. Compare hash; if OK issue **JWT / session cookie**; mark email verified  
7. Then collect DOB; if age &lt; 18 → reject; if 18+ continue to profile  

Libraries to study (OSS): [Jahongir2007/auth-verify](https://github.com/Jahongir2007/auth-verify), Lucia Auth, Better Auth, Keycloak (heavy).

### Telegram OTP — step by step (₹0 forever for messages)

1. Create bot with Telegram `@BotFather` → get token (free)  
2. User opens `https://t.me/YourBot?start=link_<token>` and taps Start  
3. Bot can message them; send OTP or use Telegram Login Widget  
4. Self-host gateway: [WOTP](https://github.com/Luckyyaduvanshiofficial/wotp) (WhatsApp is **not** free; use **Telegram channel only**)  
5. Link Telegram user id ↔ your app user  

**Catch:** user must have Telegram and start the bot once. Fine for Gen Z MVP.

### Google OAuth — step by step (₹0)

1. Google Cloud Console → OAuth client (free)  
2. “Sign in with Google” → you get verified email + name + photo  
3. Still ask DOB / 18+ attestation after login  

### Explicitly out of scope until you have money

| Idea | Verdict |
|------|---------|
| SMS / voice-call OTP | **Cut** — costs money |
| Missed-call verification | **Cut** — costs money |
| Firebase phone SMS | Free quota then **paid** — cut for v1 |
| WhatsApp Cloud API OTP | Eventually **paid** — cut for v1 |
| GSM modem / SIM farm | Fragile / grey — **do not** |
| Fake OTP `123456` | Local demos only — never production |

### Age / “KYC” at ₹0

Until you can buy DigiLocker KYC:

1. Checkbox: “I am 18+” (logged)  
2. DOB field + block if under 18  
3. Upload college ID / Aadhaar **last 4 masked** / voter ID photo → **you** approve in admin  
4. After verify: human features; **offline meetup** only after manual ID approve; AI features unlock only in **later AI pack**  

### Payments at ₹0

v1 = **no UPI**. Use:

- Free mutual hangouts, or  
- Internal “trust credits” earned by completing sessions as companion  

Add Razorpay when you have a bank + some money.

---

## 7b. AI pack — **will do later** (not v1)

Do **not** build these in first release:

| Later AI feature | Meaning |
|------------------|---------|
| Soft AI icebreaker | Practice “say hi” with AI before real meet |
| **AI chat** | Text chat with AI companion (labeled AI) |
| **AI video-call talk** | Talk to AI on video / AI assist during calls |
| AI personas / quiet hours | Stronger companion personalities |
| AI moderation assist | Face blur / NSFW assist on calls |

When we do build (OSS): **Ollama** local; always label **“AI — not a real person”**; no therapy; no romance roleplay; refuse sexual content. Refs: Euphoria / FrenAI / Rose.

---

## 8. Build phases (₹0 execution)

| Phase | Time | Outcome |
|-------|------|---------|
| **P0 — Spec** | 1 week | T&Cs draft, category list, **The Buddies** brand assets, city (lawyer when you can afford) |
| **P1 — Auth + profiles** | 2–3 weeks | Email OTP + Google + Telegram; 18+ gate; manual ID queue; 24h verify delete |
| **P2 — Human chat** | 2–3 weeks | Text chat booking (online-only) — **no AI** |
| **P3 — Voice/video** | 3–4 weeks | LiveKit human↔human + report/block — **no AI talk** |
| **P4 — Offline meetups** | later | Public pin + SOS (still no paid UPI) |
| **P5 — Money + SMS** | when funded | Razorpay + SMS OTP + DigiLocker |
| **P-AI — later** | after core works | AI icebreaker + AI chat + AI video-call talk |

**Why online-first + no SMS:** zero cost and lower legal/safety risk while learning demand.

---

## 9. Success metrics

- % users completing KYC
- % bookings that stay within whitelist categories
- Report rate &amp; ban rate
- Repeat book rate (30-day)
- Companion earnings retention
- Female seeker completion rate (critical safety proxy)
- NPS / “felt safe” score post-session

Kill switch: if sexual solicitation reports &gt; threshold → freeze offline, retrain, tighten filters.

---

## 10. Team & cost sketch (solo / ₹0)

- You build web MVP alone first (no Play Store fees)  
- Trust & safety = you approving IDs in admin  
- Cost now: electricity + time (+ free Google OAuth client)  
- Later money goes to: domain, VPS, lawyer, SMS, Razorpay  

---

## 11. Decisions

| # | Question | Status |
|---|----------|--------|
| 1 | City 1? | **Still open** — Bengaluru / Hyderabad / Pune / Delhi-NCR |
| 2 | Launch wedge? | Default **online-only** (fits ₹0) |
| 3 | Brand / domain? | **Locked: The Buddies** · `thebuddies.in` |
| 4 | Supply first? | **Still open** — campus ambassadors vs open signup |
| 5 | AI chat / AI video talk? | **Locked: later** (P-AI) — not in v1; human chat/calls first |
| 6 | Budget / stack? | **Locked: all OSS** |
| 7 | Mobile SMS / call verify? | **Locked: CUT** — email + Google + Telegram only |
| 8 | Who sets price? | **Locked:** platform segments; user rate inside band; **subscription** unlocks bands |
| 9 | Subscription names? | **Locked:** **Silver** (entry/standard) · **Gold** · **Platinum** · **Diamond** · **Business** (custom top rich) |
| 10 | Location / Nearby? | **Locked:** city/locality tables + Nearby radius by tier · **maps = OpenStreetMap + Leaflet** (no Google/Delhivery) |
| 11 | Final S1–S5 INR per city? | **Still open** — draft in APPROVAL-AND-PRICING.md |
| 12 | Unverified profile TTL? | **Locked:** auto-delete within **24 hours** if not marked Verified |
| 13 | Gender / who can earn? | **Locked:** **all genders** may seek & earn equally; safety filters optional; align with Indian equality law |

---

## 12. Plan doc index

| Doc | Contents |
|-----|----------|
| Build plan (this file) | Vision, law, personas, journeys, ₹0 stack, auth, phases |
| FEATURES-FROM-FRND-AND-RENTAFRIEND.md | FRND + rental + coins + onboarding psych inventory |
| APPROVAL-AND-PRICING.md | Approvals, S1–S5 segments, subscription unlocks |
| GAPS-AND-MISSING.md | Everything easy to miss — cancel, dispute, SOS, calendar, DPDP, ops |
| MASTER-CHECKLIST.md | Final covered list + second-pass fills + open owner decisions only |
| TECH-STACK.md | Latest best OSS stack (from your README.md bookmarks) |
| DOMAIN-NAME-IDEAS.md | The Buddies · thebuddies.in |
| ARCHITECTURE.md | Target monorepo + modules (pre-code) |
| NEXT-STEPS.md | What is done / missing / coding sequence |
| SEMGREP.md | SAST gate before push |
| **[checklist/](./checklist/)** | **Phase-by-phase must-do checklists (do not skip functions)** |
| **[journeys/](./journeys/)** | **E2E user journeys (gender × tier × state) + Notion sign-off CSV** |

---

## 13. Related research links

- India rent-a-friend caution: New Indian Express (DosthAdda / FRND / PalMatch)  
- FRND product shape: https://frnd.app/  
- Global platonic model: https://rentafriend.com/  
- Japan agency model (role clarity): Family Romance / Frenta patterns  
- China “companionship economy” (demand signal, different regulation)  
- OSS inspiration: Euphoria, Rose, FrenAI, Orbit (see prior research chat)

---

## Disclaimer

This document is a **product/engineering plan**. Indian criminal, IT, labour, and consumer laws are jurisdiction-specific. **Do not launch paid companion meetups without counsel sign-off** on T&Cs, category list, KYC, and marketing claims.
