# Functional matrix — API / UI → journey

Every **shipped Must** surface must appear in a journey. Mark Status when signed off.

| Surface | Examples | Journey | Status |
|---------|----------|---------|--------|
| Auth email OTP | `/auth/email/*` | J01, J20 | Todo |
| Auth Google / Telegram | `/auth/providers`, `/auth/telegram` | J20 | Todo |
| Profile /me | PUT/GET me, vibe, media, quiz, background | J01–J06, J20 | Todo |
| Sessions revoke-all | `/me/sessions*` | J20 | Todo |
| 24h verify + admin | submit, pending, verify, reject, extend | J02, J14 | Todo |
| Companions directory | `/companions` | J03–J06, J17 | Todo |
| Booking lifecycle | create accept decline cancel start complete | J11, J16 | Todo |
| Booking edges | end-early, no-show, reschedule, overtime | J16 | Todo |
| Chat messages + read | `/bookings/{id}/messages*` | J11, J22, **J23** | Todo |
| Chat contact leak + NSFW block | `ContactLeakDetector` + `ContentKeywordFilter` | **J23**, J22 | Todo |
| Call LiveKit | `/call/token`, events, report-end | J11, REALTIME, **J23** | Todo |
| Call contact/NSFW banners + report reasons | token `safetyRules`, NSFW_NUDITY, CONTACT_SHARE | **J23** | Todo |
| In-call text scan | eventType `IN_CALL_TEXT` | **J23**, R19 | Todo |
| Nearby + watches | `/nearby`, `/me/nearby-watches` | J07–J09, J17 | Todo |
| Offline safety | check-in/out, share-trip, live, SOS, contacts | J12, REALTIME | Todo |
| Availability | grid, blackouts, vacation | J17 | Todo |
| Cities / suggest-rate | `/cities*` | J17 | Todo |
| ICS + QR | `/bookings/{id}/ics`, `/me/qr` | J17 | Todo |
| Social | block, report, favorites, icebreakers, presence, notifications | J17, J22 | Todo |
| Billing plans/wallet | plans, change-plan, cancel, wallet, caps, tips, earnings calc | J07–J10, J19 | Todo |
| Admin billing | grant coins, set sub, S5, featured, payment-failed job | J14, J19 | Todo |
| Business lead | `/billing/business-leads` | J10 | Todo |
| Payments INR | booking pay, confirm, webhook, tips, invoices, digilocker, SMS stub, caps | J12, J19 | Todo |
| Payouts | KYC, request, statement, tax.csv | J12 | Todo |
| Escrow / dual checkout | escrow view, checkout release | J12 | Todo |
| Trust ratings/disputes | ratings, disputes, peer | J13, J18 | Todo |
| DPDP | export, delete | J18 | Todo |
| Support / promo / feedback | tickets, ban-appeal, promo redeem, feedback, device | J18 | Todo |
| Public trust | help, status, waitlist, legal-index, changelog | J18, J21 | Todo |
| Admin trust | reports, warn/suspend/shadow, flags, promo, analytics, audit | J14, J21 | Todo |
| Kill switches / maintenance | admin flags | J21 | Todo |
| Legal web pages | `/legal/*` | J18 | Todo |
| Money / billing / trust / help UI | `/money` `/billing` `/trust` `/help` `/status` | J12, J18, J19 | Todo |
| AI (P08) | — | N/A until P08 | N/A |
| Rooms / radio / games | deferred | N/A | N/A |

**Unmapped target:** 0 for shipped Must rows.
