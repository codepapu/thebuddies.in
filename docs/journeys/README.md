# The Buddies — end-to-end journey checklists

**Purpose:** One story per user journey so signup → verify → subscribe → Nearby/booking/chat → money/coins (plus realtime) is walked and signed off.  
**Separate from** phase build files in [`docs/checklist/`](../checklist/). Phases say *what to build*; this folder says *who walks it and whether it passed*.

**Brand locks:** 18+ · platonic only · India · **all genders seek and earn equally** · Silver→Business · no SMS as only auth · OSM/Leaflet · stub Razorpay until company entity.

## Folder map

| Path | Use |
|------|-----|
| [`INDEX.md`](./INDEX.md) | Matrix of every journey × gender × tier × state (J01–J22) |
| [`COVERAGE-AUDIT.md`](./COVERAGE-AUDIT.md) | Re-verify: what Pack 1 missed → Pack 2 |
| [`FUNCTIONAL-MATRIX.md`](./FUNCTIONAL-MATRIX.md) | Every shipped API surface → journey |
| [`REALTIME.md`](./REALTIME.md) | Cross-cutting live updates, chat/call presence |
| [`NOTION-CHECKLIST.md`](./NOTION-CHECKLIST.md) | Sign-off boards A–G (Notion pages) |
| [`notion-import.csv`](./notion-import.csv) | Import as a Notion **database** (CSV) |
| [`stories/`](./stories/) | One narrative E2E flow per journey (incl. **J23** contact/NSFW) |
| [`P08-ai-later.md`](./P08-ai-later.md) | **Copy** of AI phase checklist for later journey sign-off (do not start until P08) |

## How to run a journey

1. Pick a row from **INDEX** (or open its `stories/Jxx-*.md`).
2. Use clean accounts (or Postman + local API). Prefer one **female** and one **male** pass on twin stories.
3. Tick every step in the story file **and** the matching rows in Notion / `NOTION-CHECKLIST.md`.
4. Record **Pass / Fail / Blocked**, tester name, date, build SHA.
5. Failures → bug ticket + leave Fail; do not silent-skip.

## Notion setup (5 minutes)

1. Notion → **Import** → **CSV** → upload `notion-import.csv`.
2. Or create a database with properties matching the CSV headers.
3. Views to create:
   - **By journey** (group `JourneyID`)
   - **Open fails** (filter `Status` = Fail or Blocked)
   - **Realtime only** (filter `Realtime` = Yes)
   - **Sign-off board** (group `Tier` + `UserState`)
4. Optionally paste sections from `NOTION-CHECKLIST.md` into a wiki page linked from the DB.

## Sign-off columns (every step)

| Field | Values |
|-------|--------|
| Status | `Pass` · `Fail` · `Blocked` · `N/A` · `Todo` |
| SignedBy | tester handle |
| SignedAt | ISO date |
| Build | git SHA or env label (`local`, `staging`) |
| Notes | short; link bug if Fail |

## Related

- Phase gate: `.cursor/rules/thebuddies-phase-gate.mdc`
- Postman: `postman/`
- Pricing / radii: `docs/APPROVAL-AND-PRICING.md`
- Copy voice: `docs/COPY-VOICE.md`
