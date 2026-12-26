package org.example.currencyparser.service;

import org.example.currencyparser.model.StoredQuote;
import org.example.currencyparser.repository.QuoteRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;

@Service
public class QuoteHistoryService {

    private final QuoteRepository quoteRepository;

    public QuoteHistoryService(QuoteRepository quoteRepository) {
        this.quoteRepository = quoteRepository;
    }

    public List<StoredQuote> findQuotes(
            String symbol,
            LocalDate date,
            String sort,
            String direction) {

        if (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc")) {
            throw new IllegalArgumentException(
                    "Direction must be asc or desc");
        }

        boolean descending = direction.equalsIgnoreCase("desc");

        Comparator<BigDecimal> numbers = descending
                ? Comparator.reverseOrder()
                : Comparator.naturalOrder();

        Comparator<Instant> times = descending
                ? Comparator.reverseOrder()
                : Comparator.naturalOrder();

        Comparator<String> strings = descending
                ? Comparator.reverseOrder()
                : Comparator.naturalOrder();

        // Пропущенные числовые значения остаются в конце при любом направлении
        // сортировки
        Comparator<StoredQuote> comparator = switch (sort) {
            case "price" -> Comparator.comparing(
                    row -> row.quote().price(),
                    Comparator.nullsLast(numbers));

            case "change24h" -> Comparator.comparing(
                    row -> row.quote().percentChange24h(),
                    Comparator.nullsLast(numbers));

            case "symbol" -> Comparator.comparing(
                    row -> row.quote().symbol(),
                    strings);

            case "collectedAt" -> Comparator.comparing(
                    StoredQuote::collectedAt,
                    times);

            default -> throw new IllegalArgumentException(
                    "Unknown sort field: " + sort);
        };

        // For a selective daily request, avoid materializing unrelated rows
        // and scheduling parallel work on a small result.
        if (symbol != null && date != null) {
            var rows = quoteRepository.findDay(symbol, date);
            return rows.stream().sorted(comparator.thenComparingLong(StoredQuote::id)).toList();
        }

        // Дату сбора определеям по UTC. При равных значениях сортируем по ID
        return quoteRepository.findAll()
                .parallelStream()
                .filter(row -> symbol == null
                        || row.quote().symbol().equalsIgnoreCase(symbol))
                .filter(row -> date == null
                        || row.collectedAt()
                                .atOffset(ZoneOffset.UTC)
                                .toLocalDate()
                                .equals(date))
                .sorted(comparator.thenComparingLong(StoredQuote::id))
                .toList();
    }
}
