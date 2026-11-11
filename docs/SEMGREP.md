# Semgrep SAST — The Buddies

OSS Semgrep gate (no Semgrep Cloud account required). Pattern from Peopleboards.

## Commands

```bash
./scripts/git/semgrep-scan.sh          # interactive scan
./scripts/git/semgrep-gate.sh          # gate for push (0 findings required)
```

Optional pre-push hook:

```bash
ln -sf ../../scripts/git/pre-push-sast.sh .git/hooks/pre-push
```

## Layout

| Path | Role |
|------|------|
| `.semgrep/thebuddies.yml` | Custom rules (Java + TS + product bans) |
| `scripts/git/semgrep-*.sh` | Scan / gate |
| `scripts/git/semgrep-summary.py` | Writes `reports/semgrep/SUMMARY.md` |
| `reports/semgrep/SUMMARY.md` | Only report to keep when clean |

## Targets

- `apps/api/` · `apps/web/` when present
- Until then: `scripts/` + `.semgrep/` (tooling check)

## Agent rule

`.cursor/rules/thebuddies-sast.mdc` — mandatory before push.

## Not a formatter

Semgrep catches security / ban patterns. It does **not** enforce Prettier or Spotless.
Style consistency is `thebuddies-code-style.mdc` + `npm run lint` (web) + compile (api).
User-facing prose is `thebuddies-copy` — also required in phase Check 2 when strings change.
