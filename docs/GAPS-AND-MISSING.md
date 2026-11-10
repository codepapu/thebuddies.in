# The Buddies — Gaps & missing pieces

**Brand:** **The Buddies** · **`thebuddies.in`**  
**Status:** plan / understanding only — **DO NOT CODE** until owner says start.  
**Purpose:** Everything easy to miss after FRND + rental + pricing + approval.  
**Related:** [Build plan](./README.md) · [Features](./FEATURES-FROM-FRND-AND-RENTAFRIEND.md) · [Approval & pricing](./APPROVAL-AND-PRICING.md)

---

## Already covered (do not forget we have these)

Login (email/Google/Telegram) · 18+ · platonic whitelist · gym/dinner/etc activity partners · FRND chat/voice/video/rooms/coins · rental profiles/bookings/reviews · **Silver→Gold→Platinum→Diamond→Business** · S1–S5 + city/Nearby · gender equality earn · 24h unverified auto-delete · admin approval · soft vibe onboarding · **AI chat/video talk = later** · ₹0 OSS stack.

**Second-pass master list:** [`MASTER-CHECKLIST.md`](./MASTER-CHECKLIST.md) (sub lifecycle, force majeure, packages, legal pack, wallet/PPI, ranking fairness, …).

---

## GAP 1 — Booking lifecycle (was thin)

| Missing piece | Why it matters | Plan rule |
|---------------|----------------|-----------|
| **Request vs Instant Book** | Companions need control | Default = **Request to book**; Instant Book for **Diamond+** (and high rating) — see subscription doc |
| **Accept / decline SLA** | Seekers hate waiting | Auto-cancel if companion doesn’t respond in **2 hours** (configurable); suggest 3 alternates |
| **Reschedule** | Life happens | Either party can propose new time once; other must accept; keep same price segment |
| **Cancel windows** | Fairness | Free cancel ≥ **12h** before; **50% credit** if 3–12h; **no refund** &lt;3h except safety emergency (admin) |
| **No-show — companion** | Trust | Full refund/credit to seeker; companion strike; 3 strikes → suspend |
| **No-show — seeker** | Companion time lost | Companion gets partial credit (e.g. 50–100% of hour); seeker strike |
| **Evidence for no-show** | Disputes | Chat timestamps + optional meetup check-in; photo of venue pin optional |
| **Check-in / check-out** | Proof of meet | Both tap “I’ve arrived” / “Session ended”; optional coarse geo (public place only) |
| **Overtime** | Dinner runs long | After booked end, prompt “extend 30/60 min?” at pro-rata rate; both must accept |
| **Buffer time** | Travel | Calendar blocks 30 min before/after each in-person booking |
| **Duration packages** | Dinner ≠ 1 hour always | Presets: 1h / 2h / 3h / half-day (event); price = hourly × hours inside segment rules |
| **Waitlist** | Popular companions | If declined/full, join waitlist for that slot |
| **Alternate match** | Drop-off | On decline, auto-offer similar profiles (same activity, segment, city) |

---

## GAP 2 — Money, fees, escrow (beyond “coins + sub”)

| Missing piece | Plan rule |
|---------------|-----------|
| **Platform commission** | e.g. **15–20%** of booking (decide later); show “You earn ₹X after fee” to companion |
| **Escrow hold** | Seeker pays → hold → release after both check-out **or** auto-release in **72h** if no dispute |
| **Dispute freezes payout** | Open dispute → money stays held until admin decision |
| **Tips** | Optional after session; 100% to companion (or small fee); not in segment band |
| **Who pays restaurant/gym/tickets** | Default **each pays own**; optional “seeker treats” flag on request (must be explicit) |
| **Taxes** | GST/TDS notes for later CA; invoice PDF when paid |
| **Chargebacks** | Freeze account; reverse credits; manual review |
| **Failed payment retry** | Keep booking “pending payment” 15 min then drop |
| **Promo / launch credits** | Admin can gift credits; cannot withdraw as cash |
| **Referral** | Invite code → both get credits after first completed booking |
| **Spending limits** | Optional daily/weekly coin spend cap (anti-addiction / parental peace for young adults) |
| **Companion payout schedule** | Instant (paid) vs weekly batch; bank/UPI KYC when funded |
| **Currency** | INR only for India v1 |

---

## GAP 3 — Disputes, refunds, support

| Missing piece | Plan rule |
|---------------|-----------|
| **In-app dispute flow** | Reason codes: no-show, late, unsafe, wrong person, quality, payment, other + evidence upload |
| **Peer resolve window** | 24–48h chat inside dispute thread |
| **Admin SLA** | Aim decide in 72h (solo ops: best effort + honest status) |
| **Outcomes** | Full refund / partial / no refund / ban / warning |
| **Help Center** | FAQ: safety, how booking works, coins, cancel, platonic rules |
| **Support ticket** | Email + in-app; grievance officer contact (IT Rules) when public |
| **Crisis redirect** | If user expresses self-harm: show Tele-MANAS / iCall links — **not** AI therapy |

