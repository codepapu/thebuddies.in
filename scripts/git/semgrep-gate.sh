#!/usr/bin/env bash
# Semgrep gate: scan → refresh SUMMARY → delete bulky reports when clean.
# Exit 1 if findings remain (do not push until fixed safely).
# Docs: docs/SEMGREP.md
set -euo pipefail

ROOT="$(git rev-parse --show-toplevel)"
cd "$ROOT"

REPORT_DIR="$ROOT/reports/semgrep"
JSON="$REPORT_DIR/semgrep-report.json"
TXT="$REPORT_DIR/semgrep-report.txt"
mkdir -p "$REPORT_DIR"

export PATH="/opt/homebrew/bin:${PATH:-}"

TARGETS=()
[[ -d apps/api ]] && TARGETS+=("apps/api/")
[[ -d apps/web ]] && TARGETS+=("apps/web/")
if [[ ${#TARGETS[@]} -eq 0 ]]; then
	TARGETS+=("scripts/" ".semgrep/")
	echo "semgrep-gate: apps/ not present yet — scanning scripts/ + .semgrep/" >&2
fi

run_scan() {
	if command -v semgrep >/dev/null 2>&1; then
		semgrep scan \
			--config .semgrep \
			--metrics=off \
			--json-output="$JSON" \
			"${TARGETS[@]}" \
			"$@" | tee "$TXT"
		return "${PIPESTATUS[0]}"
	fi
	if command -v docker >/dev/null 2>&1; then
		docker run --rm -v "$ROOT:/src" -w /src semgrep/semgrep:latest \
			semgrep scan --config .semgrep --metrics=off \
			--json-output="/src/reports/semgrep/semgrep-report.json" \
			"${TARGETS[@]}" \
			"$@" | tee "$TXT"
		return "${PIPESTATUS[0]}"
	fi
	echo "semgrep-gate: install Semgrep (brew install semgrep) or Docker." >&2
	exit 1
}

echo "semgrep-gate: scanning ${TARGETS[*]}…"
scan_rc=0
run_scan || scan_rc=$?

if [[ ! -f "$JSON" ]]; then
	echo "semgrep-gate: scan produced no JSON (exit $scan_rc)." >&2
	exit 1
fi

python3 "$ROOT/scripts/git/semgrep-summary.py"

count="$(python3 -c "import json; print(len(json.load(open('$JSON')).get('results') or []))")"

if [[ "$count" -eq 0 ]]; then
	rm -f "$JSON" "$TXT"
	echo "semgrep-gate: clean (0 findings). Kept reports/semgrep/SUMMARY.md only."
	exit 0
fi

echo "semgrep-gate: $count finding(s) — fix safely, re-run, then push." >&2
echo "  See reports/semgrep/SUMMARY.md and docs/SEMGREP.md" >&2
exit 1
