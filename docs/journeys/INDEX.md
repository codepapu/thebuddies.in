# Journey matrix

Every cell that matters has a story. Twin **F/M** stories prove equal rules (not duplicate product logic).

## Pack 1 — Identity → money ladder

| ID | Story | Gender | Role | States | Tiers | Realtime |
|----|-------|--------|------|--------|-------|----------|
| J01 | [New signup](./stories/J01-new-signup.md) | F+M | Pre-role | New | — | OTP |
| J02 | [Unverified + 24h](./stories/J02-unverified-blocked-24h.md) | F+M | Incomplete | Unverified | — | Reminder |
| J03 | [Female seeker Silver](./stories/J03-female-seeker-silver.md) | F | Seeker | Verified | Silver | Verify |
| J04 | [Male seeker Silver](./stories/J04-male-seeker-silver.md) | M | Seeker | Verified | Silver | Verify |
| J05 | [Female companion Silver](./stories/J05-female-companion-silver.md) | F | Companion | Verified | Silver | Request |
| J06 | [Male companion Silver](./stories/J06-male-companion-silver.md) | M | Companion | Verified | Silver | Request |
| J07 | [Gold upgrade](./stories/J07-gold-upgrade.md) | F+M | Both | Verified | →Gold | Plan |
| J08 | [Platinum](./stories/J08-platinum-path.md) | F+M | Both | Verified | →Platinum | Plan |
| J09 | [Diamond Instant Book](./stories/J09-diamond-instant-book.md) | Mixed | Both | Verified | Diamond | Instant |
| J10 | [Business lead](./stories/J10-business-lead.md) | Any | Any | Verified | Business | Lead |
| J11 | [Online book→chat→call](./stories/J11-online-booking-chat-call.md) | Both dirs | Both | Verified | Gold+ | Chat+LiveKit |
| J12 | [Offline pay→escrow](./stories/J12-offline-pay-escrow.md) | Mixed | Both | Verified+KYC | Paid | Pay/release |
| J13 | [Dispute→refund](./stories/J13-dispute-refund.md) | Mixed | Both+Admin | Verified | Any | Dispute |
| J14 | [Admin ops](./stories/J14-admin-ops.md) | Admin | Admin | — | All | Queues |
| J15 | [Prefer-gender filter](./stories/J15-prefer-gender-filter.md) | F seeker | Seeker | Verified | Silver+ | Search |

## Pack 2 — Gaps filled (re-audit)

| ID | Story | Covers |
|----|-------|--------|
| J16 | [Booking edges](./stories/J16-booking-edges.md) | Cancel windows, no-show/strikes, reschedule, overtime, end-early, overlap, SLA |
| J17 | [Nearby / availability](./stories/J17-nearby-availability-discovery.md) | Grid, vacation, watches, favorites, ICS, QR, suggest-rate, privacy pins |
| J18 | [Trust / legal / DPDP](./stories/J18-trust-legal-dpdp.md) | Ratings, Help/legal, export/delete, support, promo, ban appeal |
| J19 | [Coins / tips / invoices](./stories/J19-coins-wallet-tips.md) | Hold/release, caps, referral, coin+INR tips, invoices |
| J20 | [Auth / sessions](./stories/J20-auth-sessions-presence.md) | Providers, Google/Telegram, revoke-all, presence, no SMS-required |
| J21 | [Public ops / kill switches](./stories/J21-public-ops-killswitches.md) | Waitlist, status, flags, maintenance, analytics |
| J22 | [Chat safety / block](./stories/J22-chat-safety-block-report.md) | Leak warn, read, block, report, minor freeze |
| J23 | [Contact + NSFW (chat & calls)](./stories/J23-contact-nsfw-safety.md) | Phone/email/social/UPI mask; nude/sexual hard-block; call report ends |

## Pack 3 — AI later (do not run until P08 opens)

| ID | Doc | Notes |
|----|-----|-------|
| P08 | [`P08-ai-later.md`](./P08-ai-later.md) | Copy of phase checklist for journey sign-off; build source remains `docs/checklist/P08-ai-later.md` |

## Cross-cuts

| Doc | Role |
|-----|------|
| [`REALTIME.md`](./REALTIME.md) | Live chat/call/pay/dispute presence |
| [`FUNCTIONAL-MATRIX.md`](./FUNCTIONAL-MATRIX.md) | Every controller → journey |
| [`COVERAGE-AUDIT.md`](./COVERAGE-AUDIT.md) | What was missing vs P01–P07 |
| [`NOTION-CHECKLIST.md`](./NOTION-CHECKLIST.md) | Sign-off boards |
| [`notion-import.csv`](./notion-import.csv) | Notion database |

## Tier entitlement smoke

| Tier | Nearby | Segments | Instant Book |
|------|--------|----------|--------------|
| Silver | 5 km | S1–S2 | No |
| Gold | 10 km | S1–S3 | No |
| Platinum | 15 km | S1–S4 | No |
| Diamond | 25 km | S1–S5 gated | Yes |
| Business | Custom | Custom | Custom (lead) |

## Minimum “journeys green”

- [ ] Pack 1 J01–J15 signed (F/M where required)  
- [ ] Pack 2 J16–J23 signed (include contact/NSFW)  
- [ ] REALTIME R1–R15 + R16–R20 Pass or N/A  
- [ ] FUNCTIONAL-MATRIX no Unmapped Must rows  
- [ ] Ops Blocked only for Msg91 / lawyer / company entity / PPI / AI NSFW vision (honest)  
