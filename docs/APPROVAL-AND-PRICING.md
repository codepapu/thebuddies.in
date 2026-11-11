# The Buddies — Approval process + price segments + subscription

**Brand:** **The Buddies** · **`thebuddies.in`**  
**Status:** plan / understanding only — **DO NOT CODE** until owner says start.  
**Related:** [Build plan](./README.md) · [Features](./FEATURES-FROM-FRND-AND-RENTAFRIEND.md)

This doc answers: **what we approve**, **what we check**, **who sets price**, and **how subscription decides which price segment a user can use**.

**Gender equality (locked):** Women **and** men **and** all genders recognised under Indian law may be seekers **and** paid companions. Earnings, tiers (Silver→Business), segments (S1–S5), and approval do **not** favour one gender. Optional “prefer women companions” (or any prefer filter) is a **seeker safety/comfort choice**, never a platform rule that only one gender can earn.

---

## 1. Big idea (pricing)

| Who | What they control |
|-----|-------------------|
| **Platform (we)** | Define **price segments** (bands), min/max per activity + city, what each **subscription** unlocks |
| **Companion (user)** | Picks their rate **inside** the band allowed by their subscription + city + activity |
| **Seeker** | Sees list filtered by budget; pays coins / booking fee / subscription access |

So: user does **not** set any crazy price. They choose within **our** segment rules. Subscription decides **which segment tier** they belong to (and seekers which budgets they can unlock).

---

## 2. Price segments (we decide these)

Draft India metro bands (tune per city later). Amounts are **illustrative planning numbers**, not live market promises.

### 2.1 In-person activity partner (per hour, INR)

| Segment | Code | Typical hourly band | Who it fits | Example activities |
|---------|------|---------------------|-------------|--------------------|
| **Budget** | `S1` | ₹99 – ₹399 | Students, first-time, Tier-2 lean | Walk, study, gym (basic) |
| **Standard** | `S2` | ₹400 – ₹999 | Most Gen Z city users | Gym, café, movie, mall |
| **Plus** | `S3` | ₹1,000 – ₹1,999 | Working professionals | Dinner (public restaurant), event guest |
| **Premium** | `S4` | ₹2,000 – ₹3,499 | High willingness / featured companions | Dinner+, wedding guest, half-day outing |
| **Elite** | `S5` | ₹3,500 – ₹5,000 (cap) | Rare; needs Premium sub + high rating | Special events only |

**Hard platform caps:** never below city minimum; never above segment max; **S5** only if companion subscription + rating + admin flag allow.

### 2.2 Online (chat / voice / video) — coin priced

| Mode | Free tier | Coin spend (when economy on) |
|------|-----------|------------------------------|
| Text chat | Free (rate-limited) | Optional gift coins |
| Voice (per 15 min) | Limited free mins/day | Coins after free quota |
| Video (per 15 min) | Little or no free | Coins required |
| Rooms / Radio listen | Free | Speak / gifts = coins |

### 2.3 Activity-specific guidance (same segments, suggested default)

| Activity | Suggested default segment | Notes |
|----------|---------------------------|-------|
| Gym partner | S1–S2 | Often shorter sessions; gym entry fee separate (seeker pays own) |
| Dinner partner | S2–S3 | **Food bill separate** unless both agree; meetup = public restaurant only |
| Walk / jog | S1 | Low intensity |
| Study partner | S1–S2 | Library / public |
| Movie partner | S2 | Ticket separate |
| Mall / shopping | S1–S2 | |
| Event / wedding guest | S3–S4 | Longer duration; clear dress code in request |

**Rule:** platform shows “Recommended price for Gym in Bengaluru: ₹299–₹699”. Companion slides within allowed band.

---

## 3. Subscription plans (locked naming)

**Public plan names (same ladder for Seeker & Companion roles; entitlements differ by role):**

| Tier | Name | Role in ladder | Typical customer |
|------|------|----------------|------------------|
| Entry / Standard | **Silver** | Start here | Students, first-time, budget |
| Mid | **Gold** | Most Gen Z | Regular hangouts, gym, café |
| Upper | **Platinum** | Comfort + priority | Dinner, events, more requests |
| Top consumer | **Diamond** | High spend / VIP feel | Premium companions, instant book |
| Custom ultra | **Business** | Top rich / custom | Concierge, custom rates, multi-city, dedicated support |

**Launch rule (P05):** Verified users start on **Silver** entry entitlements (browse + limited books). Razorpay paid upgrade later (P07). Business = custom quote lead form only.

### 3.1 Map: Subscription → price segments (S1–S5)

