#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
for pidfile in work/pids/*.pid; do
  [[ -f "$pidfile" ]] || continue
  service="$(basename "$pidfile" .pid)"
  pid="$(cat "$pidfile")"
  if [[ "$(ps -p "$pid" -o args= 2>/dev/null || true)" == *"$service/target/$service-1.0.0-SNAPSHOT.jar"* ]]; then kill "$pid"; fi
  rm -f "$pidfile"
done
