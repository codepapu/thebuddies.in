# The Buddies — Technology stack (latest best open source)

**Brand:** The Buddies · `thebuddies.in`  
**Goal:** Modern, free/open-source first · ₹0 launch · human chat/voice/video first · AI later  
**Sources checked:** your `resource/README.md` bookmarks (react-frontend, spring-boot, databases, self-hosted-oss, mobile, LiveKit link)  
**Cloned repos (local, gitignored):** [`resource/thebuddies-resources/`](../resource/thebuddies-resources/) — UI · backend · database · integrations · ops · later · UI refs  
**Cursor skills:** [`../.cursor/skills/`](../.cursor/skills/) · [`../AGENTS.md`](../AGENTS.md)

---

## Recommended stack (2026) — use this

| Layer | Technology | Why (latest + OSS) |
|-------|------------|-------------------|
| **App UI** | **Next.js 15** (App Router) + **React 19** | Current standard in your React bookmarks; SEO + web app in one |
| **UI kit** | **Tailwind CSS** + **shadcn/ui** + **Radix** | Best-of React/UI lists; fast, modern, free |
| **Client data** | **TanStack Query** + **Zustand** | Fresh data + light state (from awesome-react set) |
| **API (locked)** | **Spring Boot 3** + **Java 21** + **Lombok** | Locked for The Buddies; Lombok for entities (`@Getter`/`@Setter`) and beans (`@RequiredArgsConstructor`, `@Slf4j`) |
| **API docs** | **springdoc-openapi** | Free Swagger UI for Nest-style docs |
| **Database** | **PostgreSQL 16/17** | Best open SQL; in your databases bookmarks |
| **Persistence** | **Spring Data JPA** + Flyway/Liquibase | Standard Boot stack (not Prisma) |
| **Cache / OTP** | **Redis** | Sessions, rate limits, OTP codes |
| **Files** | **MinIO** (S3-compatible) | Profile/ID photos; self-hosted |
| **Text chat** | **Spring WebSocket** (STOMP) *or* **Matrix/Synapse** | Real-time chat without paid SaaS |
| **Voice / video** | **LiveKit** (OSS) | In your bookmarks (`livekit.com`); best OSS WebRTC today |
| **Maps / Nearby (locked)** | **OpenStreetMap** + **Leaflet** | Locked: Nearby + meetup pins; ₹0; no Google/Delhivery/Mapbox bill. Nearby = Postgres lat/long distance. GraphHopper later only if turn-by-turn needed |
| **Auth** | Email OTP + **Google OAuth** + optional **Telegram** | ₹0; no SMS |
| **Auth library** | Spring Security + OAuth2 client (Google) + custom email OTP | OSS; standard Boot |
| **Email (dev)** | **Mailpit** | Catch OTP mails locally |
| **Email (prod free)** | Brevo/Resend free tier or SMTP | Until funded |
| **Admin UI** | Same Next.js app `/admin` + shadcn tables | One codebase |
| **Run locally** | **Docker Compose** | Postgres + Redis + MinIO + LiveKit + API |
| **Mobile later** | **Expo** (React Native) | In your mobile bookmarks; reuse API |
| **AI later** | **Ollama** | Local LLMs; AI chat/video talk deferred |
| **Pay (P07)** | **Razorpay** + OSS **razorpay-java** SDK | Stub default; test mode with `rzp_test_…` keys (`APP_RAZORPAY_ENABLED`); live keys need company entity |
| **Automations later** | **n8n** (self-hosted) | From self-hosted-oss bookmarks |

### Optional fast path (also in your bookmarks)

| Option | Use when |
|--------|----------|
| **Supabase** (Postgres + Auth + Storage) | Want less backend code at start — still OSS/self-hostable |
| **Appwrite** | Similar BaaS style |
| Full custom **Spring Boot** | Need strict booking/subscription/approval rules (**locked** for The Buddies) |

**Recommendation (locked):** Custom **Next.js + Spring Boot 3 + Postgres + LiveKit** — full control for Silver→Business, 24h verify delete, platonic rules.

---

## Do **not** use for v1 (cost or wrong fit)

| Skip | Reason |
|------|--------|
| Firebase phone SMS | Costs money |
| Agora / Twilio video | Paid minutes |
| Google Maps Platform | Bills after free tier |
| Delhivery Maps / Mapbox paid | Proprietary / billed — not OSS |
| OSRM / Pelias / Valhalla self-host in v1 | Ola-scale; overkill for Nearby-only |
| Microservices / Kubernetes day 1 | Overkill; one API is enough (learn microservices later from your bookmarks) |
| AI (Ollama) in v1 | Locked as **later** |

---

## Simple architecture

```
Browser / PWA (Next.js 15 + shadcn)
        │
        ▼
Spring Boot 3 API  (Java 21)
        ├── Spring Security (email OTP, Google, Telegram)
        ├── Bookings / subscriptions / approvals
        ├── WebSocket chat
        └── LiveKit (voice + video rooms)
        │
        ├── PostgreSQL (+ Spring Data JPA)
        ├── Redis
        └── MinIO (photos)
```

---

## What to learn first (order)

1. Next.js + Tailwind + shadcn  
2. **Spring Boot 3 + Java 21 + Spring Data JPA + PostgreSQL**  
3. Spring Security (email OTP + Google OAuth)  
4. LiveKit hello-world (1 voice call)  
5. Docker Compose to run everything  

Your bookmarks: `resource/README.md/spring-boot/` · `spring/` · `microservices/` (K8s later, not v1).

---

## Bookmark folders used

| Your folder | What we took |
|-------------|--------------|
| `react-frontend/` | Next.js, Vite, TanStack, Zustand, shadcn, Tailwind |
| `spring-boot/` + `microservices/` | Spring Boot 3 option; K8s later not v1 |
| `databases/` | PostgreSQL, Redis, Supabase |
| `self-hosted-oss/` | Appwrite, Supabase, n8n |
| `mobile/` | Expo / React Native later |
| `other-websites/` | LiveKit |

---

## Locked decision

**Primary stack for The Buddies:**  
**Next.js 15 + React 19 + shadcn/Tailwind + Spring Boot 3 (Java 21) + PostgreSQL + Redis + MinIO + LiveKit + OpenStreetMap + Leaflet**  
**API = Spring Boot only** (not NestJS)  
**Maps = OpenStreetMap + Leaflet only** (locked — no Google / Delhivery / paid Mapbox in v1)  
**Nearby = Postgres lat/long + radius by subscription tier** (not full routing)  
**AI = later (Ollama / P08)** · **Payments = P07 stub (Razorpay live when funded)** · **SMS OTP = optional add-on (email/Google/Telegram stay)**  
**Maps later (optional):** GraphHopper (Java) if self-hosted directions are ever needed
