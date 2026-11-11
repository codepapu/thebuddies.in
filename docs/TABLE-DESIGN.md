# The Buddies — table design architecture

Product APIs list bookings, reports, companions, ledgers, and admin queues. **Listing performance is a first-class concern.** Schema and repository shape must match the query, not the other way around.

Agent rule: `.cursor/rules/thebuddies-table-design.mdc`  
Backend skill: `.cursor/skills/thebuddies-backend/SKILL.md`

## Principles (Spring Boot 3 + JPA + Postgres + Flyway)

1. **Flyway owns DDL** — never rely on Hibernate to invent production tables.
2. **Index the real list query** — composite order: equality filters, then sort/range (`status`, then `created_at DESC`).
3. **Paginate in SQL** — `Pageable` / `Slice` / `findTopN`. Never `findAll()` + filter in Java for growing tables.
4. **Skip COUNT when unused** — prefer `Slice` or TopN over `Page` for infinite-style UIs.
5. **Soft delete** — `deleted_at`; exclude in queries; Postgres partial indexes `WHERE deleted_at IS NULL` when useful.
6. **Keyset later** — for deep pages, seek on `(created_at, id)` instead of large `OFFSET` (see Vlad Mihalcea seek/keyset guidance).

## Hot list paths in this product

| Path | Table | Index intent |
|------|-------|----------------|
| Pending verify | `user_accounts` | `status` |
| Companions / Nearby | `user_accounts` | `status`, companion flags, soft-ban/delete |
| Bookings per user | `bookings` | `(seeker_id, created_at)`, `(companion_id, created_at)` |
| Open reports | `moderation_reports` | `(status, created_at)` |
| Disputes admin | `disputes` | `(status, created_at)` (V9) |
| Wallet ledger | `coin_ledger` | `(user_id, created_at)` (V8) |
| Notifications | `app_notifications` | `(user_id, created_at)` (V4) |

## Migration discipline

- New indexes/tables → new `V{n}__….sql` (do not edit applied migrations).
- Keep H2-local and Postgres compatible unless a migration is Postgres-only and documented.
- After schema/list changes: functional API smoke + Semgrep gate before push.
