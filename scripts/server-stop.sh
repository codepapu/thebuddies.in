#!/usr/bin/env bash
# Stop local The Buddies API + web (and free ports).
set -euo pipefail
echo "==> Stopping API / web…"
pkill -f 'spring-boot:run' 2>/dev/null || true
pkill -f 'thebuddies-api' 2>/dev/null || true
pkill -f 'next dev' 2>/dev/null || true
pkill -f 'next-server' 2>/dev/null || true
# free ports if something else holds them
for port in 8080 3000; do
  if command -v lsof >/dev/null 2>&1; then
    pids="$(lsof -tiTCP:"$port" -sTCP:LISTEN 2>/dev/null || true)"
    if [[ -n "${pids:-}" ]]; then
      # shellcheck disable=SC2086
      kill $pids 2>/dev/null || true
    fi
  fi
done
sleep 1
echo "==> Stopped."
