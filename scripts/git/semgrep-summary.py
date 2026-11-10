#!/usr/bin/env python3
"""Build reports/semgrep/SUMMARY.md from semgrep-report.json."""
from __future__ import annotations

import collections
import json
import sys
from datetime import datetime, timezone
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
REPORT_DIR = ROOT / "reports" / "semgrep"
JSON_PATH = REPORT_DIR / "semgrep-report.json"
OUT_PATH = REPORT_DIR / "SUMMARY.md"


def main() -> None:
	if not JSON_PATH.exists():
		print(f"Missing {JSON_PATH}", file=sys.stderr)
		sys.exit(1)

	data = json.loads(JSON_PATH.read_text())
	results = data.get("results") or []
	by_rule = collections.Counter(r.get("check_id", "?") for r in results)
	by_file = collections.Counter(r.get("path", "?") for r in results)
	by_sev = collections.Counter(
		(r.get("extra") or {}).get("severity") or r.get("severity") or "?"
		for r in results
	)

	lines = [
		"# Semgrep scan report — The Buddies",
		"",
		f"- **When (UTC):** {datetime.now(timezone.utc).strftime('%Y-%m-%d %H:%M:%S')}",
		"- **Config:** `.semgrep/`",
		"- **Targets:** `apps/api/`, `apps/web/` (or `scripts/` until apps exist)",
		f"- **Total findings:** {len(results)}",
		"",
	]

	if len(results) == 0:
		lines.extend(
			[
				"## Status",
				"",
				"**Clean** — 0 findings. Do not commit bulky `semgrep-report.json` / `.txt`; keep only this `SUMMARY.md`.",
				"",
				"Gate: `./scripts/git/semgrep-gate.sh` before push.",
				"",
			]
		)
	else:
		lines.extend(["## By severity", ""])
		for k, v in by_sev.most_common():
			lines.append(f"- `{k}`: {v}")
		lines.extend(["", "## By rule", ""])
		for k, v in by_rule.most_common():
			lines.append(f"- `{k}`: {v}")
		lines.extend(["", "## Top 25 files", ""])
		for k, v in by_file.most_common(25):
			lines.append(f"- `{k}`: {v}")
		lines.extend(
			[
				"",
				"## Next",
				"",
				"Fix safely (see `.cursor/rules/thebuddies-sast.mdc` / `docs/SEMGREP.md`), "
				"then re-run `./scripts/git/semgrep-gate.sh`.",
				"",
			]
		)

	OUT_PATH.write_text("\n".join(lines))
	print(f"Wrote {OUT_PATH} ({len(results)} findings)")


if __name__ == "__main__":
	main()
