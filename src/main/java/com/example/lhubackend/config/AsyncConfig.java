package com.example.lhubackend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * 異步執行配置
 * 用於檔案操作等非同步任務
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    /**
     * 檔案操作專用的執行器
     */
    @Bean(name = "fileTaskExecutor")
    public Executor fileTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("FileTask-");
        executor.setRejectedExecutionHandler((r, ex) -> {
            // 當線程池滿時，在主線程中執行
            r.run();
        });
        executor.initialize();
        return executor;
    }
}
