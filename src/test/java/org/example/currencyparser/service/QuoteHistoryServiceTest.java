package org.example.currencyparser.service;

import org.example.currencyparser.model.CryptoQuote;
import org.example.currencyparser.model.StoredQuote;
import org.example.currencyparser.repository.QuoteRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class QuoteHistoryServiceTest {

    private QuoteHistoryService service;

    @BeforeEach
    void setUp() {
        QuoteRepository repository = mock(QuoteRepository.class);

        when(repository.findAll()).thenReturn(List.of(
                createQuote(1, "BTC", "90000",
                        "2026-12-12T10:00:00Z"),

                createQuote(2, "ETH", "3000",
                        "2026-12-12T10:00:00Z"),

                createQuote(3, "BTC", "91000",
                        "2026-12-13T10:00:00Z")));

        service = new QuoteHistoryService(repository);
    }

    @Test
    void shouldFilterBySymbol() {
        var result = service.findQuotes(
                "BTC", null, "price", "asc");

        assertEquals(2, result.size());

        assertTrue(result.stream()
                .allMatch(row -> row.quote().symbol().equals("BTC")));
    }

    @Test
    void shouldFilterByDate() {
        var result = service.findQuotes(
                null,
                LocalDate.of(2026, 12, 12),
                "price",
                "asc");

        assertEquals(2, result.size());

        assertTrue(result.stream()
                .noneMatch(row -> row.id() == 3));
    }

    @Test
    void shouldSortByPriceDescending() {
        var result = service.findQuotes(
                null, null, "price", "desc");

        assertEquals(
                List.of(3L, 1L, 2L),
                result.stream().map(StoredQuote::id).toList());
    }

    @Test
    void shouldRejectInvalidSortField() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.findQuotes(
                        null, null, "invalid", "asc"));
    }

    private StoredQuote createQuote(
            long id,
            String symbol,
            String price,
            String timestamp) {
        Instant time = Instant.parse(timestamp);

        CryptoQuote quote = new CryptoQuote(
                id,
                symbol,
                symbol,
                "USD",
                new BigDecimal(price),
                BigDecimal.ONE,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                time);

        return new StoredQuote(id, quote, time);
    }
}
