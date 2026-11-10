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
# API (H2 local — no Docker required)
./scripts/dev-api.sh
# → http://localhost:8080/api/v1/health  ·  Swagger /swagger-ui.html

# Web
./scripts/dev-web.sh
# → http://localhost:3000

# Optional infra
docker compose up -d
```

**Next:** [`docs/checklist/`](./docs/checklist/) (phase-by-phase) · [`docs/NEXT-STEPS.md`](./docs/NEXT-STEPS.md) · [`docs/ARCHITECTURE.md`](./docs/ARCHITECTURE.md)
