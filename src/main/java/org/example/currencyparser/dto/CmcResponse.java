package org.example.currencyparser.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CmcResponse(
        List<Asset> data,
        Status status) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Asset(
            long id,
            String name,
            String symbol,
            String slug,
            List<Quote> quote) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Quote(
            String symbol,
            BigDecimal price,

            @JsonProperty("percent_change_24h") BigDecimal percentChange24h,

            @JsonProperty("market_cap") BigDecimal marketCap,

            @JsonProperty("volume_24h") BigDecimal volume24h,

            @JsonProperty("last_updated") Instant lastUpdated) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Status(
            @JsonProperty("error_code") String errorCode,

            @JsonProperty("error_message") String errorMessage) {
    }
}
