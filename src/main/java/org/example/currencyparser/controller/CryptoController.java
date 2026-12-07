package org.example.currencyparser.controller;

import org.example.currencyparser.model.CryptoAsset;
import org.example.currencyparser.service.CryptoService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
