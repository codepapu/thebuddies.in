# The Buddies — target architecture

**Status:** design (implement when development starts)  
**Stack:** see [`TECH-STACK.md`](./TECH-STACK.md)

## Monorepo layout

```
thebuddies.in/
  apps/
    web/          # Next.js 15 App Router + shadcn + Leaflet
    api/          # Spring Boot 3 / Java 21
  docs/           # product plan (this folder)
  .cursor/        # rules + skills
  .semgrep/       # SAST
  scripts/git/    # semgrep gate
  resource/       # LOCAL ONLY — gitignored
  docker-compose.yml
```

## Runtime (local)

```
Browser (apps/web)
    → apps/api (Spring Boot)
         → PostgreSQL (JPA + Flyway)
         → Redis (OTP / session / rate limit)
         → MinIO (photos)
         → LiveKit (room tokens only; media P2P/SFU via LiveKit)
Mailpit ← SMTP from api (dev OTP)
```

## API modules (packages)

| Package | Responsibility |
|---------|----------------|
| `identity` | Users, OTP, OAuth, Telegram link |
| `profile` | Seeker/companion, verify state, 24h TTL |
| `catalog` | Activities whitelist, city, S1–S5 |
| `entitlement` | Silver→Business feature flags |
| `booking` | Request, accept, cancel, check-in |
| `nearby` | Lat/long + radius query |
| `chat` | WebSocket rooms |
| `media` | MinIO + LiveKit tokens |
| `admin` | Approve, reports, 24h queue |

## Web features

| Feature | Routes (sketch) |
|---------|-----------------|
| `auth` | `/login` |
| `profile` | `/me`, `/u/[id]` |
| `nearby` | `/nearby` |
| `booking` | `/bookings` |
| `chat` | `/chat/[id]` |
| `admin` | `/admin` |

## Trust path

Unverified draft → submit ID → admin Verified (or **auto-delete ≤ 24h**) → searchable / Nearby only if Verified.

## Non-goals in v1 runtime

Google Maps · Delhivery Maps · SMS OTP · NestJS · microservices/K8s · AI talk.
