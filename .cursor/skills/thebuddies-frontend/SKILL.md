---
name: thebuddies-frontend
description: >-
  The Buddies frontend: Next.js 15 App Router, React 19, Tailwind, shadcn/ui,
  Leaflet maps, LiveKit UI. Use when building landing, profiles, Nearby map,
  booking screens, admin tables, or chat/call chrome. UI/UX design rules in
  this skill are paused until the owner turns them back on.
---

# The Buddies — frontend

## Stack (locked)

- **Next.js 15** (App Router) + **React 19**
- **Tailwind** + **shadcn/ui** + **Radix**
- **TanStack Query** + **Zustand**
- **Maps:** OpenStreetMap + **Leaflet** (+ react-leaflet) — no Google/Delhivery
- Voice/video UI: **LiveKit** components (from OSS)

## Local UI references (gitignored clones)

Study under `resource/thebuddies-resources/07-ui-ux-references/` (do not commit):

| Priority | Folder | Use |
|----------|--------|-----|
| 1 | `originui` | App forms, filters, cards |
| 2 | `shadcn-admin` | `/admin` |
| 3 | `cal.com` | Booking slots UX |
| 4 | `magicui` / `react-bits` | Light motion only |
| 5 | `hyperui` / `cult-ui` | Blocks |
| 6 | `hallmark` | Anti-slop design |

Also: `01-ui-ux/` for Next, shadcn, Leaflet sources.

## Design rules (hard) — paused

Do not apply this section until the owner turns UI/UX rules back on.

- One composition in first viewport; brand **The Buddies** is hero-level
- Expressive fonts — avoid Inter/Roboto/Arial/system default stacks
- No purple-on-white AI SaaS look; no cream+terracotta cliché; no broadsheet density
- Full-bleed hero when promotional; no card clutter in hero; no floating promo chips on media
- 2–3 intentional motions max — not noise
- Mobile + desktop

## Screens map

| Screen | Pattern source |
|--------|----------------|
| Landing | brand + one headline + CTA + atmosphere |
| Companion list / filters | originui + hyperui |
| Nearby | Leaflet clusters of approx areas |
| Booking | cal.com-inspired slots |
| Chat / call | LiveKit + assistant-ui patterns |
| Admin | shadcn-admin |

## Auth UI

Email OTP + Google + Telegram only — never SMS/phone verify UI in v1.

## Copy

All user-visible strings: skill **`thebuddies-copy`** + `docs/COPY-VOICE.md`. Rewrite anything that sounds AI-generated before phase push.
