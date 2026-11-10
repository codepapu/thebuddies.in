#!/usr/bin/env bash
# Local Semgrep OSS scan (no account / token).
# Docs: docs/SEMGREP.md
set -euo pipefail

ROOT="$(git rev-parse --show-toplevel)"
cd "$ROOT"
export PATH="/opt/homebrew/bin:${PATH:-}"

TARGETS=()
[[ -d apps/api ]] && TARGETS+=("apps/api/")
[[ -d apps/web ]] && TARGETS+=("apps/web/")
# Until apps exist, scan custom rules against empty set is useless —
# still validate config by scanning scripts + .semgrep itself lightly.
if [[ ${#TARGETS[@]} -eq 0 ]]; then
	TARGETS+=("scripts/" ".semgrep/")
	echo "semgrep-scan: apps/ not present yet — scanning scripts/ + .semgrep/ only" >&2
fi

run_semgrep() {
	semgrep scan \
		--config .semgrep \
		--metrics=off \
		"${TARGETS[@]}" \
		"$@"
}

if command -v semgrep >/dev/null 2>&1; then
	run_semgrep "$@"
	exit 0
fi

if command -v docker >/dev/null 2>&1; then
	docker run --rm -v "$ROOT:/src" -w /src semgrep/semgrep:latest \
		semgrep scan --config .semgrep --metrics=off \
		"${TARGETS[@]}" \
		"$@"
	exit 0
fi

echo "Install Semgrep:  brew install semgrep   OR   pipx install semgrep" >&2
exit 1
