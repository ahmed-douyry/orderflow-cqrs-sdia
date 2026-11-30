#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
compose=(docker compose --profile app)
build=(--build)
if [[ "${1:-}" == "--no-build" ]]; then build=(--no-build); fi

# Démarrage progressif pour éviter dix initialisations Java simultanées.
"${compose[@]}" up -d mysql axonserver kafka keycloak
"${compose[@]}" up -d "${build[@]}" --wait --wait-timeout 900 discovery-service config-service

for spec in customer-command-service:8081 customer-query-service:8082 inventory-command-service:8083 inventory-query-service:8084 order-command-service:8085 order-query-service:8086 analytics-service:8087 gateway-service:8888; do
  service="${spec%:*}"
  port="${spec##*:}"
  echo "Démarrage : $service"
  "${compose[@]}" up -d "${build[@]}" --no-deps "$service"
  ready=false
  for attempt in $(seq 1 90); do
    if "${compose[@]}" exec -T "$service" wget -q -O /dev/null "http://127.0.0.1:$port/actuator/health" 2>/dev/null; then
      ready=true
      break
    fi
    sleep 10
  done
  if [[ "$ready" != true ]]; then
    "${compose[@]}" logs --tail=80 "$service"
    echo "Démarrage incomplet : $service" >&2
    exit 1
  fi
done
"${compose[@]}" up -d "${build[@]}" --no-deps frontend
python3 scripts/wait-ready.py
echo "Application : http://localhost:3000"
