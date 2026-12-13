package org.example.currencyparser.model;

import java.time.Instant;

public record StoredQuote(
        lnog id,
        CryptoQuote quote,
        Instant collectedAt) {
}
