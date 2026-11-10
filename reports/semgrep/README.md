# Semgrep reports

| File | Commit? | Role |
|------|---------|------|
| `SUMMARY.md` | **Yes** | Counts / clean status |
| `README.md` | Yes | How to regenerate |
| `semgrep-report.json` | **No** | Full dump while fixing |
| `semgrep-report.txt` | **No** | Full dump while fixing |

```bash
./scripts/git/semgrep-gate.sh
```

See `docs/SEMGREP.md` and `.cursor/rules/thebuddies-sast.mdc`.
