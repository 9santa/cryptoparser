package org.example.currencyparser.client;

import org.example.currencyparser.dto.CmcResponse;
import org.example.currencyparser.model.CryptoAsset;
import org.example.currencyparser.model.CryptoQuote;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

@Component
public class CoinMarketCapClient {

    private final WebClient webClient;

    private final MeterRegistry registry;
    private final Timer success;
    private final Timer failure;

    public CoinMarketCapClient(WebClient.Builder builder, MeterRegistry registry) {
        this.registry = registry;
        this.success = timer(registry, "success");
        this.failure = timer(registry, "error");
        this.webClient = builder
                .baseUrl("https://pro-api.coinmarketcap.com")
                .build();
    }

    private static Timer timer(MeterRegistry registry, String result) {
        return Timer.builder("crypto.fetch")
                .tag("result", result)
                .publishPercentileHistogram()
                .register(registry);
    }

    public CryptoQuote fetchQuote(CryptoAsset asset) {
        Timer.Sample sample = Timer.start(registry);
        Timer outcome = failure;
        try {
            CryptoQuote quote = loadQuote(asset);
            outcome = success;
            return quote;
        } finally {
            sample.stop(outcome);
        }
    }

    private CryptoQuote loadQuote(CryptoAsset asset) {

        return parse(asset, download(asset));
    }

    private CmcResponse download(CryptoAsset asset) {
        // Запрос выполняется синхронно и ждет ответа не больше 10 секунд
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/public-api/v3/cryptocurrency/quotes/latest")
                        .queryParam("slug", asset.slug())
                        .queryParam("convert", "USD")
                        .build())
                .retrieve()
                .bodyToMono(CmcResponse.class)
                .block(Duration.ofSeconds(10));

    }

    private CryptoQuote parse(CryptoAsset asset, CmcResponse response) {
        if (response == null || response.data() == null) {
            throw new IllegalStateException("Empty CoinMarketCap response");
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
