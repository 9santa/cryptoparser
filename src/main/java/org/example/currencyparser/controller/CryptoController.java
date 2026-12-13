package org.example.currencyparser.controller;

import org.example.currencyparser.model.CryptoAsset;
import org.example.currencyparser.model.CryptoQuote;
import org.example.currencyparser.service.CryptoService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.concurrent.RejectedExecutionException;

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

    @GetMapping("/latest/executor")
    public List<CryptoQuote> getLatestQuotesExecutor() {

        try {
            return cryptoService.getLatestQuotesExecutor();

        } catch (RejectedExecutionException e) {

            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Crypto executor is overloaded", e);
        }
    }

    @PostMapping("/collect")
    public List<CryptoQuote> collect() {
        try {
            return cryptoService.collectToFile();
        } catch (RejectedExecutionException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Service is busy or shutting down",
                    e);
        }
    }
}
