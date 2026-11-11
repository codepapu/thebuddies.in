#!/usr/bin/env bash
# Pre-push build gate: API compile + focused tests + web lint/build + Semgrep.
# Usage (repo root): ./scripts/git/build-gate.sh
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
cd "$ROOT"

echo "== build-gate: API compile =="
(cd apps/api && mvn -q -DskipTests compile)

echo "== build-gate: API AuthZ tests (one class at a time — OTP rate limit) =="
# Batching all classes in one Surefire JVM hits email OTP 429; run separately.
for t in PaymentAuthzTest TrustAuthzTest SubscriptionAuthzTest BookingChatAuthzTest CallAuthzTest NearbyAuthzTest; do
  echo "  -- $t"
  (cd apps/api && mvn -q -Dtest="$t" test)
done

echo "== build-gate: web lint =="
(cd apps/web && npm run lint)

echo "== build-gate: web build =="
(cd apps/web && npm run build)

echo "== build-gate: Semgrep =="
./scripts/git/semgrep-gate.sh

echo "build-gate: OK"
