#!/usr/bin/env bash
# The Buddies — Next.js web
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT/apps/web"

if [[ -f "$ROOT/.env" ]]; then
  set -a
  # shellcheck disable=SC1091
  source "$ROOT/.env"
  set +a
fi

export NEXT_PUBLIC_API_URL="${NEXT_PUBLIC_API_URL:-http://localhost:8080}"
export NEXT_PUBLIC_LIVEKIT_URL="${NEXT_PUBLIC_LIVEKIT_URL:-ws://localhost:7880}"

if [[ ! -d node_modules ]]; then
  echo "==> npm install (first run)"
  npm install
fi

echo "==> Web → http://localhost:3000"
exec npm run dev
