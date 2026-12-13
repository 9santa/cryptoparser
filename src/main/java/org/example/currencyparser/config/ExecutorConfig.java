package org.example.currencyparser.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Configuration
public class ExecutorConfig {

    @Bean(destroyMethod = "shutdown")
    public ExecutorService cryptoExecutor() {

        // Два потока выполняют запросы, а при заполнении очереди новые задачи
        // отклоняются.
        return new ThreadPoolExecutor(
                2,
                2,
                0L,
                TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(20),
                Thread.ofPlatform()
                        .name("crypto-pool-", 1)
                        .daemon(false)
                        .factory(),
                new ThreadPoolExecutor.AbortPolicy());
    }
}
