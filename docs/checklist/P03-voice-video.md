# P03 — Voice / video (LiveKit) + safety controls

**Goal:** Human↔human voice/video on accepted bookings. **No AI talk.**  
**Exit when:** Both parties can join a LiveKit room; report/block works; recording never silent.

---

## Must — LiveKit

- [ ] LiveKit server in docker-compose (already listed) **running**
- [ ] API issues room tokens (participant AuthZ = booking members only)
- [ ] Web join voice room
- [ ] Web join video room
- [ ] Mute / camera off controls
- [ ] Room closes at booking end (+ grace)
- [ ] Reconnect handling
- [ ] No Agora / Twilio in v1

## Must — safety on calls

- [ ] Report user from call UI
- [ ] Block user from call UI
- [ ] In-call “platonic reminder” banner
- [ ] Explicit consent if any recording feature ever added (default **off / never**)
- [ ] Crisis redirect links if self-harm language flagged (Tele-MANAS / iCall) — soft

## Must — booking integration

- [ ] Only ACCEPTED / IN_PROGRESS bookings can create rooms
- [ ] Companion + seeker both must be Verified
- [ ] Audit log: who joined / left (no media content stored)

## Must — quality

- [ ] Manual test checklist: 2 browsers join same room
- [ ] AuthZ test: stranger token rejected
- [ ] Semgrep clean

## Added from coverage audit

- [ ] Respect profile preference (user who is chat-only cannot be forced into video)
- [ ] Low-bandwidth **audio-only fallback**
- [ ] Captions later (note; not blocking)
- [ ] Coin/minute metering hooks (wire to P05 entitlements; no Razorpay yet)
- [ ] In-call mini-game slot optional — defer if unstable

## Second-pass (line-level — do not skip)

- [ ] Report mid-call ends call + opens report
- [ ] Captions for calls — later (explicit defer OK)
- [ ] Noise / NSFW AI mod on call — later (report button first)


## Triple-check before GitHub push

Do **not** push this phase's completion to GitHub until all three pass — even if every Must looks `[x]`.

- [ ] **Check 1 — code:** Must items match real API/UI/AuthZ (no false `[x]`)
- [ ] **Check 2 — checklist/docs + Postman:** Exit criteria + Semgrep 0 + AuthZ tests + **all phase APIs functionally tested** + Postman collection updated
- [ ] **Check 3 — fresh smoke / owner:** End-to-end on clean run; owner agrees phase closed

**Push allowed only when all three are `[x]`.** (Rule: `.cursor/rules/thebuddies-phase-gate.mdc`)

## OUT this phase

- [ ] ~~AI video-call talk / AI voice~~ → P08  
- [ ] ~~Offline GPS share~~ → P04  
- [ ] ~~Paid minutes billing~~ → P07  
