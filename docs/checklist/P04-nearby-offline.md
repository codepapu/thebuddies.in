# P04 — Nearby + city pricing + offline public meetups

**Goal:** Approx Nearby discovery; city/S-band prices; safe **public** offline meets + SOS.  
**Exit when:** Verified companions appear by radius; meetup pin is public venue; SOS works.

---

## Must — maps / Nearby (locked stack)

- [x] OSM + Leaflet (no Google / Delhivery)
- [ ] Store companion **service-area** lat/long (not home GPS public)
- [ ] Seeker meetup pin (mall/gym/metro) per booking
- [ ] Nearby query by subscription radius (Silver 5 / Gold 10 / Platinum 15 / Diamond 25 / Business custom — confirm numbers)
- [ ] Cluster **approx** pins only
- [ ] Empty Nearby: expand radius one step + suggest upgrade
- [ ] Activity nearby (“gym partners near this gym”)
- [ ] Unverified excluded from Nearby
- [ ] Privacy: no exact home address on map

## Must — city & price segments

- [ ] City 1 config table
- [ ] Locality suggestions
- [ ] S1–S5 INR bands for City 1 (draft OK, locked later)
- [ ] Companion rate must stay inside unlocked S-bands
- [ ] UI shows “you earn after fee” placeholder (commission % draft)

## Must — offline meetup safety

- [ ] Default meetup = **public venue** only
- [ ] Ban private residence as meetup type (server reject)
- [ ] Check-in / check-out (“I’ve arrived” / “Session ended”)
- [ ] Optional coarse geo at check-in (public place)
- [ ] Share-trip / live location **only** during active booking + consent
- [ ] SOS button → trusted contacts + in-app alert
- [ ] Night curfew rule (configurable clock) for new offline meets
- [ ] Buffer time on calendar (e.g. 30 min before/after)
- [ ] Force majeure / illness cancel paths (per GAPS)

## Must — calendar / availability

- [ ] Weekly availability grid (companion)
- [ ] Vacation / pause mode (hide from search)
- [ ] Blackout dates
- [ ] Timezone IST only
- [ ] `.ics` download for booking

## Must — quality

- [ ] AuthZ: cannot read another user’s live location except consent window
- [ ] Semgrep clean
- [ ] Mobile + desktop map usable

## Added from coverage audit

- [ ] “Near me now” = online + available next 2h + within radius
- [ ] Nearby availability notifications (email/Telegram/in-app — no SMS)
- [ ] Locality boost config (+10–20% premium localities)
- [ ] Suggested rate UX (“Dinner · Koramangala · Gold → ₹X–₹Y”)
- [ ] Multi-city / visitor mode (Diamond/Business)
- [ ] Cross-city “cities I serve” on companion profile
- [ ] Food bill separate default on dinner bookings
- [ ] Airport meet-and-greet / temple-fair / event guest on **whitelist** only if public
- [ ] QR profile exchange (app profile, not phone number)
- [ ] Trust ladder: online completed sessions before first offline unlock (configurable)

## Second-pass (line-level — do not skip)

- [ ] First-meet rules: max **2h**, public place, daytime preferred
- [ ] Overnight window block (e.g. no new in-person **1am–5am**) in addition to night curfew
- [ ] Seeker **emergency / compassion cancel** (admin) — beside force majeure / illness
- [ ] Optional photo of meetup pin (never private address)
- [ ] Whitelist expansions (public + platonic only): library/coworking · language practice · photography walk · sports/court · pet walk in park · airport public meet-and-greet
- [ ] Still never: home cook, hotel, overnight, couple roleplay, “make my ex jealous” private stunts


## Triple-check before GitHub push

Do **not** push this phase's completion to GitHub until all three pass — even if every Must looks `[x]`.

- [ ] **Check 1 — code:** Must items match real API/UI/AuthZ (no false `[x]`)
- [ ] **Check 2 — checklist/docs + Postman:** Exit criteria + Semgrep 0 + AuthZ tests + **all phase APIs functionally tested** + Postman collection updated
- [ ] **Check 3 — fresh smoke / owner:** End-to-end on clean run; owner agrees phase closed

**Push allowed only when all three are `[x]`.** (Rule: `.cursor/rules/thebuddies-phase-gate.mdc`)

## OUT this phase

- [ ] ~~Full Silver→Business paywall enforcement~~ → P05 (radius may stub)  
- [ ] ~~UPI escrow~~ → P07  
- [ ] ~~GraphHopper turn-by-turn~~ later optional  
