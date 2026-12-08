package org.example.currencyparser.controller;

import org.example.currencyparser.model.CryptoAsset;
import org.example.currencyparser.model.CryptoQuote;
import org.example.currencyparser.service.CryptoService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@RestController
@RequestMapping("/api/crypto")
public class CryptoController {

    private final CryptoService cryptoService;

    public CryptoController(CryptoService cryptoService) {
        this.cryptoService = cryptoService;
    }

    @GetMapping("/assets")
    public List<CryptoAsset> getAssets() {
        return cryptoService.getSupportedAssets();
    }

    @GetMapping("/latest/{symbol}")
    public ResponseEntity<CryptoQuote> getLatestQuote(@PathVariable("symbol") String symbol) {
        return ResponseEntity.of(
                cryptoService.getLatestQuote(symbol));
    }

    @GetMapping("/latest")
    public List<CryptoQuote> getLatestQuotes() {
        return cryptoService.getLatestQuotes();
    }

    @GetMapping("/latest/parallel")
    public List<CryptoQuote> getLatestQuotesParallel() {
        return cryptoService.getLatestQuotesParallel();
    }
}
