# The Buddies — agent instructions

This file is the **loader** (same pattern as Peopleboards `AGENTS.md`).  
**Source of truth for how:** `.cursor/rules/*.mdc` + `.cursor/skills/thebuddies-*/SKILL.md`  
**Source of truth for what:** `docs/`

Native loaders:

| Tool | Loader |
|------|--------|
| Cursor | `.cursor/rules/*.mdc` + `.cursor/skills/` |
| Codex / AGENTS.md agents | this file |

Agents **must Read the listed rules before the first edit.** If a listed file cannot be read, **stop**.

## Mandatory — read now (always-on)

1. `.cursor/rules/thebuddies.mdc`
2. `.cursor/rules/thebuddies-rules-strict.mdc`
3. `.cursor/rules/thebuddies-engineering-standard.mdc`
4. `.cursor/rules/thebuddies-code-style.mdc`
5. `.cursor/rules/thebuddies-java21.mdc`
6. `.cursor/rules/thebuddies-security.mdc`
7. `.cursor/rules/thebuddies-sast.mdc`
8. `.cursor/rules/thebuddies-testing.mdc`
9. `.cursor/rules/thebuddies-docs-sync.mdc`
10. `.cursor/rules/thebuddies-phase-gate.mdc`
11. `.cursor/rules/thebuddies-postman-api.mdc`
12. `.cursor/skills/thebuddies-core/SKILL.md`

## Read when those surfaces are in the change

| Surface | Also read |
|---------|-----------|
| UI / Next / CSS | `.cursor/rules/thebuddies-ui-ux.mdc` · `thebuddies-frontend-architecture.mdc` · skill `thebuddies-frontend` |
| API / Java | skill `thebuddies-backend` · `thebuddies-java21.mdc` · `thebuddies-api-contracts.mdc` · `thebuddies-postman-api.mdc` |
| Scaffold / git / Docker | skill `thebuddies-develop` |
| Before push | Semgrep 0 · phase triple-check · **Postman + functional test** (`postman/`, `thebuddies-postman-api.mdc`) |

## From Peopleboards — kept vs skipped

| Peopleboards | The Buddies |
|--------------|-------------|
| rules-strict | `thebuddies-rules-strict` |
| engineering-standard | `thebuddies-engineering-standard` |
| code-style | `thebuddies-code-style` |
| java21 | `thebuddies-java21` (Spring form) |
| security + no-hardcoded-authz | `thebuddies-security` |
| ui-ux / frontend-architecture | `thebuddies-ui-ux` / `thebuddies-frontend-architecture` |
| **semgrep** | **`thebuddies-sast` + `scripts/git/semgrep-*` + `.semgrep/`** |
| postman-api | `thebuddies-postman-api` + `postman/` (+ springdoc via `thebuddies-api-contracts`) |
| *(gap)* | `thebuddies-testing` · `thebuddies-docs-sync` |

**Skipped:** Liferay DXP, Vulcan, Peabo, wire-constants, DEV SPEED TEMP.

## Hard locks

```text
✅ AuthZ on the API, not only the UI
✅ Stack locked (see thebuddies.mdc)
✅ Semgrep gate clean before push (0 findings)
✅ Never commit resource/ or secrets or semgrep-report.json
✅ Development started — implement in `apps/api` + `apps/web` per phase files in `docs/checklist/` (one phase at a time; do not skip Must items)
✅ Phase triple-check (Check 1 + 2 + 3) recorded before GitHub push of phase completion — see thebuddies-phase-gate.mdc
✅ Before phase push: functionally test all phase APIs + update Postman collection (`postman/`) — see thebuddies-postman-api.mdc
```

## Git

Commit only when the user asks. Do not push unless asked. Do not skip hooks unless the user explicitly requests.  
**Phase completion push:** refuse / warn until the active `docs/checklist/P0x-*.md` has all three triple-check boxes `[x]`, Semgrep 0, **and** Postman + functional test for that phase.
