package com.university.async;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Manages a thread pool for executing asynchronous tasks
 * (report generation, email sending, backups, etc.).
 */
public class TaskExecutor {

    private static final Logger logger = LoggerFactory.getLogger(TaskExecutor.class);
    private static final int POOL_SIZE = 10;
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(POOL_SIZE);

    // Private constructor to enforce singleton usage
    private TaskExecutor() {}

    /**
     * Submits a task to be executed asynchronously.
     * @param task the runnable task
     */
    public static void submit(Runnable task) {
        EXECUTOR.submit(task);
    }

    /**
     * Shuts down the executor gracefully.
     * Should be called at application shutdown.
     */
    public static void shutdown() {
        logger.info("Shutting down TaskExecutor...");
        EXECUTOR.shutdown();
        try {
            if (!EXECUTOR.awaitTermination(30, TimeUnit.SECONDS)) {
                EXECUTOR.shutdownNow();
                logger.warn("TaskExecutor forced shutdown after timeout.");
            }
        } catch (InterruptedException e) {
            EXECUTOR.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}