---

## GAP 4 — Calendar, availability, discovery

| Missing piece | Plan rule |
|---------------|-----------|
| **Weekly availability grid** | Companion sets free slots per day |
| **Vacation / pause mode** | Hide from search; keep profile |
| **Blackout dates** | Festivals, exams |
| **Timezone** | IST only v1 |
| **Search & sort** | City, activity, segment/price, rating, response time, distance, “online now”, language, gender pref |
| **Map view** | Approximate area only (privacy) — OpenStreetMap; not exact home |
| **Nearby by subscription** | Silver→Diamond radii; Business city-wide/custom — see APPROVAL-AND-PRICING §3.5 |
| **Location-wise rate suggest** | Per city (+ locality) recommended INR for activity + tier |
| **Favorites / shortlist** | Seeker saves companions |
| **Recently viewed** | Quick rebook |
| **Repeat book** | One-tap request same activity with past companion |
| **Matching score** | Show simple “why recommended” (language, activity, vibe tags) — no black-box fear |
| **Cold start** | Seed campus ambassadors; admin “verified starter” badge; boost new companions briefly |

---

## GAP 5 — Trust, safety, women & Gen Z (extra)

| Missing piece | Plan rule |
|---------------|-----------|
| **Two-way ratings** | Companions also rate seekers (punctuality, respect); bad seeker scores limit booking |
| **Response-time badge** | “Usually replies in &lt;30 min” |
| **Verification badge taxonomy** | Email ✓ · Google ✓ · ID ✓ · Training ✓ · Face match ✓ (later) |
| **Share trip** | Send live session link to trusted contact (read-only status) |
| **SOS** | Big button → notify trusted contacts + admin; optional local emergency numbers UI |
| **Safe-word / end session** | Either party can end early; reason logged |
| **Off-platform leak detection** | Flag phone numbers, WhatsApp, Instagram, “pay outside” in chat |
| **Photo of meetup pin** | Optional; never private address |
| **Women-prefer mode** | Optional seeker filter for comfort/safety — **does not** block men from earning or listing |
| **Gender equality earn** | Locked: men & all genders earn same pathways as women; no gender-based payout or tier lockout; copy/compliance with Indian equality norms |
| **Night curfew for in-person** | No new in-person starts after e.g. **9:00 PM** (city config); online OK |
| **First meet rules** | First in-person = max 2h, public place, daytime preferred |
| **Block & report reasons** | Structured; block removes from lists both ways |
| **Fake profile reporting reward** | Optional credits for confirmed fakes (anti-abuse carefully) |

---

## GAP 6 — Profiles, identity, privacy (DPDP)

| Missing piece | Plan rule |
|---------------|-----------|
| **Account deletion** | In-app delete; wipe PII within policy window; keep anonymized fraud signals |
| **Unverified 24h auto-delete** | Locked: if profile not marked Verified within 24h → auto-delete; only Verified in search/Nearby (APPROVAL §4.2b) |
| **Data download** | Export my data (DPDP expectation) |
| **Consent logs** | 18+, marketing, vibe analysis personalization — stored |
| **Hide / ghost mode** | Appear offline; only favorites can see |
| **Photo controls** | Public / members-only / after-match |
| **Mask phone forever in v1** | In-app only (aligned with no SMS verify) |
| **Session security** | Logout all devices; show active sessions |
| **Minor detection** | If chat implies under 18 → freeze + review |
| **Privacy policy + T&Cs + Community guidelines + Refund/Cancel policy** | Must exist before public launch (even ₹0) |

---

## GAP 7 — Chat / calls quality (beyond “have chat”)

| Missing piece | Plan rule |
|---------------|-----------|
| **Read receipts / typing** | Optional; respect privacy toggle |
| **Media in chat** | Images moderated; no docs with ID; size limit |
| **Call reconnect** | Network drop → rejoin same room 5 min |
| **Mute / camera off** | Standard controls |
| **Report mid-call** | Ends call + opens report |
| **Recording** | **Off by default**; never silent-record; if ever allowed = explicit both-consent (legal review) |
| **Noise / NSFW AI mod** | Later; start with report button |
| **Rate limit spam** | Max new chats/day on Free |

---

## GAP 8 — Social rooms / FRND extras (operational gaps)

| Missing piece | Plan rule |
|---------------|-----------|
| **Host / RJ application** | Separate approval + training |
| **Room rules pinned** | Platonic + language |
| **Kick / mute by host** | With appeal |
| **Gift → host earnings ledger** | Transparent conversion (like Yellow Roses) |
| **Blind match cooldown** | Avoid harassment loops |
| **Games OSS pick** | Start with **one** simple game; don’t boil ocean |