| Subscription | May set / book up to | Badge | Highlights |
|--------------|----------------------|-------|------------|
| **Silver** | **S1–S2** | Silver | Entry/Standard; gym/walk/study/café; limited requests/week; basic chat + limited voice |
| **Gold** | **S1–S3** | Gold | Dinner + movie; more requests; coin bonus; featured *eligible* (queue) |
| **Platinum** | **S1–S4** | Platinum | Priority match; more video mins; higher request cap; better nearby radius |
| **Diamond** | **S1–S5** (S5 with rating gate) | Diamond | Instant Book unlock; VIP listing; max nearby + multi-area; priority support |
| **Business** | **Custom** (admin-negotiated band, can exceed S5 with contract) | Business | Top rich / corporate-style: custom SLA, multi-city packs, dedicated manager, white-glove onboarding, invoice, event staff packs |

Companion on **Silver** cannot set a ₹3,000 dinner rate — UI only allows S1–S2 slider.  
**Business** rates are **not** self-serve sliders only — sales/admin sets custom package.

### 3.2 Seeker vs Companion entitlements (same tier names)

| Tier | Seeker gets | Companion gets |
|------|-------------|----------------|
| **Silver** | Browse S1–S2; limited books; chat; limited voice; **Nearby** in home city (small radius) | Set S1–S2; few activities; limited inbound requests |
| **Gold** | Browse S1–S3; more books; coin bonus; wider **Nearby** | Set S1–S3; more activities; more requests |
| **Platinum** | Browse S1–S4; priority in match queue; video mins; city + adjoining areas | Set S1–S4; featured eligible; faster response badge boost |
| **Diamond** | All segments; Instant Book; VIP nearby + “tonight available”; multi-locality | Set through S5 (if rating OK); top of local feed; Instant Book receive |
| **Business** | Custom: multi-city, event desks, bulk hours, private shortlist, account manager | Custom: agency/multi-companion roster, custom rates, B2B payout, contract |

### 3.3 How we suggest tier + segment to a new user

Onboarding + vibe + city + “budget comfort” → recommend a plan:

1. Student / low budget → **Silver** + S1–S2  
2. Working Gen Z / gym + dinner → **Gold**  
3. Frequent events / higher spend → **Platinum**  
4. Wants VIP / instant / premium companions → **Diamond**  
5. HNIs, founders, agencies, film/event houses → **Business** (contact sales form → admin custom quote)

UI: “Based on your city and preferences, we suggest **Gold**. Nearby Gold companions for Gym in Indiranagar are ₹400–₹999.”

### 3.4 Location-wise pricing & suggestions (required)

Prices are **not one India number** — each **city** (and optionally **locality**) has its own S1–S5 table.

| Location feature | What we implement (plan) |
|------------------|--------------------------|
| **City price table** | Bengaluru / Hyderabad / Pune / Delhi-NCR / Mumbai each have own S1–S5 INR bands |
| **Locality boost** | Optional +10–20% in premium localities (e.g. Bandra, Indiranagar, Jubilee Hills) — config, not free-typed by user |
| **Suggested rate** | “For **Dinner partner · Koramangala · Gold tier**: suggested ₹799–₹1,299” |
| **Tier vs city** | Same Silver in Tier-2 city may use lower INR than Silver in Mumbai (city table drives numbers; tier drives which band index) |
| **Travel / cross-city** | Companion marks cities they serve; seeker filter “available in my city”; Diamond/Business can multi-city |
| **Event city override** | Business/Diamond can request “I’m visiting Goa this weekend” → show visitors + local companions |

Admin maintains: `City → Segment → min/max INR` and optional `Locality → multiplier`.

### 3.5 Nearby (required)

| Nearby capability | Plan rule |
|-------------------|-----------|
| **Nearby list** | Sort/filter companions by distance to seeker’s selected pin (mall/gym/metro) — **approximate**, not exact home GPS public |
| **“Near me now”** | Online + available in next 2h + within radius |
| **Availability notifications** | Seeker can watch a pin (+ activity); when a matching companion goes available within tier radius → **email + Telegram + in-app** (never SMS); favorites also notified; 60‑min cooldown |
| **Radius by subscription** | Silver e.g. 5 km · Gold 10 km · Platinum 15 km · Diamond 25 km · Business custom / city-wide |
| **Activity nearby** | “Gym partners near this gym pin” / “Dinner partners near this restaurant area” |
| **Map** | **OpenStreetMap + Leaflet (locked)**; show cluster pins of **approx area** only — no Google/Delhivery |
| **Privacy** | Companion shares **service areas** (localities), not home address; seeker shares meetup pin only when booking |
| **Empty nearby** | Expand radius one step + suggest next tier or adjacent locality |
| **Notifications** | “A Gold gym partner is available nearby in 1h” (email/Telegram/in-app — no SMS v1) |

