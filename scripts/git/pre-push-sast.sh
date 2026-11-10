#!/usr/bin/env bash
# Optional git pre-push hook body — SAST gate for The Buddies.
# Install: ln -sf ../../scripts/git/pre-push-sast.sh .git/hooks/pre-push
set -euo pipefail
ROOT="$(git rev-parse --show-toplevel)"
exec "$ROOT/scripts/git/semgrep-gate.sh"
