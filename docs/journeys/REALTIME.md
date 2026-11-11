# Realtime journey checklist

Cross-cutting. Run while doing J11–J13; sign off here so presence is not forgotten.

## Channels in product

| Channel | Where | What to prove |
|---------|-------|---------------|
| Email / OTP notice | Auth, reminders, SOS mirror | Delivered or logged in DEV |
| In-app notifications API | `/api/v1/notifications` | Appears after accept, pay, dispute, plan change |
| Chat messaging | Booking messages (poll or WS) | Participant-only; stranger 403 |
| LiveKit room | Voice/video token | ACCEPTED booking only; report ends call |
| Offline live location | Share-trip during meetup | Consent + expiry; participant AuthZ |
| Payment / escrow jobs | 15m pending drop · 72h auto-release | Job tick or manual trigger in test |

## Sign-off

| # | Case | Expected | Status | SignedBy | Date | Notes |
|---|------|----------|--------|----------|------|-------|
| R1 | Seeker sends chat → companion sees without refresh (or ≤ poll interval) | Message visible to participant only | Todo | | | |
| R2 | Stranger cannot read/write booking chat | 403 | Todo | | | |
| R3 | Accept booking → seeker notification | Title/body human; bookingId linked | Todo | | | |
| R4 | Voice token join → both hear (or mute UI works) | LiveKit room for ACCEPTED | Todo | | | |
| R5 | Mid-call report → call ends for reporter path | Room/session closed per P03 | Todo | | | |
| R6 | Video token same AuthZ as voice | Stranger 403 | Todo | | | |
| R7 | Share-trip ON → other participant can GET live-location | Coarse pin; consent required | Todo | | | |
| R8 | Share-trip OFF / expired → live-location denied or empty | Fail closed | Todo | | | |
| R9 | SOS → companion + trusted contact notice | Email/log + admin path | Todo | | | |
| R10 | Payment captured → seeker notify escrow held | INR amount honest | Todo | | | |
| R11 | Dual checkout → companion notify earnings released | After KYC if required | Todo | | | |
| R12 | Dispute open → other party notify + escrow frozen | Credits + INR freeze | Todo | | | |
| R13 | Unverified reminder (~before 24h) | Soft notice; email path | Todo | | | |
| R14 | Plan upgrade → entitlement notice | Tier name correct | Todo | | | |
| R15 | Instant Book → companion notify confirmed | Diamond+ only | Todo | | | |
| R16 | Chat phone/email/social masked + leakWarned | Body scrubbed; warning shown | Todo | | | |
| R17 | Chat NSFW/sexual text hard-blocked | 400; not stored | Todo | | | |
| R18 | Call token shows contact + NSFW banners | UI + API fields | Todo | | | |
| R19 | In-call text contact leak warn/mask | CONTACT_LEAK_WARN audit | Todo | | | |
| R20 | Report NSFW_NUDITY / CONTACT_SHARE ends call | endCall true | Todo | | | |

## Tester notes

- Local: email may be `LoggingOtpMailer` — treat log line as Pass for DEV.
- Staging: Mailpit / real SMTP when enabled.
- Do not Pass realtime if only UI spinner lied — confirm API or LiveKit room state.
- **Spoken** phone numbers on audio are not transcribed yet — report only (do not fake Pass).
- **Video frame** NSFW AI is later — report button is the v1 control.
