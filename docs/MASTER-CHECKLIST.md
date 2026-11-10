# The Buddies — Master checklist

**Brand:** **The Buddies** · **`thebuddies.in`**  
**Status:** plan / understanding only — **DO NOT CODE** until owner says start.  
**Use:** Final “did we miss anything?” list. If it is not here or in linked docs, add it before build.

**Linked docs:** [Build plan](./README.md) · [Features](./FEATURES-FROM-FRND-AND-RENTAFRIEND.md) · [Approval & pricing](./APPROVAL-AND-PRICING.md) · [Gaps](./GAPS-AND-MISSING.md) · [Domain](./DOMAIN-NAME-IDEAS.md) · **[Phase checklists](./checklist/)**

---

## A. Already in plan (tick mentally)

### Product core
- [x] Brand **The Buddies** · domain **`thebuddies.in`**
- [x] Platonic companion marketplace (not escort/dating-for-sex)
- [x] 18+ only · India law frame
- [x] Gender equality — men, women, all genders seek **and** earn
- [x] Dual role: Seeker + Companion
- [x] Activity partners: gym, dinner (public), walk, study, movie, mall, event, temple/fair, etc.
- [x] Online: chat, voice, video by preference
- [x] FRND-like: rooms, radio, gifts, coins, games, languages (phased)
- [x] Rental: profiles, rates, requests, reviews, featured, premium
- [x] Coins + recharge UI + subscription
- [x] Plans: **Silver · Gold · Platinum · Diamond · Business**
- [x] Price segments S1–S5 · city/locality tables · Nearby by tier radius
- [x] Onboarding intent + soft vibe questions (DPDP-honest)
- [x] AI chat + AI video-call talk + icebreaker = **later (P-AI)**, not v1
- [x] Approvals + unverified **24h auto-delete**
- [x] Auth: Email OTP + Google + Telegram only (no SMS/call OTP)
- [x] ₹0 OSS architecture sketch
- [x] Cancel / no-show / dispute / escrow / tips / commission (in gaps)
- [x] SOS, share-trip, night curfew, two-way ratings, DPDP delete/export

---

## B. Second-pass — still easy to miss (NOW FILLED INTO PLAN)

### B1. Subscription lifecycle (beyond “have tiers”)
| Item | Rule |
|------|------|
| **Upgrade** | Immediate unlock of higher S-bands / Nearby radius |
| **Downgrade** | At period end (or immediate with rate clamp); active bookings honor old terms once |
| **Renewal** | Auto-renew when paid; email reminder 3 days before |
| **Cancel sub** | Keep benefits until period end; then Silver/free entitlements |
| **Failed sub payment** | Grace 3 days → downgrade |
| **Business contract** | Start/end dates, seats, custom SLA PDF, invoice cycle |
| **Proration** | Optional later; v1 = full month charge on upgrade |

### B2. Booking edge cases
| Item | Rule |
|------|------|
| **Force majeure** | Venue closed / severe weather / bandh → free cancel + full credit (admin or self-attest + evidence) |
| **Companion illness** | Free cancel with note; no strike if rare; pattern → review |
| **Seeker emergency** | Admin compassion cancel |
| **Double-book prevention** | Calendar lock; cannot accept overlapping slots |
| **Max bookings / day** | Companion config (e.g. max 3 in-person/day) — fatigue protection |
| **Max hours / week** | Soft cap warning (e.g. 20h) for companion wellbeing |
| **Seeker concurrent** | Max N open requests (by tier) |
| **Recurring book** | “Every Mon 7pm gym” — Diamond/Business or later; v1 = manual repeat |
| **Session packages** | “4× gym sessions / month” — Gold+ later |
| **Gift a session** | Buy credits for a friend email — later |
| **Dress code / notes** | Field on event/dinner request |
| **Dietary / fitness notes** | Optional on dinner/gym request (allergies, beginner gym) — not discrimination filters |
| **.ics / calendar file** | Download booking to phone calendar |
| **Rain check** | Reschedule once free if outdoor activity |

### B3. Profile & media
| Item | Rule |
|------|------|
| **Intro video / voice note** | Optional 15–30s; moderated; helps “real person” |
| **Photo gallery limit** | e.g. max 6; reverse-image / duplicate check later |
| **Display name** | First name + last initial (privacy default) |
| **Skills / interest tags** | Chess, photography, cricket — for match, not caste/religion filters |
| **No religion / caste filters** | Do **not** implement (discrimination / harm risk) |
| **No appearance score filters** | No height/body “requirements” marketplace — event dress note only |
| **Portfolio link** | Optional; no off-platform payment asks |
| **Profile completeness %** | UI meter; required fields before submit-to-verify |
| **24h countdown** | Visible “Verify within Xh or profile deleted” |

