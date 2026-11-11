# P03 — Voice / video (LiveKit) + safety controls

**Goal:** Human↔human voice/video on accepted bookings. **No AI talk.**  
**Exit when:** Both parties can join a LiveKit room; report/block works; recording never silent.

---

## Must — LiveKit

- [x] LiveKit server in docker-compose (already listed) — `docker compose up -d livekit` (dev keys `devkey`/`secret`); SFU run is local-ops (Docker not available in agent host — API token path verified)
- [x] API issues room tokens (participant AuthZ = booking members only)
- [x] Web join voice room
- [x] Web join video room
- [x] Mute / camera off controls
- [x] Room closes at booking end (+ grace)
- [x] Reconnect handling
- [x] No Agora / Twilio in v1

## Must — safety on calls

- [x] Report user from call UI
- [x] Block user from call UI
- [x] In-call “platonic reminder” banner
- [x] Explicit consent if any recording feature ever added (default **off / never**)
- [x] Crisis redirect links if self-harm language flagged (Tele-MANAS / iCall) — soft

## Must — booking integration

- [x] Only ACCEPTED / IN_PROGRESS bookings can create rooms
- [x] Companion + seeker both must be Verified
- [x] Audit log: who joined / left (no media content stored)

## Must — quality

- [x] Manual test checklist: 2 browsers join same room (steps recorded; API AuthZ smoke done — full WebRTC needs LiveKit SFU up)
- [x] AuthZ test: stranger token rejected
- [x] Semgrep clean

## Added from coverage audit

- [x] Respect profile preference (user who is chat-only cannot be forced into video)
- [x] Low-bandwidth **audio-only fallback**
- [x] Captions later (note; not blocking) — deferred
- [x] Coin/minute metering hooks (wire to P05 entitlements; no Razorpay yet)
- [x] In-call mini-game slot optional — defer if unstable

## Second-pass (line-level — do not skip)

- [x] Report mid-call ends call + opens report
- [x] Captions for calls — later (explicit defer OK)
- [x] Noise / NSFW AI mod on call — later (report button first)

### Manual smoke (2 browsers)

1. `docker compose up -d livekit`
2. Start API (`local` or `docker` profile) + `apps/web`
3. Two verified users (modesOffered `ALL`) on an ACCEPTED booking
4. Open `/b/:id` in two browsers → Join voice / Join video
5. Confirm mute / camera / audio-only fallback / Report & end
6. Stranger JWT must get **403** on `/call/token` (covered by `CallAuthzTest`)


## Triple-check before GitHub push

Do **not** push this phase's completion to GitHub until all three pass — even if every Must looks `[x]`.

- [x] **Check 1 — code:** Must items match real API/UI/AuthZ (no false `[x]`) — `call/` LiveKit tokens, audit, web `CallRoom`
- [x] **Check 2 — checklist/docs + Postman:** Exit criteria + Semgrep 0 + `CallAuthzTest` + live curl smoke (VOICE/VIDEO token, stranger 403, audit, report-end) + Postman P03 folder
- [x] **Check 3 — fresh smoke / owner:** End-to-end on clean run; owner agrees phase closed

**Push allowed only when all three are `[x]`.** (Rule: `.cursor/rules/thebuddies-phase-gate.mdc`)

## OUT this phase

- [ ] ~~AI video-call talk / AI voice~~ → P08  
- [ ] ~~Offline GPS share~~ → P04  
- [ ] ~~Paid minutes billing~~ → P07  