---

## GAP 9 — Onboarding / psych layer (complete)

| Missing piece | Plan rule |
|---------------|-----------|
| **Re-take vibe quiz** | Every 90 days or after major preference change |
| **Explain routing** | Soft copy: “We personalize matches from your answers” (Privacy Policy linked) |
| **Safety hold** | High risk score → ID required before any chat |
| **Companion fitness gate** | Low boundary score → cannot enable Companion role |
| **No clinical labels** | Never show “depression score”; only internal routing tags |

---

## GAP 10 — Admin / ops (solo → small team)

| Missing piece | Plan rule |
|---------------|-----------|
| **Admin dashboard** | Users, IDs queue, bookings, disputes, reviews, reports, coin ledger, segment config |
| **Audit log** | Who approved what |
| **Feature flags** | Turn offline meets off city-wide kill switch |
| **Metrics** | Funnel: signup → ID → first chat → first book → complete → repeat |
| **Content CMS** | Help articles, city launch notes |
| **Seed data** | Demo companions for empty city (clearly labeled demo until real) |

---

## GAP 11 — Notifications (no SMS)

| Channel | Use |
|---------|-----|
| **In-app** | All events |
| **Email** | OTP, booking confirm, reminders, disputes |
| **Telegram bot** | Optional booking reminders if linked |
| **Web push / FCM** | When PWA/Android later |
| **SMS** | Only after funded — never v1 |

Reminders: T−24h, T−2h, T−30m for in-person.

---

## GAP 12 — Legal / brand / store (pre-launch)

| Missing piece | Plan rule |
|---------------|-----------|
| **Company entity** | Needed before real UPI |
| **Grievance officer** | Named when public |
| **Trademark** | Do not copy “FRND” / “RentAFriend” branding |
| **Play Store / App Store** | Safety questionnaire; 18+ rating; later — web first |
| **Insurance disclaimer** | Platform is marketplace not employer; no liability for third-party venues |
| **Accessibility** | Large tap targets; captions later; WCAG-ish web |

---

## GAP 13 — Extra activity types people will ask for

Add to whitelist only if public + platonic:

- Temple / fair / exhibition partner  
- Airport **public meet-and-greet** (arrivals hall) — not ride in private car alone as “service”  
- Library / coworking partner  
- Language practice partner  
- Photography **walk in public** (tourist photos — not private shoots)  
- Sports (badminton court booking — court fees separate)  
- Pet walk in park (if both OK)  

Still **never:** home cook, hotel, overnight, couple roleplay, “make my ex jealous” private stunts without clear public platonic framing.

---

## GAP 14 — Growth / retention (product)

| Missing piece | Plan rule |
|---------------|-----------|
| **Streaks / badges** | Soft gamification (sessions completed) — not addictive dark patterns |
| **Weekly “people near you free to chat”** | Online tab |
| **Post-session “book again?”** | |
| **Companion quality school** | Short tips after low ratings |
| **NPS micro-survey** | After session: felt safe? Y/N |

---

## GAP 15 — Technical non-functionals (easy to miss)

| Missing piece | Plan rule |
|---------------|-----------|
| **Rate limiting / abuse** | Auth, chat, booking APIs |
| **Backup & restore** | Postgres dumps |
| **Logging without leaking OTP/PII** | |
| **Image virus / NSFW scan** | Later; manual first |
| **Multi-city config** | City table: curfew, min price, languages |
| **i18n** | Hindi + English strings from day 1 structure |
| **PWA** | Installable web before Play Store |
| **Offline graceful** | “You’re offline” on booking actions |

---

## Priority fill order (when building starts — not now)

1. **P0 gaps:** cancel/no-show, dispute stub, two-way rating, availability calendar, legal pages, notifications email, check-in/out, commission display, night curfew  
2. **P1:** escrow rules, tips, favorites, waitlist, share-trip/SOS, off-platform leak detect  
3. **P2:** rooms ops, gifts ledger, referral, map approx, host RJ  
4. **P3:** insurance partners, DigiLocker, SMS  

---

## Owner quick decisions (to close remaining gaps)

1. Commission %?  
2. Free-cancel window hours?  
3. Night curfew clock?  
4. Instant Book allowed in v1 or request-only?  
5. Tips on/off in v1?  
6. Demo seed profiles OK in empty city?  

---

## One-line summary

Beyond FRND + rental + pricing, a real marketplace also needs **cancel/no-show/dispute/escrow**, **calendar + search**, **two-way trust**, **SOS/share-trip**, **legal pages + DPDP delete**, **notifications without SMS**, **clear “who pays the bill”**, and **admin kill switches** — all listed here; **second-pass extras** live in [`MASTER-CHECKLIST.md`](./MASTER-CHECKLIST.md).
