# P00 — Foundation (spec + scaffold)

**Goal:** Locked plan, brand, repo, local run, SAST — ready for product features.  
**Exit when:** Every **Must** is `[x]` and `./scripts/dev-api.sh` + `./scripts/dev-web.sh` run.

---

## Must — product / legal prep

- [ ] City 1 chosen (Bengaluru / Hyderabad / Pune / Delhi-NCR)
- [ ] Activity **whitelist** published in product copy (gym, dinner public, walk, study, movie, mall, …)
- [ ] Activity **blacklist** published (overnight, intimate, private home, escort language)
- [ ] Draft Community Guidelines (platonic-only)
- [ ] Draft T&Cs stub page (lawyer later OK)
- [ ] Privacy / DPDP stub (consent, delete, India residency note)
- [ ] Brand assets: name **The Buddies**, domain **thebuddies.in**
- [ ] “Platonic only” interstitial copy drafted for booking

## Must — engineering foundation

- [x] GitHub repo `codepapu/thebuddies.in`
- [x] `docs/` plan set (README, TECH-STACK, APPROVAL, GAPS, MASTER-CHECKLIST)
- [x] `.gitignore` excludes `resource/`
- [x] Cursor rules + skills (`.cursor/`)
- [x] Semgrep gate `./scripts/git/semgrep-gate.sh` (0 findings)
- [x] `apps/api` Spring Boot 3 / Java 21 skeleton
- [x] `apps/web` Next.js 15 skeleton
- [x] `docker-compose.yml` (Postgres, Redis, MinIO, Mailpit, LiveKit)
- [x] `.env.example`
- [x] Health endpoint `/api/v1/health`
- [x] Swagger / springdoc
- [x] Leaflet + OSM map preview (no Google Maps)
- [ ] Docker installed locally (or documented Colima/alternative)
- [ ] `docker compose up -d` verified once
- [ ] README “how to run” verified by a second person / fresh terminal

## Must — quality gates

- [x] API unit/smoke tests pass (`mvn test`)
- [x] Web build passes (`npm run build`)
- [x] Semgrep clean before push
- [ ] No secrets committed (`.env` absent from git)

## OUT this phase (do not build yet)

- [ ] ~~Full booking / chat / LiveKit rooms~~ → P02–P03  
- [ ] ~~Razorpay / SMS~~ → P07  
- [ ] ~~AI~~ → P08  

## Notes

Owner decisions still open: INR tables, commission %, Nearby radii confirm — may stay draft until P04/P05.
