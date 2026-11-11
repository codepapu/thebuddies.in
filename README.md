# thebuddies.in

**The Buddies** — platonic companion marketplace for India (18+, Gen Z).

| | |
|--|--|
| Brand | The Buddies |
| Domain | `thebuddies.in` |
| Plan docs | [`docs/`](./docs/) |
| Agent guide | [`AGENTS.md`](./AGENTS.md) |
| Stack | Next.js 15 + Spring Boot 3 + Postgres + LiveKit + OSM/Leaflet |

**Hard rule:** do not commit `resource/` (local bookmarks / OSS clones). See `.gitignore`.

## Develop

```bash
# Clean caches + open API & Web in two Terminal windows
./scripts/server-start.sh
# → API http://localhost:8080/api/v1/health
# → Web http://localhost:3000

# Stop both
./scripts/server-stop.sh

# Or run one side alone
./scripts/dev-api.sh
./scripts/dev-web.sh

# Optional infra (Postgres / Redis / MinIO / Mailpit / LiveKit)
docker compose up -d
```

**Next:** [`docs/checklist/`](./docs/checklist/) (phase-by-phase) · [`docs/NEXT-STEPS.md`](./docs/NEXT-STEPS.md) · [`docs/ARCHITECTURE.md`](./docs/ARCHITECTURE.md)
