#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p work/logs work/pids
for service in discovery-service config-service customer-command-service customer-query-service inventory-command-service inventory-query-service order-command-service order-query-service analytics-service gateway-service; do
  pidfile="work/pids/$service.pid"
  if [[ -f "$pidfile" ]] && kill -0 "$(cat "$pidfile")" 2>/dev/null; then continue; fi
  nohup java -Xms32m -Xmx128m -XX:MaxMetaspaceSize=160m -XX:ReservedCodeCacheSize=32m -XX:ActiveProcessorCount=2 -Xss256k -jar "$service/target/$service-1.0.0-SNAPSHOT.jar" >"work/logs/$service.log" 2>&1 &
  echo $! > "$pidfile"
done
echo "Services en démarrage. Journaux : work/logs. Frontend : cd frontend && npm run dev"
