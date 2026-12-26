package org.example.currencyparser;

import org.example.currencyparser.service.QuoteHistoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.jdbc.core.JdbcTemplate;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("perf")
class DayQueryTest {
    @Autowired QuoteHistoryService history;
    @Autowired JdbcTemplate db;

    @Test void matchesReferenceIncludingMidnightAndOrder() {
        var day = LocalDate.of(2026, 12, 3);
        var expected = history.findQuotes(null, day, "price", "desc").stream()
                .filter(row -> row.quote().symbol().equals("BTC")).toList();
        assertEquals(288, expected.size());
        assertEquals(expected, history.findQuotes("btc", day, "price", "desc"));
        assertTrue(history.findQuotes("BTC", day.minusYears(1), "price", "asc").isEmpty());
        System.out.println(db.queryForObject("""
            EXPLAIN ANALYZE SELECT * FROM crypto_quotes
            WHERE coin_symbol = 'BTC'
            AND collected_at >= TIMESTAMP WITH TIME ZONE '2026-12-03 00:00:00+00:00'
            AND collected_at < TIMESTAMP WITH TIME ZONE '2026-12-04 00:00:00+00:00'
            """, String.class));
    }
}
