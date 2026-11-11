#!/usr/bin/env bash
# The Buddies — clean restart: clear caches, then open API + Web in two Terminal windows.
# Usage: ./scripts/server-start.sh
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

echo "==> Stopping previous API / web…"
"$ROOT/scripts/server-stop.sh"

echo "==> Clearing caches…"
rm -rf "$ROOT/apps/api/target"
rm -rf "$ROOT/apps/web/.next"
rm -rf "$ROOT/apps/web/node_modules/.cache" 2>/dev/null || true
rm -f /tmp/thebuddies-api.log /tmp/thebuddies-web.log 2>/dev/null || true
rm -rf "$ROOT/apps/api/data" 2>/dev/null || true

echo "==> Opening two Terminal windows (API + Web)…"

if ! command -v osascript >/dev/null 2>&1; then
  echo "osascript missing — falling back to background logs."
  nohup "$ROOT/scripts/dev-api.sh" >/tmp/thebuddies-api.log 2>&1 &
  nohup "$ROOT/scripts/dev-web.sh" >/tmp/thebuddies-web.log 2>&1 &
  echo "API log: /tmp/thebuddies-api.log"
  echo "Web log: /tmp/thebuddies-web.log"
  exit 0
fi

# Two separate Terminal windows (macOS)
osascript \
  -e 'tell application "Terminal" to activate' \
  -e "tell application \"Terminal\" to do script \"cd '${ROOT}' && clear && echo '══ The Buddies API ══' && ./scripts/dev-api.sh\"" \
  -e "delay 0.5" \
  -e "tell application \"Terminal\" to do script \"cd '${ROOT}' && clear && echo '══ The Buddies Web ══' && ./scripts/dev-web.sh\""

echo ""
echo "Done. Two Terminal windows should be open:"
echo "  API  → http://localhost:8080/api/v1/health"
echo "  Web  → http://localhost:3000"
echo "Stop both: ./scripts/server-stop.sh"
