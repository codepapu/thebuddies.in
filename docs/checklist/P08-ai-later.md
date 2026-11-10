# P08 — AI pack (later — after core works)

**Goal:** Optional AI icebreaker / chat / video-talk via **Ollama** — clearly labeled AI, not therapy.  
**Do not start** until human chat/calls and bookings are stable (P02–P03+).  
**Exit when:** AI features are opt-in, labeled, and cannot replace safety/moderation.

---

## Must — principles

- [ ] Every AI surface labeled **“AI — not a human, not a therapist”**
- [ ] No medical / “cure depression” claims
- [ ] Human report/block still works
- [ ] Opt-in only; default off
- [ ] Ollama (or self-hosted) — no forced paid OpenAI in v1 AI pack

## Must — features

- [ ] Soft icebreaker practice chat
- [ ] AI chat companion (platonic, SFW)
- [ ] AI assist on video call (talk coach) — optional
- [ ] Quiet-hours companion mode
- [ ] Optional AI assist for moderation (secondary to humans)

## Must — safety

- [ ] Crisis redirect (Tele-MANAS / iCall) on self-harm signals
- [ ] No sexual/romantic roleplay for hire
- [ ] Age 18+ still required
- [ ] Logs redacted; no training on private chats without consent policy

## Must — quality

- [ ] Feature flags per env
- [ ] Kill switch to disable AI globally
- [ ] Semgrep clean
- [ ] Docs updated (P-AI section)

## Added from coverage audit

- [ ] Stronger AI personas (clearly fictional / paid coin burn optional)
- [ ] AI video moderation / face blur assist (optional; human still primary)
- [ ] Practice “hi” icebreaker before first human booking (soft gate, not hard block)
- [ ] Rate-limit AI to control infra cost
- [ ] Separate retention policy for AI transcripts vs human chat
- [ ] No AI substituting admin verify or dispute decisions

## OUT forever

- [ ] Escort / intimate AI  
- [ ] Under-18 anything  
- [ ] Silent call recording  
- [ ] Cloning FRND / RentAFriend brands  
- [ ] AI as therapist / medical claims

## Triple-check before GitHub push

Do **not** push this phase's completion to GitHub until all three pass — even if every Must looks `[x]`.

- [ ] **Check 1 — code:** Must items match real API/UI/AuthZ (no false `[x]`)
- [ ] **Check 2 — checklist/docs + Postman:** Exit criteria + Semgrep 0 + AuthZ tests + **all phase APIs functionally tested** + Postman collection updated
- [ ] **Check 3 — fresh smoke / owner:** End-to-end on clean run; owner agrees phase closed

**Push allowed only when all three are `[x]`.** (Rule: `.cursor/rules/thebuddies-phase-gate.mdc`)

