# P04 — Nearby + city pricing + offline public meetups

**Goal:** Approx Nearby discovery; city/S-band prices; safe **public** offline meets + SOS.  
**Exit when:** Verified companions appear by radius; meetup pin is public venue; SOS works.

---

## Must — maps / Nearby (locked stack)

- [x] OSM + Leaflet (no Google / Delhivery)
- [x] Store companion **service-area** lat/long (not home GPS public)
- [x] Seeker meetup pin (mall/gym/metro) per booking
- [x] Nearby query by subscription radius (Silver 5 / Gold 10 / Platinum 15 / Diamond 25 / Business custom — confirmed)
- [x] Cluster **approx** pins only
- [x] Empty Nearby: expand radius one step + suggest upgrade
- [x] Activity nearby (“gym partners near this gym”)
- [x] Unverified excluded from Nearby
- [x] Privacy: no exact home address on map

## Must — city & price segments

- [x] City 1 config table
- [x] Locality suggestions
- [x] S1–S5 INR bands for City 1 (draft OK, locked later)
- [x] Companion rate must stay inside unlocked S-bands
- [x] UI shows “you earn after fee” placeholder (commission % draft)

## Must — offline meetup safety

- [x] Default meetup = **public venue** only
- [x] Ban private residence as meetup type (server reject)
- [x] Check-in / check-out (“I’ve arrived” / “Session ended”)
- [x] Optional coarse geo at check-in (public place)
- [x] Share-trip / live location **only** during active booking + consent
- [x] SOS button → trusted contacts + in-app alert
- [x] Night curfew rule (configurable clock) for new offline meets
- [x] Buffer time on calendar (e.g. 30 min before/after)
- [x] Force majeure / illness cancel paths (per GAPS)

## Must — calendar / availability

- [x] Weekly availability grid (companion)
- [x] Vacation / pause mode (hide from search)
- [x] Blackout dates
- [x] Timezone IST only
- [x] `.ics` download for booking

## Must — quality

- [x] AuthZ: cannot read another user’s live location except consent window
- [x] Semgrep clean
- [x] Mobile + desktop map usable

## Added from coverage audit

- [x] “Near me now” = online + available next 2h + within radius
- [x] Nearby availability notifications (email/Telegram/in-app — no SMS)
- [x] Locality boost config (+10–20% premium localities)
- [x] Suggested rate UX (“Dinner · Koramangala · Gold → ₹X–₹Y”)
- [x] Multi-city / visitor mode (Diamond/Business)
- [x] Cross-city “cities I serve” on companion profile
- [x] Food bill separate default on dinner bookings
- [x] Airport meet-and-greet / temple-fair / event guest on **whitelist** only if public
- [x] QR profile exchange (app profile, not phone number)
- [x] Trust ladder: online completed sessions before first offline unlock (configurable)

## Second-pass (line-level — do not skip)

- [x] First-meet rules: max **2h**, public place, daytime preferred
- [x] Overnight window block (e.g. no new in-person **1am–5am**) in addition to night curfew
- [x] Seeker **emergency / compassion cancel** (admin) — beside force majeure / illness
- [x] Optional photo of meetup pin (never private address)
- [x] Whitelist expansions (public + platonic only): library/coworking · language practice · photography walk · sports/court · pet walk in park · airport public meet-and-greet
- [x] Still never: home cook, hotel, overnight, couple roleplay, “make my ex jealous” private stunts


## Triple-check before GitHub push

Do **not** push this phase's completion to GitHub until all three pass — even if every Must looks `[x]`.

- [x] **Check 1 — code:** Must items match real API/UI/AuthZ (no false `[x]`) — Nearby radii + approx pins, city/S-bands, offline public venue + SOS AuthZ, availability grid, watches → email/Telegram/in-app
- [x] **Check 2 — checklist/docs + Postman:** Exit criteria + Semgrep 0 + AuthZ tests (`NearbyAuthzTest`) + **all phase APIs functionally tested** + Postman P04 folder includes nearby-watches + presence
- [x] **Check 3 — fresh smoke / owner:** Live smoke 2026-11-11 — Nearby, city bands, watch+notify, trust-ladder online→offline booking, live-location 403 stranger, HOME 400, SOS, QR; owner asked to complete/close P04

**Push allowed only when all three are `[x]`.** (Rule: `.cursor/rules/thebuddies-phase-gate.mdc`)

## OUT this phase

- [ ] ~~Full Silver→Business paywall enforcement~~ → P05 (radius may stub)  
- [ ] ~~UPI escrow~~ → P07  
- [ ] ~~GraphHopper turn-by-turn~~ later optional  
