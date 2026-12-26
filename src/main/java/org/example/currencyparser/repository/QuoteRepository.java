package org.example.currencyparser.repository;

import org.example.currencyparser.model.CryptoQuote;
import org.example.currencyparser.model.StoredQuote;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Repository
public class QuoteRepository {

    private final JdbcTemplate jdbcTemplate;

    public QuoteRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Вся партия котировок сохраняется в одной транзакции
    @Transactional
    public void saveAll(
            List<CryptoQuote> quotes,
            Instant collectedAt) {

        String sql = """
                INSERT INTO crypto_quotes (
                    coin_id,
                    coin_name,
                    coin_symbol,
                    quote_currency,
                    price,
                    percent_change_24h,
                    market_cap,
                    volume_24h,
                    last_updated,
                    collected_at
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        // Для столбцов с часовым поясом привод время относительно UTC
        List<Object[]> rows = quotes.stream()
                .map(quote -> new Object[] {
                        quote.coinId(),
                        quote.name(),
                        quote.symbol(),
                        quote.currency(),
                        quote.price(),
                        quote.percentChange24h(),
                        quote.marketCap(),
                        quote.volume24h(),
                        quote.lastUpdated() == null
                                ? null
                                : quote.lastUpdated().atOffset(ZoneOffset.UTC),
                        collectedAt.atOffset(ZoneOffset.UTC)
                })
                .toList();

        jdbcTemplate.batchUpdate(sql, rows);
    }

    public List<StoredQuote> findAll() {
        return read("SELECT * FROM crypto_quotes");
    }

    public List<StoredQuote> findDay(String symbol, LocalDate day) {
        // Stored tickers are uppercase. Keep indexed columns free of functions.
        OffsetDateTime start = day.atStartOfDay().atOffset(ZoneOffset.UTC);
        return read("""
                SELECT * FROM crypto_quotes
                WHERE coin_symbol = ? AND collected_at >= ? AND collected_at < ?
                """, symbol.toUpperCase(Locale.ROOT), start, start.plusDays(1));
    }

    private List<StoredQuote> read(String sql, Object... args) {
        return jdbcTemplate.query(sql, (rs, rowNum) -> {

                    OffsetDateTime lastUpdated = rs.getObject(
                            "last_updated",
                            OffsetDateTime.class);

                    CryptoQuote quote = new CryptoQuote(
                            rs.getLong("coin_id"),
                            rs.getString("coin_name"),
                            rs.getString("coin_symbol"),
                            rs.getString("quote_currency"),
                            rs.getBigDecimal("price"),
                            rs.getBigDecimal("percent_change_24h"),
                            rs.getBigDecimal("market_cap"),
                            rs.getBigDecimal("volume_24h"),
                            lastUpdated == null
                                    ? null
                                    : lastUpdated.toInstant());

                    return new StoredQuote(
                            rs.getLong("id"),
                            quote,
                            rs.getObject(
                                    "collected_at",
                                    OffsetDateTime.class).toInstant());
                }, args);
    }
}
