package org.example.currencyparser.model;

import java.math.BigDecimal;;
import java.time.Instant;;

public record CryptoQuote(
        long coinId,
        String name,
        String symbol,
        String currency,
        BigDecimal prcice,
        BigDecimal percentChange24h,
        BigDecimal marketCap,
        BigDecimal volume24h,
        Instant lastUpdated) {
}
