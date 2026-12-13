package org.example.currencyparser.client;

import org.example.currencyparser.dto.CmcResponse;
import org.example.currencyparser.model.CryptoAsset;
import org.example.currencyparser.model.CryptoQuote;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

@Component
public class CoinMarketCapClient {

    private final WebClient webClient;

    public CoinMarketCapClient(WebClient.Builder builder) {
        this.webClient = builder
                .baseUrl("https://pro-api.coinmarketcap.com")
                .build();
    }

    public CryptoQuote fetchQuote(CryptoAsset asset) {

        // Запрос выполняется синхронно и ждет ответа не больше 10 секунд
        CmcResponse response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/public-api/v3/cryptocurrency/quotes/latest")
                        .queryParam("slug", asset.slug())
                        .queryParam("convert", "USD")
                        .build())
                .retrieve()
                .bodyToMono(CmcResponse.class)
                .block(Duration.ofSeconds(10));

        if (response == null || response.data() == null) {
            throw new IllegalStateException("Empty CoinMarketCap reposponse");
        }

        // CoinMarketCap передает собственный код ошибки в теле ответа
        if (response.status() == null || !"0".equals(response.status().errorCode())) {
            throw new IllegalStateException("CoinMarketCap API error");
        }

        CmcResponse.Asset coin = response.data().stream()
                .filter(item -> asset.slug().equals(item.slug()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Asset not found: " + asset.slug()));

        CmcResponse.Quote quote = coin.quote().stream()
                .filter(item -> "USD".equals(item.symbol()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("USD quote not found"));

        return new CryptoQuote(
                coin.id(),
                coin.name(),
                coin.symbol(),
                quote.symbol(),
                quote.price(),
                quote.percentChange24h(),
                quote.marketCap(),
                quote.volume24h(),
                quote.lastUpdated());
    }
}
