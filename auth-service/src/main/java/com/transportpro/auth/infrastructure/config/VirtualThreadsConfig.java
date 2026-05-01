package com.transportpro.auth.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Virtual Threads Java 21 — configuration globale.
 * Tous les threads Tomcat, async et scheduled utilisent des virtual threads.
 */
@Configuration
@EnableAsync
@EnableScheduling
public class VirtualThreadsConfig {

    @Bean
    public Executor taskExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }

    @Bean
    public ThreadPoolTaskScheduler taskScheduler() {
        var scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(10);
        scheduler.setThreadFactory(Thread.ofVirtual().factory());
        scheduler.setThreadNamePrefix("vt-scheduler-");
        return scheduler;
    }
}
