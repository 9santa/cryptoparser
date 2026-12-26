#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
docker compose -f perf/compose.yaml --profile trace up -d jaeger
./mvnw -q -DskipTests package
agent=target/otel.jar
if [[ ! -s "$agent" ]]; then
  curl -fsSL --retry 2 https://repo.maven.apache.org/maven2/io/opentelemetry/javaagent/opentelemetry-javaagent/2.21.0/opentelemetry-javaagent-2.21.0.jar -o "$agent.tmp"
  mv "$agent.tmp" "$agent"
fi
export OTEL_SERVICE_NAME=currency-parser
export OTEL_EXPORTER_OTLP_ENDPOINT=http://127.0.0.1:4318
export OTEL_EXPORTER_OTLP_PROTOCOL=http/protobuf
export OTEL_METRICS_EXPORTER=none OTEL_LOGS_EXPORTER=none OTEL_TRACES_EXPORTER=otlp
p=org.example.currencyparser
export OTEL_INSTRUMENTATION_METHODS_INCLUDE="$p.service.CryptoService[collectToFile,getLatestQuotesExecutor];$p.client.CoinMarketCapClient[fetchQuote,download,parse];$p.repository.QuoteRepository[saveAll,findDay];$p.service.QuoteHistoryService[findQuotes];$p.storage.QuoteFileWriter[saveAll]"
exec java -javaagent:"$agent" -jar target/currency-parser-0.0.1-SNAPSHOT.jar --spring.profiles.active=perf
