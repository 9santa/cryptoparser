package org.example.currencyparser.model;

public record CryptoAsset(
        String name,
        String symbol,
        // slug - идентификатор криптовалюты, используемый в URL и поддерживаемый в
        // запросах к CMC API
        String slug) {

}
