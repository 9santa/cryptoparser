package org.example.currencyparser.storage;

import org.example.currencyparser.model.CryptoQuote;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.*;

@Component
public class QuoteFileWriter {

    private final Path filePath = Path.of("data", "quotes.tsv")

    private final BlockingQueue<FutureTask<Void>> queue = new ArrayBlockingQueue<>(100);

    private volatile boolean running = true;

    private Thread writerThread;

    @PostConstruct
    public void start() throws IOException {
        Files.createDirectories(filePath.getParent());

        writerThread = Thread.ofPlatform()
                .name("quote-file-writer")
                .daemon(true)
                .start(this::consume);
    }

    private void consume() {
        while (running || !queue.isEmpty()) {
            try {
                FutureTask<Void> task = queue.poll(250, TimeUnit.MILLISECONDS);

                if (task != null)
                    task.run();

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void saveAll(List<CryptoQuote> quotes) {
        List<CryptoQuote> snapshot = List.copyOf(quotes);
        Instant collectedAt = Instant.now();

        FutureTask<Void> task = new FutureTask<>(() -> {
            writeToFile(snapshot, collectedAt);
            return null;
        });

        enqueue(task);

        try {
            task.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("File writing interrupted", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Failed to write quotes", e.getCause());
        }
    }

    private synchronized void enqueue(FutureTask<Void> task) {
        if (!running) {
            throw new RejectedExecutionException("File writer is shutting down");
        }

        if (!queue.offer(task)) {
            throw new RejectedExecutionException("File writer queue is full");
        }
    }

    private void writeToFile(
            List<CryptoQuote> quotes,
            Instant collectedAt) throws IOException {

        StringBuilder content = new StringBuilder();

        if (!Files.exists(filePath) || Files.size(filePath) == 0) {
            content.append(
                    "coin_id\tname\tsymbol\tcurrency\tprice\t"
                            + "percent_change_24h\tmarket_cap\tvolume24_h\t"
                            + "last_updated\tcollected_at\n");
        }

        for (CryptoQuote quote : quotes) {
            content.append(quote.coinId()).append('\t')
                    .append(quote.name()).append('\t')
                    .append(quote.symbol()).append('\t')
                    .append(quote.currency()).append('\t')
                    .append(quote.price()).append('\t')
                    .append(quote.percentChange24h()).append('\t')
                    .append(quote.marketCap()).append('\t')
                    .append(quote.volume24h()).append('\t')
                    .append(quote.lastUpdated()).append('\t')
                    .append(collectedAt).append('\n');
        }

        Files.writeString(
            filePath,
            content,
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND,
        );

        System.out.printf(
            "[%s] Saved %d quotes%n",
            Thread.currentThread().getName(),
            quotes.size()
        );
    }

    @PreDestroy
    public void stop() {
        synchronized (this) {
            running = false;
        }

        if (writerThread == null)
            return;

        try {
            writerThread.join(5000);

            if (writerThread.isAlive()) {
                System.err.println("File writer did not finish in time");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
