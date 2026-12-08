

## Ускорение при ручном использовании двух потоков vs sync
➜  ~ curl -sS -o /dev/null \
  -w 'Sequential: %{time_total}s (HTTP %{http_code})\n' \
  http://localhost:8080/api/crypto/latest
Sequential: 1.782221s (HTTP 200)
➜  ~ curl -sS -o /dev/null \
  -w 'Parallel: %{time_total}s (HTTP %{http_code})\n' \  
  http://localhost:8080/api/crypto/latest/parallel
Parallel: 0.592586s (HTTP 200)
