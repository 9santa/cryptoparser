package org.example.currencyparser;

import org.example.currencyparser.model.CryptoQuote;
import org.example.currencyparser.repository.QuoteRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "crypto.scheduler.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:crypto-test",
        "spring.sql.init.mode=always"
})
class CryptoParserApplicationTests {

    @Autowired
    private QuoteRepository repository;

    @Test
    void contextLoads() {
    }

    @Test
    void shouldSaveAndReadQuote() {
        Instant now = Instant.now();

        CryptoQuote quote = new CryptoQuote(
                1L,
                "Bitcoin",
                "BTC",
                "USD",
                new BigDecimal("90000"),
                BigDecimal.ONE,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                now);

        repository.saveAll(List.of(quote), now);

        assertTrue(repository.findAll().stream()
                .anyMatch(row -> row.quote().symbol().equals("BTC")
                        && row.quote().price()
                                .compareTo(quote.price()) == 0));
    }
}
