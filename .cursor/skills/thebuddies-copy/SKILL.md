---
name: thebuddies-copy
description: >-
  Human-written product copy for The Buddies. Use when writing or editing any
  user-facing static text: legal pages, Help, empty states, errors, emails,
  banners, FAQ, onboarding, buttons, status pages, or TrustBootstrap seed
  articles. Verify before phase push.
---

# The Buddies — human copy (not AI-sounding)

Treat every user-visible string as if a hired India-facing product writer wrote it — clear, warm, specific, and a little imperfect in a good way. **Never ship “AI brochure” prose.**

## When this skill applies

- Legal / Help / Status / FAQ / changelog
- Login, onboarding, empty / error / forbidden messages
- In-app notifications titles/bodies shown to users
- Email / notice subjects and bodies (OTP notices can stay short/plain)
- Seeded Help articles (`TrustBootstrap`) and public API copy
- Button labels and microcopy (“You’re offline…”, “Felt safe?”)

**Out of scope:** code comments, Javadoc, commit messages, internal admin-only jargon that users never see (still keep admin UI readable).

## Voice

| Do | Don’t |
|----|--------|
| Short sentences. Everyday words. | Stacked buzzwords (“seamless”, “empower”, “leverage”, “robust”, “cutting-edge”) |
| Sound like a careful friend in Bengaluru / India | Sound like a US SaaS landing page |
| Say what happens next (“Open a dispute in the app”) | Vague promises (“We strive to ensure excellence”) |
| One idea per paragraph | Bullet salads that feel auto-generated |
| Brand: **The Buddies** · platonic · 18+ · India | Clone FRND / RentAFriend tone or name |
| Honest limits (“UPI payouts come after company setup”) | Fake polish that hides product locks |

## Hard bans (rewrite if you see them)

```text
❌ "In today's fast-paced world…"
❌ "Welcome to the future of…"
❌ "Unlock your potential…"
❌ "Whether you're looking for… or…"
❌ "It's not just X — it's Y"
❌ "At The Buddies, we believe…" (overused opener)
❌ "seamless / holistic / innovative / next-gen / elevate your"
❌ Em-dash spam and triple-stacked adjectives
❌ Perfect parallel lists that read like ChatGPT scaffolding
❌ Legal that only restates API field names ("server-side", "whitelist CSV")
```

Prefer concrete product language: gym buddy, café meetup, coins (not cash), verified profile, public place, 18+.

## Legal / policy pages

- Plain language first; keep required meaning (18+, platonic, marketplace not employer, DPDP rights).
- Avoid sounding like a generated Terms dump. Write like a founder explaining rules to a user.
- Include grievance contact where policy requires it: `grievance@thebuddies.in`
- Do **not** invent lawyerspeak that isn’t in `docs/`.

## Verification before push (mandatory)

For every phase that adds or changes user-facing strings:

1. List the surfaces touched (routes, components, seed articles, email subjects).
2. Read each string **out loud** (or silently as a stranger). Ask: “Would a hired copywriter leave this?”
3. Kill banned phrases; shorten anything that feels padded.
4. Confirm India + platonic + 18+ tone without lecturing.
5. Record on the phase checklist Check 2 line: **copy pass** (skill `thebuddies-copy`).

```text
✅ Feels human; specific; product-true
✅ No AI-brochure cadence
❌ “Looks fine” without reading the actual strings
❌ Shipping scaffold lorem / placeholder marketing
```

## Same-task docs

If you change long-lived legal meaning, update `docs/` in the same change. Copy voice still applies to user-facing docs excerpts shown in the app.
