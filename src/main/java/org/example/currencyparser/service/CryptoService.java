package org.example.currencyparser.service;

import org.example.currencyparser.model.CryptoAsset;
import org.springframework.stereotype.Service;

import java.util.List;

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
}
