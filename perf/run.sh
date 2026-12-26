#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
out="results/${1:-before}-$(date +%Y%m%d-%H%M%S)"
mkdir -p "$out"
url='http://127.0.0.1:8080/api/crypto/answer?symbol=BTC&date=2026-12-03&sort=price&direction=desc'
act=http://127.0.0.1:9091/actuator
curl -fsS "$url" | jq -e 'length == 288 and all(.[]; .quote.symbol == "BTC" and (.collectedAt | startswith("2026-12-03")))' >/dev/null
curl -fsS "$act/health" > "$out/health.json"
jmeter -n -t history.jmx -Jusers=8 -Jseconds=20 -l "$out/warmup.jtl" -j "$out/warmup.log"
jmeter -n -t history.jmx -Jusers=8 -Jseconds=90 -l "$out/run.jtl" -j "$out/run.log" -e -o "$out/html" &
pid=$!
sleep 20
curl -fsS "$act/threaddump" > "$out/threads.json" || echo 'Thread dump unavailable' >&2
wait "$pid"
curl -fsS "$act/prometheus" > "$out/metrics.txt"
curl -fsS "$act/metrics/http.server.requests?tag=uri%3A%2Fapi%2Fcrypto%2Fanswer" > "$out/http.json"
echo "$out"
jq '.Total' "$out/html/statistics.json"
