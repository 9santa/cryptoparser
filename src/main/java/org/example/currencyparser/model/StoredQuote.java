package org.example.currencyparser.model;

import java.time.Instant;

public record StoredQuote(
        long id,
        CryptoQuote quote,
        Instant collectedAt) {
}
