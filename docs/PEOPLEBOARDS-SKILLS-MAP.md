# Peopleboards → The Buddies skills/rules map

Peopleboards does **not** use `.cursor/skills/` folders. It uses **`.cursor/rules/*.mdc`** + `AGENTS.md` as the skill system.

Source (local, gitignored): `../resource/peopleboards/.cursor/rules/`

## Required rules kept here (adapted)

| Kept as | Always |
|---------|--------|
| `../.cursor/rules/thebuddies-rules-strict.mdc` | yes |
| `../.cursor/rules/thebuddies-engineering-standard.mdc` | yes |
| `../.cursor/rules/thebuddies-code-style.mdc` | yes |
| `../.cursor/rules/thebuddies-java21.mdc` | yes (Spring, not Liferay) |
| `../.cursor/rules/thebuddies-security.mdc` | yes |
| `../.cursor/rules/thebuddies-ui-ux.mdc` | **Paused** — no globs until the owner turns it back on |
| `../.cursor/rules/thebuddies-frontend-architecture.mdc` | web globs |
| `../.cursor/rules/thebuddies-sast.mdc` | **SAST Semgrep gate** (implemented) |
| `../.cursor/rules/thebuddies-api-contracts.mdc` | springdoc / client sync |
| `../.cursor/rules/thebuddies-postman-api.mdc` | Postman flows + functional test before phase push (`postman/`) |
| `../.cursor/rules/thebuddies-phase-gate.mdc` | Triple-check before GitHub push |
| `../.cursor/rules/thebuddies-testing.mdc` | AuthZ twin tests |
| `../.cursor/rules/thebuddies-docs-sync.mdc` | docs same-task |
| `../.cursor/rules/thebuddies-table-design.mdc` | Flyway schema + list/index performance |
| `../.cursor/rules/thebuddies-copy.mdc` | Human user-facing copy |

Plus product skills: `thebuddies-core` · `thebuddies-frontend` · `thebuddies-backend` · `thebuddies-develop` · **`thebuddies-copy`** (human user-facing text)

Also: `.cursor/rules/thebuddies-copy.mdc` · `docs/COPY-VOICE.md`

## SAST tooling (from Peopleboards Semgrep)

| Path | Role |
|------|------|
| `.semgrep/thebuddies.yml` | Custom rules |
| `scripts/git/semgrep-gate.sh` | Push gate |
| `docs/SEMGREP.md` | How-to |

## Not brought over

Liferay DXP, Vulcan REST, Peabo, wire-constants, Postman Vulcan sync, DEV SPEED TEMP — wrong stack for The Buddies.

See root `AGENTS.md` for the full loader list.
