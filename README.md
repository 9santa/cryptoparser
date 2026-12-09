

## Ускорение при ручном использовании двух потоков vs sync
➜  ~ curl -sS -o /dev/null \
  -w 'Sequential: %{time_total}s (HTTP %{http_code})\n' \
  http://localhost:8080/api/crypto/latest
Sequential: 1.782221s (HTTP 200)
➜  ~ curl -sS -o /dev/null \
  -w 'Parallel: %{time_total}s (HTTP %{http_code})\n' \  
  http://localhost:8080/api/crypto/latest/parallel
Parallel: 0.592586s (HTTP 200)


## Демонстрация через Executor
➜  ~ curl -s http://localhost:8080/api/crypto/latest/executor | jq .
[
  {
    "coinId": 1,
    "name": "Bitcoin",
    "symbol": "BTC",
    "currency": "USD",
    "prcice": 48361.498737862006,
    "percentChange24h": 1.680946161748,
    "marketCap": 973029727493.37822106955,
    "volume24h": 27113199783.5593719482421875,
    "lastUpdated": "2026-12-09T08:47:05Z"
  },
  {
    "coinId": 1027,
    "name": "Ethereum",
    "symbol": "ETH",
    "currency": "USD",
    "prcice": 1443.215888651894,
    "percentChange24h": 0.2446969353,
    "marketCap": 176487993649.814872182551453887,
    "volume24h": 9908109297.106779098510742188,
    "lastUpdated": "2026-12-09T08:47:05Z"
  },
  {
    "coinId": 5426,
    "name": "Solana",
    "symbol": "SOL",
    "currency": "USD",
    "prcice": 60.44283348590022,
    "percentChange24h": 1.578768311826,
    "marketCap": 35894952739.775946804799068324,
    "volume24h": 2447382121.653615474700927734,
    "lastUpdated": "2026-12-09T08:47:05Z"
  },
  {
    "coinId": 1839,
    "name": "BNB",
    "symbol": "BNB",
    "currency": "USD",
    "prcice": 449.8867565029614,
    "percentChange24h": 0.106078680328,
    "marketCap": 59164107964.407000296786772,
    "volume24h": 794322746.334135532379150391,
    "lastUpdated": "2026-12-09T08:47:05Z"
  },
  {
    "coinId": 52,
    "name": "XRP",
    "symbol": "XRP",
    "currency": "USD",
    "prcice": 0.7990396269256115,
    "percentChange24h": 1.19540923338,
    "marketCap": 50936071264.414524690967179,
    "volume24h": 1333324204.087247371673583984,
    "lastUpdated": "2026-12-09T08:47:05Z"
  }
]
