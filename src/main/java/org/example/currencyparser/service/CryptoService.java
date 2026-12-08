package org.example.currencyparser.service;

import org.example.currencyparser.model.CryptoAsset;
import org.example.currencyparser.model.CryptoQuote;
import org.example.currencyparser.client.CoinMarketCapClient;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CryptoService {

    private final List<CryptoAsset> supportedAssets = List.of(
            new CryptoAsset("Bitcoin", "BTC", "bitcoin"),
            new CryptoAsset("Ethereum", "ETC", "ethereum"),
            new CryptoAsset("Solana", "SOL", "solana"),
            new CryptoAsset("BNB", "BNB", "bnb"),
            new CryptoAsset("XRP", "XRP", "xrp"));

    public List<CryptoAsset> getSupportedAssets() {
        return supportedAssets;
    }

    private final CoinMarketCapClient coinMarketCapClient;

    public CryptoService(CoinMarketCapClient coinMarketCapClient) {
        this.coinMarketCapClient = coinMarketCapClient;
    }

    public Optional<CryptoQuote> getLatestQuote(String symbol) {
        return supportedAssets.stream()
                .filter(asset -> asset.symbol().equalsIgnoreCase(symbol))
                .findFirst()
                .map(coinMarketCapClient::fetchQuote);
    }
}
