package org.example.currencyparser.controller;

import org.example.currencyparser.model.StoredQuote;
import org.example.currencyparser.service.QuoteHistoryService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/crypto")
public class QuoteHistoryController {

    private final QuoteHistoryService historyService;

    public QuoteHistoryController(
            QuoteHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping("/answer")
    public List<StoredQuote> getResults(
            @RequestParam(name = "symbol", required = false) String symbol,

            @RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,

            @RequestParam(name = "sort", defaultValue = "collectedAt") String sort,

            @RequestParam(name = "direction", defaultValue = "desc") String direction) {
        try {
            return historyService.findQuotes(
                    symbol,
                    date,
                    sort,
                    direction);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    e.getMessage());
        }
    }
}
