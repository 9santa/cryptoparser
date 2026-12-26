-- Synthetic quotes only, isolated in-memory database for the perf profile.
INSERT INTO crypto_quotes (coin_id,coin_name,coin_symbol,quote_currency,price,
 percent_change_24h,market_cap,volume_24h,last_updated,collected_at)
SELECT 1+MOD(x,5), 'Synthetic',
 CASE MOD(x,5) WHEN 0 THEN 'BTC' WHEN 1 THEN 'ETH'
 WHEN 2 THEN 'SOL' WHEN 3 THEN 'BNB' ELSE 'XRP' END,
 'USD', 100+MOD(x,1000), 1, 100000, 5000,
 DATEADD('MINUTE',x,TIMESTAMP WITH TIME ZONE '2026-12-01 00:00:00+00:00'),
 DATEADD('MINUTE',x,TIMESTAMP WITH TIME ZONE '2026-12-01 00:00:00+00:00')
FROM SYSTEM_RANGE(0,19999);
