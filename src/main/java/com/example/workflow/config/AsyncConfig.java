package com.example.workflow.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

@Configuration
@EnableAsync
public class AsyncConfig {

    @Value("${workflow.executor.core-pool-size}")
    private int corePoolSize;

    @Value("${workflow.executor.max-pool-size}")
    private int maxPoolSize;

    @Value("${workflow.executor.queue-capacity}")
    private int queueCapacity;

    @Value("${workflow.executor.thread-name-prefix}")
    private String threadNamePrefix;

    @Bean(name = "workflowExecutorService", destroyMethod = "shutdown")
    public ExecutorService workflowExecutorService() {
        return new ThreadPoolExecutor(
                corePoolSize,
                maxPoolSize,
                60L,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(queueCapacity),
                runnable -> {
                    Thread thread = new Thread(runnable);
                    thread.setName(threadNamePrefix + thread.getId());
                    thread.setDaemon(false);
                    return thread;
                },
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }
}
