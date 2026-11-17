---
name: thebuddies-develop
description: >-
  The Buddies development workflow: when coding is allowed, Docker Compose
  layout, git hygiene, ignore resource/, and scaffold order. Use when starting
  implementation, setting up local env, commits, or repo structure.
---

# The Buddies — develop workflow

## Gate

If the owner has **not** explicitly said to start development → plan/docs only. No app scaffold.

## Repo layout (intended)

```
New/                          # git root
  docs/                       # product plan (tracked)
  .cursor/skills/             # agent skills (tracked)
  .cursor/rules/              # always-on rules (tracked)
  AGENTS.md
  .gitignore                  # resource/ ignored
  resource/                   # NEVER commit — bookmarks + OSS clones
  apps/                       # future: web + api (when coding starts)
```

## Never push

- Entire `resource/` tree (bookmarks, `thebuddies-resources` clones ~4GB+)
- `.env`, secrets, local Docker volume data

## When coding starts — order

1. `apps/api` — Spring Boot 3 + Java 21 + Flyway + Security skeleton
2. `apps/web` — Next.js 15 + shadcn + Leaflet hello map
3. Docker Compose — Postgres, Redis, MinIO, Mailpit, LiveKit
4. Auth — email OTP + Google
5. Profile + 24h delete job
6. Nearby query
7. Booking + chat + LiveKit

## Git hygiene

- Commit only when owner asks
- Do not force-push main
- Do not use `--no-verify` unless owner asks
- Keep commits focused; message explains **why**
- **Before push:** `./scripts/git/semgrep-gate.sh` (0 findings) — see `docs/SEMGREP.md`
- **Phase completion push:** all Must `[x]` **and** triple-check Check 1+2+3 recorded on the phase file — see `.cursor/rules/thebuddies-phase-gate.mdc`. Check 2 requires **functional test of all phase APIs** + **Postman update** + **Semgrep 0** + **style consistency on touched files** + **copy pass** when user-facing strings changed (`.cursor/skills/thebuddies-copy`). Do not start the next phase until then. Do not push if style or copy are not ready.

## Update local OSS clones

```bash
./resource/thebuddies-resources/update-all.sh
```

## Skills index from bookmarks

See `docs/SKILLS-FROM-BOOKMARKS.md` for `resource/README.md/ai-skills` catalog.

## Peopleboards engineering rules (required)

Peopleboards stores “skills” as `.cursor/rules/*.mdc`. Required ones are adapted under `.cursor/rules/thebuddies-*.mdc` — map: `docs/PEOPLEBOARDS-SKILLS-MAP.md`. Always obey `AGENTS.md` loader list before edits.