### 3.6 Business tier (custom top) — detail

**Business** = not a fixed app price card only; it is a **custom contract**:

1. Lead form: company/person, cities, monthly hours, activities (events, dinners, staff accompaniment)  
2. Admin designs: rate card, SLA, number of seats, invoice GST  
3. Dashboard: multi-user seats (optional), shared shortlist, dedicated support channel  
4. Can include retainers (“20 hours/month companion desk”)  
5. Still **platonic + 18+ + public meet rules** — money does not unlock illegal categories  

---

## 3.7 Draft illustrative INR (tune per city — example Bengaluru metro)

| Tier unlocks | Example band access |
|--------------|---------------------|
| Silver | S1 ₹99–399 · S2 ₹400–999 |
| Gold | + S3 ₹1,000–1,999 |
| Platinum | + S4 ₹2,000–3,499 |
| Diamond | + S5 ₹3,500–5,000 |
| Business | Custom quote (e.g. event day packs ₹8,000+) |

Other cities: copy structure, change numbers in admin config.

---

## 4. Approval process (everything we check)

Approvals are **gates**. Nothing sensitive goes live without a pass.

### 4.1 Master approval flowchart

```
Signup (Email/Google/Telegram)
    → 18+ DOB check (auto block if <18)
    → Profile draft
    → Intention + vibe onboarding (auto score)
    → ID upload (manual admin)
    → Role: Seeker live (limited) / Companion pending
         │
         ├─ Companion: training quiz + activities + rate in band
         │      → Admin companion approval
         │      → Live (capped bookings)
         │
         └─ Seeker: can browse + chat sooner; in-person book after ID approve
```

### 4.2 Checklist A — Account / age

| Check | Auto / Manual | Fail action |
|-------|---------------|-------------|
| Email or Google or Telegram verified | Auto | Block login complete |
| DOB → age ≥ 18 | Auto | Reject account |
| “I am 18+” attestation logged | Auto | Required |
| Duplicate / ban evasion | Auto + manual | Ban |
| Soft vibe / intent score | Auto | Route + possible manual hold |
| **Unverified profile TTL** | Auto | **Auto-delete within 24 hours** if never marked **Verified** (see §4.2b) |

### 4.2b Auto-delete if not Verified within 24 hours (locked)

**Rule:** Any new profile that is **not** marked `verified = true` within **24 hours** of creation is **automatically deleted**.

| Item | Plan |
|------|------|
| **Clock starts** | Profile created (after signup + DOB gate) |
| **Must happen in 24h** | Admin or system sets status **Verified** |
| **What “Verified” means (v1)** | Login OK **and** ID/photo review **approved** (manual admin at ₹0) — optional: training quiz passed for Companion role |
| **Not enough alone** | Only email/Google/Telegram login ≠ Verified profile badge |
| **Reminders** | At ~6h and ~20h: email/Telegram/in-app “Complete verification or profile will be deleted” |
| **At 24h** | Job hard-deletes or anonymizes unverified profile + related drafts (bookings none yet); user may sign up again fresh |
| **If verified** | Keep forever until user deletes or ban; normal retention rules apply |
| **Grace** | None by default (strict 24h). Optional admin “extend 24h once” for edge cases |
| **Why** | Stops fake/abandoned profiles, spam, and unverified faces sitting in search |

Search / Nearby / rental lists show **Verified profiles only**. Unverified drafts are invisible to others until approved.

### 4.3 Checklist B — Identity (before offline / paid rental)

| Check | Auto / Manual | Fail action |
|-------|---------------|-------------|
| Photo / avatar guidelines (no NSFW) | Auto + manual | Reject photo |
| Government / college ID upload | Manual | Keep online-only only |
| Face roughly matches photo (spot check) | Manual | Reject / ask reupload |
| Name consistency | Manual | Flag |

### 4.4 Checklist C — Companion go-live

| Check | Auto / Manual | Fail action |
|-------|---------------|-------------|
| Profile complete (bio, city, languages, activities) | Auto | Cannot submit |
| Activities ⊆ whitelist only | Auto | Strip illegal categories |
| Rate inside subscription segment band | Auto | Block save |
| Boundary quiz passed | Auto | Retake |
| Platonic rules accepted | Auto | Cannot go live |
| Admin review of profile text/photos | Manual | Edit request / reject |
| First N bookings capped (e.g. 2/week) until rating ≥ X | Auto | Cap |

### 4.5 Checklist D — Seeker booking request (gym / dinner / etc.)

