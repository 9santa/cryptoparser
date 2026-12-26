#!/usr/bin/env bash
set -euo pipefail
sleep 7
mkdir -p perf/results
curl -fsS 'http://127.0.0.1:16686/api/traces?service=currency-parser&limit=100&lookback=1h' > perf/results/traces.json
jq -r '["trace","stage","ms"],(.data[].spans[] | select(.operationName|test("Quote|Crypto|CoinMarket|download|parse|collectToFile|saveAll|findDay")) | [.traceID,.operationName,(.duration/1000)]) | @tsv' perf/results/traces.json | tee perf/results/stages.tsv