### B4. Chat / safety extras
| Item | Rule |
|------|------|
| **Voice notes** | Allowed; size/time limit; moderated |
| **Screenshot warning** | Soft banner: don’t share private chats |
| **Captcha / bot check** | After N failed OTP or spam signals |
| **Device / ban evasion** | Fingerprint-ish signals + email domain checks (best effort) |
| **Shadow ban** | Soft limit visibility for suspected abuse before hard ban |
| **Ban appeal** | Form → admin; one appeal |
| **Auto-reply / busy** | Companion “in session — back at …” |
| **Last seen** | On/off privacy toggle |
| **Translate chat** | Later (Indic); not v1 |

### B5. Money / India compliance extras
| Item | Rule |
|------|------|
| **Coins = closed-loop wallet** | Not withdrawable cash (like FRND coins); follow prepaid / PPI spirit when funded — CA/lawyer |
| **Payout KYC** | PAN + bank/UPI verify before first real payout |
| **Penny-drop / penny test** | Bank account check when funded |
| **Min payout** | e.g. ₹500 threshold |
| **Platform = marketplace not employer** | Clear in T&Cs; companions are independent |
| **Surge / festival demand** | Notify “high demand”; **no silent price gouge** beyond published city bands |
| **Loyalty** | Optional points → coin bonus (not a third confusing currency in v1) |

### B6. Legal pages pack (must exist before public URL)
| Page | Required |
|------|----------|
| Terms of Service | Yes |
| Privacy Policy (DPDP) | Yes |
| Community / Platonic Guidelines | Yes |
| Refund & Cancellation | Yes |
| Cookie notice (web) | Yes |
| Grievance redressal | When public |
| Companion Code of Conduct | Yes |
| Seeker Code of Conduct | Yes |
| AI disclosure | When P-AI ships: label AI chat/video as AI, not human/therapist |
| Shipping N/A | — |

### B7. Growth / launch ops
| Item | Rule |
|------|------|
| **City waitlist** | Email capture before launch in new city |
| **Campus ambassador** | Separate lightweight dashboard / codes |
| **Influencer / promo codes** | Admin-issued |
| **Demo profiles** | Labeled DEMO; removed when real supply exists |
| **SEO city landing** | “Gym partner in Bengaluru” — later marketing site |
| **Press / FAQ “Is this dating?”** | Clear platonic answer |
| **Success stories** | Only with written consent |
| **Status / downtime page** | Simple when hosted |

### B8. Accessibility & inclusion
| Item | Rule |
|------|------|
| **PwD-friendly tags** | Optional companion “wheelchair-accessible meetups” / seeker needs — respectful, opt-in |
| **Captions** | Later for calls |
| **Large font / contrast** | Web basics |
| **Reduce motion** | Respect prefers-reduced-motion |
| **Languages** | Hindi + English UI; more vernacular phased |

### B9. Tech / security extras
| Item | Rule |
|------|------|
| **Terms version accept** | Re-accept on major policy change |
| **Force refresh / maintenance mode** | Admin flag |
| **Feature kill switches** | Per city: offline off, video off, Business only |
| **Backup retention** | Define days |
| **Secrets** | Env vars; never commit OTP SMTP passwords |
| **PWA install** | Before Play Store |
| **Deep links** | ` /c/:id ` share profile; ` /b/:id ` booking |
| **QR profile** | Optional for in-person exchange of app profile (not phone) |
| **Low-bandwidth call mode** | Audio-only fallback |
| **Bug report + feedback widget** | In-app |
| **What’s new** | Changelog for users |

### B10. Ranking fairness
| Item | Rule |
|------|------|
| **Organic + subscription** | Paid Featured labeled; cannot hide ads as organic |
| **New companion boost** | Short time-boxed, then quality wins |
| **No pay-only burial** | Silver companions still discoverable in S1–S2 Nearby |

---

## C. Explicitly out of scope (do not “miss” by accident — we refuse these)

- Escort / sexual / overnight / private home intimacy  
- Under-18 anything  
- SMS / flash-call OTP in v1  
- Caste / religion matching filters  
- Body/height marketplace filters  
- Clinical therapy / “cure depression” claims  
- Silent call recording  
- Cloning FRND or RentAFriend brand names  
- Guaranteed income promises  

---

## D. Owner decisions still open (only these block “complete plan”)

1. City 1 for launch  
2. Brand — **locked: The Buddies / thebuddies.in** (done)  
3. Exact INR tables per city  
4. Commission %  
5. Free browse before Silver?  
6. Nearby radii numbers  
7. Night curfew clock  
8. Instant Book from which tier (Diamond only?)  
9. Tips on in v1?  
10. Supply: campus vs open  

Everything else has a **default rule** in the docs — change only if you disagree.

---

## E. Confidence statement

For an India Gen Z **platonic companion + FRND-style social + rental booking** product at ₹0 auth constraints, the plan set is now **coverage-complete for planning**: core product, money, trust, gender equality, tiers, nearby, 24h verify delete, lifecycle, legal pack, and second-pass edge cases above.

**Still not done (by design):** code, real lawyer sign-off, live INR market research, real UPI.

When you say **start development**, implement from P0 in `GAPS-AND-MISSING.md` + auth + verify-24h + Silver→Business entitlements first.
