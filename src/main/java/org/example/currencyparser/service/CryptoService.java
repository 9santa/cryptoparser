package org.example.currencyparser.service;

import org.example.currencyparser.model.CryptoAsset;
import org.example.currencyparser.model.CryptoQuote;
import org.example.currencyparser.client.CoinMarketCapClient;
import org.example.currencyparser.storage.QuoteFileWriter;
import org.example.currencyparser.repository.QuoteRepository;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Qualifier;

import java.time.Instant;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class CryptoService {

    private final QuoteRepository quoteRepository;
    private final Counter savedRows;

    private final AtomicBoolean collecting = new AtomicBoolean(false);

    private final List<CryptoAsset> supportedAssets = List.of(
            new CryptoAsset("Bitcoin", "BTC", "bitcoin"),
            new CryptoAsset("Ethereum", "ETH", "ethereum"),
            new CryptoAsset("Solana", "SOL", "solana"),
            new CryptoAsset("BNB", "BNB", "bnb"),
            new CryptoAsset("XRP", "XRP", "xrp"));

    private final ExecutorService executor;

    private final QuoteFileWriter quoteFileWriter;

    public CryptoService(
            CoinMarketCapClient coinMarketCapClient,
            @Qualifier("cryptoExecutor") ExecutorService executor,
            QuoteFileWriter quoteFileWriter,
            QuoteRepository quoteRepository,
            MeterRegistry registry) {
        this.savedRows = registry.counter("crypto.db.rows");
        this.coinMarketCapClient = coinMarketCapClient;
        this.executor = executor;
        this.quoteFileWriter = quoteFileWriter;
        this.quoteRepository = quoteRepository;
    }

    public List<CryptoAsset> getSupportedAssets() {
        return supportedAssets;
    }

    private final CoinMarketCapClient coinMarketCapClient;

    public Optional<CryptoQuote> getLatestQuote(String symbol) {
        return supportedAssets.stream()
                .filter(asset -> asset.symbol().equalsIgnoreCase(symbol))
                .findFirst()
                .map(coinMarketCapClient::fetchQuote);
    }

    public List<CryptoQuote> getLatestQuotes() {
        return supportedAssets.stream()
                .map(coinMarketCapClient::fetchQuote)
                .toList();
    }

    /**
     * A helper method that creates a task for a worker thread.
     * Implementation of Runnable.run()
     *
     * @param assets:  list of cryptos which a specific worker thread is responsible
     *                 for
     * @param results: shared collection for successfully received quotes
     * @param errors:  shared collection of errors
     * @return Runnnable. Doesn't execute HTTP-requests.
     */
    private Runnable createWorker(
            List<CryptoAsset> assets,
            Map<String, CryptoQuote> results,
            Map<String, RuntimeException> errors) {
        return () -> {
            for (CryptoAsset asset : assets) {

                if (Thread.currentThread().isInterrupted())
                    return;

                try {
                    System.out.printf(
                            "[%s] Fetching %s%n",
                            Thread.currentThread().getName(),
                            asset.symbol());

                    CryptoQuote quote = coinMarketCapClient.fetchQuote(asset);

                    results.put(asset.symbol(), quote);

                } catch (RuntimeException e) {
                    errors.put(asset.symbol(), e);
                }
            }
        };
    }

    public List<CryptoQuote> getLatestQuotesParallel() {

        Map<String, CryptoQuote> results = new ConcurrentHashMap<>();
        Map<String, RuntimeException> errors = new ConcurrentHashMap<>();

        // При нечетном кол-ве валют первый поток берет на одну больше
        int middle = (supportedAssets.size() + 1) / 2;

        Thread worker1 = new Thread(
                createWorker(supportedAssets.subList(0, middle), results, errors),
                "crypto-worker-1");

        Thread worker2 = new Thread(
                createWorker(supportedAssets.subList(middle, supportedAssets.size()), results, errors),
                "crypto-worker-2");

        worker1.start();
        worker2.start();

        try {
            worker1.join();
            worker2.join();
        } catch (InterruptedException e) {
            worker1.interrupt();
            worker2.interrupt();

            Thread.currentThread().interrupt();

            throw new IllegalStateException("Collection interrupted", e);
        }

        if (!errors.isEmpty()) {
            throw new IllegalStateException(
                    "Failed to fetch: " + errors.keySet(),
                    errors.values().iterator().next());
        }

        if (results.size() != supportedAssets.size()) {
            throw new IllegalStateException("Incomplete collection");
        }

        // Восстанавливаем порядок валют из изходного списка
        return supportedAssets.stream()
                .map(asset -> results.get(asset.symbol()))
                .toList();
    }

    public List<CryptoQuote> getLatestQuotesExecutor() {

        List<Future<CryptoQuote>> futures = new ArrayList<>();
        boolean completed = false;

        try {
            // Отправляем все задачи
            for (CryptoAsset asset : supportedAssets) {

                Future<CryptoQuote> future = executor.submit(() -> {
                    System.out.printf(
                            "[%s] Fetching %s%n",
                            Thread.currentThread().getName(),
                            asset.symbol());

                    return coinMarketCapClient.fetchQuote(asset);
                });

                futures.add(future);
            }

            List<CryptoQuote> results = new ArrayList<>();

            // Ждем результаты в порядке отправки, сохраняя порядок валют в ответе
            for (Future<CryptoQuote> future : futures) {
                results.add(future.get());
            }

            completed = true;

            return results;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            throw new IllegalStateException("Collection interrupted", e);

        } catch (ExecutionException e) {

            throw new IllegalStateException("Failed to fetch crypto quote", e.getCause());

            // Отменяем незавершненные задачи при ошибке
        } finally {

            if (!completed) {
                futures.forEach(future -> future.cancel(true));
            }
        }
    }

    public List<CryptoQuote> collectToFile() {
        // Ручной и плановый (scheduler) сбор используют один флаг, чтобы не выполняться
        // одновременно
        if (!collecting.compareAndSet(false, true)) {
            throw new RejectedExecutionException(
                    "Collection is already running");
        }

        try {
            List<CryptoQuote> quotes = getLatestQuotesExecutor();

            // У всей партии одно время сборы для базы и tsv-файла
            Instant collectedAt = Instant.now();

            quoteRepository.saveAll(quotes, collectedAt);
            // saveAll is a transactional call through a separate Spring bean.
            savedRows.increment(quotes.size());
            quoteFileWriter.saveAll(quotes, collectedAt);

            return quotes;
        } finally {
            collecting.set(false);
        }
    }
}
