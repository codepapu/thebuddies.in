---
name: thebuddies-backend
description: >-
  The Buddies API: Spring Boot 3, Java 21, Spring Security, JPA, Postgres,
  Redis, MinIO, Flyway, LiveKit tokens, Nearby queries. Use when designing or
  implementing backend, auth, bookings, subscriptions, approvals, or geo.
---

# The Buddies — backend

## Stack (locked)

- **Spring Boot 3** + **Java 21** only (not NestJS)
- **Spring Data JPA** + **PostgreSQL** + **Flyway**
- **Redis** — sessions, OTP codes, rate limits
- **MinIO** — profile/ID photos
- **springdoc-openapi** — API docs
- **LiveKit** — server issues room tokens; media is LiveKit
- Chat: Spring WebSocket (STOMP) in v1 (Matrix optional later)

## Auth (₹0)

- Email OTP (dev: Mailpit)
- Google OAuth2
- Optional Telegram
- **Never** SMS / missed-call / flash-call OTP

## Domain modules (target)

| Module | Responsibility |
|--------|----------------|
| identity | users, OTP, OAuth, roles |
| profile | companion/seeker profiles, verify state, 24h TTL job |
| catalog | activities whitelist, city/locality, S1–S5 bands |
| billing | Silver→Business entitlements (Razorpay later) |
| booking | requests, confirm, cancel, no-show |
| nearby | lat/long + radius by subscription; approx only |
| chat | WebSocket rooms tied to booking |
| media | MinIO keys; LiveKit tokens |
| admin | approve/reject, reports, grievance hooks |

## Nearby

- Store meetup/service-area coordinates in Postgres
- Distance filter by tier radius (see `docs/APPROVAL-AND-PRICING.md` §3.5)
- No turn-by-turn routing in v1 (GraphHopper later only if needed)

## Jobs

- Cron/scheduler: delete unverified profiles older than **24 hours**
- Only Verified in search/Nearby queries

## Local references (gitignored)

`resource/thebuddies-resources/02-backend/` · `03-database/` · `04-external-integrations/` · `05-architecture-ops/spring-petclinic`

## Table design & lists

Obey `.cursor/rules/thebuddies-table-design.mdc` + `docs/TABLE-DESIGN.md`:

- Flyway for all DDL; index list/filter columns
- No unbounded `findAll()` for product listings — repository filter + TopN/`Pageable`
- Soft-delete / suspend / shadow-ban excluded in discovery queries
- Semgrep 0 before push when schema or list APIs change

## Safety

Validate platonic activity codes server-side. Reject banned categories. Age gate 18+.
