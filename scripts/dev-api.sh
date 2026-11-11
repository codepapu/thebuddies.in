#!/usr/bin/env bash
# The Buddies — API (local H2 + spring-boot-devtools)
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT/apps/api"

if [[ -f "$ROOT/.env" ]]; then
  set -a
  # shellcheck disable=SC1091
  source "$ROOT/.env"
  set +a
fi

# local profile = H2 in-memory — never let .env Postgres/Redis override
unset SPRING_DATASOURCE_URL SPRING_DATASOURCE_USERNAME SPRING_DATASOURCE_PASSWORD
unset SPRING_DATA_REDIS_HOST SPRING_DATA_REDIS_PORT
export SPRING_PROFILES_ACTIVE="${SPRING_PROFILES_ACTIVE:-local}"

echo "==> API → http://localhost:${SERVER_PORT:-8080}/api/v1/health  (profile=$SPRING_PROFILES_ACTIVE)"
exec mvn -q spring-boot:run -Dspring-boot.run.profiles="$SPRING_PROFILES_ACTIVE"
