# The Buddies — next steps

**Repo:** https://github.com/codepapu/thebuddies.in  
**Status today:** **P1 auth live** — email OTP (+ JWT), profile submit, admin verify, 24h `deleteAfter`. Google OAuth ready when `APP_GOOGLE_ENABLED=true` + keys.  

**Phase checklists (do not miss a function):** [`checklist/`](./checklist/) — finish **P01**, then **P02**.

---

## What is done

| Area | Status |
|------|--------|
| Brand / domain | Locked: The Buddies · `thebuddies.in` |
| Product plan | `docs/*` coverage-complete for planning |
| Stack | Locked in `TECH-STACK.md` |
| Cursor skills + Peopleboards-adapted rules | `.cursor/` |
| SAST Semgrep gate | `scripts/git/semgrep-gate.sh` |
| Git | `resource/` ignored; remote = `thebuddies.in` |
| Local OSS clones | `resource/thebuddies-resources/` (not pushed) |

---

## Still missing (before / while coding)

### Owner decisions (block “complete plan” — defaults exist)

1. **City 1** — Bengaluru / Hyderabad / Pune / Delhi-NCR  
2. **Exact INR** S1–S5 tables for that city  
3. **Commission %** (default draft 15–20%)  
4. **Free browse before Silver?**  
5. **Nearby radii** confirm (5/10/15/25 km)  
6. **Night curfew** clock  
7. **Instant Book** from Diamond only?  
8. **Tips** in v1?  
9. **Supply** — campus ambassadors vs open signup  

### Repo / eng artifacts (not started)

| Item | Why |
|------|-----|
| `apps/api` Spring Boot skeleton | Locked API |
| `apps/web` Next.js skeleton | Locked UI |
| `docker-compose.yml` | Postgres, Redis, MinIO, Mailpit, LiveKit |
| `.env.example` | Local secrets template |
| `docs/ARCHITECTURE.md` | Module map (added alongside this file) |
| LICENSE | Open-source clarity |
| Domain DNS + Google OAuth client | Auth when coding |
| Lawyer T&Cs draft | Before public marketing |

---

## Recommended sequence (say **“start development”** to begin code)

### Step 0 — Close 2 decisions (5 min)

Pick **City 1** + confirm Nearby radii defaults. Other money numbers can stay drafts.

### Step 1 — P0 scaffold (first coding week)

1. `apps/api` — Spring Boot 3 / Java 21 + Flyway + Security stub + springdoc  
2. `apps/web` — Next.js 15 + shadcn + Leaflet hello map  
3. `docker-compose.yml` — Postgres + Redis + MinIO + Mailpit  
4. `.env.example` + root scripts `dev-up`  
5. Semgrep gate must stay green  

### Step 2 — P1 Auth + profiles

Email OTP (Mailpit) → Google OAuth → Telegram optional → 18+ gate → profile draft → **24h unverified delete job** → admin verify queue.

### Step 3 — P2 Human chat + booking request

WebSocket chat · request-to-book · Silver entitlements stub (coins later).

### Step 4 — P3 LiveKit voice/video

Human↔human only (AI later).

### Step 5 — Nearby + city price table

Postgres geo distance + Leaflet clusters · city INR draft.

---

## Explicitly later

- Razorpay / real UPI  
- SMS OTP  
- AI (Ollama)  
- Expo mobile  
- GraphHopper routing  
- Business custom contracts  

---

## How to unblock coding

Reply with: **`start development`** (and optional City 1).  
Until then: plan/docs only — per `AGENTS.md` / hard rules.