| Check | Auto / Manual | Fail action |
|-------|---------------|-------------|
| Activity on whitelist | Auto | Block |
| Meetup place looks public (restaurant/gym name, not “my flat”) | Auto keyword + manual if flagged | Block / ask change |
| Time not overnight window (e.g. block 1am–5am in-person) | Auto | Block or online-only |
| Seeker subscription allows that companion segment | Auto | Upsell upgrade |
| Companion available + accepts activity | Auto | Suggest others |
| Both not blocked / reported | Auto | Block |
| Chat/voice/video prefs compatible | Auto | Hide incompatible modes |
| Credits/coins/payment hold | Auto (later UPI escrow) | Cannot confirm |

### 4.6 Checklist E — During / after session

| Check | Auto / Manual | Fail action |
|-------|---------------|-------------|
| Session start/end confirm by both | Auto | Dispute queue |
| SOS / report during meet | Manual urgent | Ban + support |
| Review/comment submitted | Auto hold | — |
| Review toxicity / contact leak / sexual ask | Auto + manual | Reject review; warn user |
| Rating outliers / revenge reviews | Manual | Adjust / hide |
| Companion payout (when money on) | Auto after both confirm + no open report | Hold if report |

### 4.7 Checklist F — Subscription & price changes

| Check | Auto / Manual | Fail action |
|-------|---------------|-------------|
| Plan active / expired | Auto | Downgrade segment rights |
| If companion downgrades plan, rate auto-clamped into new max band | Auto | Notify companion |
| If rate above new max, bookings at old rate honor once then force update | Auto | Policy |
| Refund / chargeback | Manual | Freeze wallet |

### 4.8 Checklist G — Content & safety always-on

| Check | Auto / Manual | Fail action |
|-------|---------------|-------------|
| Chat keyword ban (sexual, escort, private home, drugs) | Auto | Warn → mute → ban |
| Profile bio same filters | Auto | Reject |
| Underage claim in chat | Auto + manual | Ban + report path |
| Harassment reports | Manual | Ban ladder |

---

## 5. Who approves what (roles)

| Role | Approves |
|------|----------|
| **System (auto)** | Age math, segment band, whitelist activity, subscription entitlements, keyword bans, caps |
| **Admin (you at ₹0)** | ID, companion go-live, featured, review publish, ban appeals, S5 elite flag |
| **Companion** | Accept/decline each booking (after platform approved the request shape) |
| **Seeker** | Confirm session end + review |

No companion goes to **Featured** or **S4+** without admin.

---

## 6. Price-setting UX (companion)

1. Choose plan: **Silver / Gold / Platinum / Diamond** (or apply **Business**)  
2. See unlocked segments (e.g. Gold = S1–S3)  
3. Select activity (Gym partner) + **city/locality** → see **location recommended range**  
4. Slider **only inside** allowed min–max for that city  
5. Optional: different rates per activity (gym cheaper than dinner)  
6. Save → if outside band: “Upgrade to **Platinum** to set dinner rates above ₹999 in Bengaluru”  
7. Seekers: filter by tier badge + “Nearby” + budget → list  

## 6b. Seeker discovery UX (location + nearby)

1. Set city (and optional locality / meetup pin)  
2. Toggle **Nearby** + radius (capped by subscription)  
3. Pick activity (Gym / Dinner / …)  
4. See suggested companions: distance · tier badge · rate · rating  
5. Upsell: “3 Diamond dinner partners are 2 km away — upgrade to book Instant”  

---

## 7. Money vs ₹0 launch

| Now (stub / ₹0 keys) | Later (funded + company entity) |
|----------|----------------|
| Segments + subscriptions exist as **logic + UI** | Live Razorpay for sub + coins |
| Closed-loop coins + **stub INR escrow** (P07) | Live UPI/cards + webhook + payouts |
| DigiLocker / SMS env-gated stubs | DigiLocker + Msg91/DLT when budgeted |
| Admin approval still fully required | Same |

Do **not** skip approval just because payments are stub credits / stub Razorpay.

---

## 8. Decisions still open (owner)

1. Final INR numbers per city for S1–S5?  
2. Free browse before Silver — yes/no?  
3. Dinner: always “bill separate” default — yes/no?  
4. Nearby default radii (5/10/15/25 km) — confirm?  
5. Business: self-serve request form only vs sales WhatsApp/email?  
6. Auto-publish reviews or always admin approve? (recommend **admin approve**)  

---

## 9. One-line summary

**Plans = Silver → Gold → Platinum → Diamond → Business (custom rich). Each plan unlocks price segments; city/locality sets the actual INR; Nearby shows people around the meetup pin with radius by tier; approvals still gate go-live.**
