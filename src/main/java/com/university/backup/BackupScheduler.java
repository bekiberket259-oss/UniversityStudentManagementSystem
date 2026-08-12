package com.university.backup;

import com.university.async.TaskExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Schedules periodic database backups using a background scheduler.
 * Daily backups run at a configurable time (default 2:00 AM).
 */
public class BackupScheduler {

    private static final Logger logger = LoggerFactory.getLogger(BackupScheduler.class);
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final BackupService backupService;

    public BackupScheduler() {
        this.backupService = new BackupService();
    }

    /**
     * Starts the backup schedule (daily at 2:00 AM by default).
     * The actual backup work is submitted to the async TaskExecutor
     * so that the scheduler thread does not block.
     */
    public void start() {
        long initialDelay = computeDelayUntil(2, 0); // 2:00 AM
        long period = TimeUnit.DAYS.toMillis(1);

        scheduler.scheduleAtFixedRate(() -> {
            logger.info("Triggering scheduled database backup...");
            TaskExecutor.submit(() -> {
                try {
                    String filePath = backupService.performBackup("daily");
                    if (filePath != null) {
                        logger.info("Scheduled backup completed: {}", filePath);
                    }
                } catch (Exception e) {
                    logger.error("Scheduled backup failed", e);
                }
            });
        }, initialDelay, period, TimeUnit.MILLISECONDS);

        logger.info("BackupScheduler started. First backup in {} ms.", initialDelay);
    }

    /**
     * Shuts down the scheduler gracefully.
     */
    public void stop() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(60, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
        logger.info("BackupScheduler stopped.");
    }

    /**
     * Computes the delay in milliseconds until the next occurrence of the given hour and minute.
     */
    private long computeDelayUntil(int targetHour, int targetMinute) {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        java.time.LocalDateTime nextRun = now.withHour(targetHour).withMinute(targetMinute).withSecond(0);
        if (now.compareTo(nextRun) > 0) {
            nextRun = nextRun.plusDays(1);
        }
        return java.time.Duration.between(now, nextRun).toMillis();
    }
}