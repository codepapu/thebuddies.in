# Notion sign-off boards

Import [`notion-import.csv`](./notion-import.csv) **or** copy boards below.  
**Legend:** Todo · Pass · Fail · Blocked · N/A

---

## Board A — Identity & verify

| Journey | Case | Gender | Status | SignedBy | Date | Build | Notes |
|---------|------|--------|--------|----------|------|-------|-------|
| J01 | New signup OTP + 18+ | F | Todo | | | | |
| J01 | New signup OTP + 18+ | M | Todo | | | | |
| J02 | Unverified product blocked | F | Todo | | | | |
| J02 | Unverified product blocked | M | Todo | | | | |
| J02 | 24h reminder / extend / cleanup | Any | Todo | | | | |
| J03 | Female seeker verified Silver | F | Todo | | | | |
| J04 | Male seeker verified Silver | M | Todo | | | | |
| J14 | Admin verify F+M | Admin | Todo | | | | |
| J20 | Providers + revoke-all sessions | F+M | Todo | | | | |

## Board B — Companion earn parity

| Journey | Case | Gender | Status | SignedBy | Date | Build | Notes |
|---------|------|--------|--------|----------|------|-------|-------|
| J05 | Female companion Silver earn | F | Todo | | | | |
| J06 | Male companion Silver earn | M | Todo | | | | |
| J15 | Prefer filter ≠ earn ban | F seeker | Todo | | | | |

## Board C — Subscription ladder

| Journey | Tier path | Status | SignedBy | Date | Build | Notes |
|---------|-----------|--------|----------|------|-------|-------|
| J03/J04 | Silver default | Todo | | | | |
| J07 | → Gold (5→10 km, S1–S3) | Todo | | | | |
| J08 | → Platinum (15 km, S1–S4) | Todo | | | | |
| J09 | Diamond Instant Book | Todo | | | | |
| J10 | Business lead (not self-serve) | Todo | | | | |

## Board D — Core product loop

| Journey | Case | Direction | Status | SignedBy | Date | Build | Notes |
|---------|------|-----------|--------|----------|------|-------|-------|
| J11 | Online book→chat→call | F→M | Todo | | | | |
| J11 | Online book→chat→call | M→F | Todo | | | | |
| J12 | Offline pay→escrow→payout | Mixed | Todo | | | | |
| J13 | Dispute→refund | Mixed + Admin | Todo | | | | |

## Board E — Realtime

| ID | Case | Status | SignedBy | Date | Notes |
|----|------|--------|----------|------|-------|
| R1–R3 | Chat + accept notify | Todo | | | |
| R4–R6 | LiveKit voice/video AuthZ | Todo | | | |
| R7–R9 | Share-trip + SOS | Todo | | | |
| R10–R12 | Pay / release / dispute notify | Todo | | | |
| R13–R15 | Reminder / plan / Instant Book | Todo | | | |

## Board F — Final release gate

| Gate | Status | Owner | Date |
|------|--------|-------|------|
| Boards A–E Pass | Todo | | |
| Board G (edges) Pass | Todo | | |
| FUNCTIONAL-MATRIX no Unmapped Must | Todo | | |
| Semgrep 0 on build under test | Todo | | |
| Ops Blocked only (Msg91/lawyer/entity/PPI) | Todo | | |
| Owner journeys green | Todo | | |

## Board G — Second-pass edges (do not skip)

| Journey | Case | Status | SignedBy | Date | Build | Notes |
|---------|------|--------|----------|------|-------|-------|
| J16 | Cancel / no-show / reschedule / overtime / SLA | Todo | | | | |
| J17 | Nearby / availability / watches / ICS / QR | Todo | | | | |
| J18 | Ratings / legal / DPDP export-delete | Todo | | | | |
| J19 | Coins hold/release / caps / tips / invoices | Todo | | | | |
| J20 | Google/Telegram / sessions / presence | Todo | | | | |
| J21 | Waitlist / kill switches / maintenance | Todo | | | | |
| J22 | Chat leak / block / report | Todo | | | | |
| J23 | Contact + NSFW chat **and** video/voice | Todo | | | | |

### Board G add-on — Contact & NSFW (must)

| Case | Chat | Voice | Video | Status | SignedBy | Date |
|------|------|-------|-------|--------|----------|------|
| Phone masked | [ ] | — | — | Todo | | |
| Email masked | [ ] | — | — | Todo | | |
| Social/UPI warn | [ ] | — | — | Todo | | |
| Sexual/nude text blocked | [ ] | [ ] | [ ] | Todo | | |
| Call safety banners | — | [ ] | [ ] | Todo | | |
| Report nude ends call | — | [ ] | [ ] | Todo | | |
| Report contact-share ends call | — | [ ] | [ ] | Todo | | |
| AI vision NSFW (later) | — | — | N/A | N/A | | |

---

## Notion DB properties

`JourneyID`, `Story`, `PersonaGender`, `Role`, `Tier`, `UserState`, `Stage`, `StepOrder`, `Step`, `Realtime`, `Surface`, `Expected`, `Status`, `SignedBy`, `SignedAt`, `Build`, `Notes`
