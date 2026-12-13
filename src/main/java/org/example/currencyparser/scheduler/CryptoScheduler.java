package org.example.currencyparser.scheduler;

import org.example.currencyparser.service.CryptoService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@Component
@ConditionalOnProperty(name = "crypto.scheduler.enabled", havingValue = "true", matchIfMissing = true)
public class CryptoScheduler {

    private static final Logger log = LoggerFactory.getLogger(CryptoScheduler.class);

    private final CryptoService cryptoService;

    public CryptoScheduler(CryptoService cryptoService) {
        this.cryptoService = cryptoService;
    }

    // Интервал отсчитывается от завершения предыдующего запуска
    @Scheduled(fixedDelayString = "${crypto.scheduler.delay:300000}", initialDelayString = "${crypto.scheduler.initial-delay:30000}")
    public void collectQuotes() {
        log.info("Scheduled collection started");

        try {
            var quotes = cryptoService.collectToFile();

            log.info("Collected {} quotes", quotes.size());

        } catch (RuntimeException e) {
            log.warn("Scheduled collection failed: {}", e.getMessage());
        }
    }
}
