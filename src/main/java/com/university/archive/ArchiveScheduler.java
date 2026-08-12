package com.university.archive;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Schedules periodic archival tasks (daily, weekly, monthly).
 * This class is initialized at application startup and runs in the background.
 */
public class ArchiveScheduler {

    private static final Logger logger = LoggerFactory.getLogger(ArchiveScheduler.class);
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    private final StudentArchiveService studentArchiveService;
    private final EnrollmentArchiveService enrollmentArchiveService;

    public ArchiveScheduler() {
        this.studentArchiveService = new StudentArchiveService();
        this.enrollmentArchiveService = new EnrollmentArchiveService();
    }

    /**
     * Starts all archival jobs.
     */
    public void start() {
        // Run student archive every Sunday at 3:00 AM (weekly)
        scheduler.scheduleAtFixedRate(
            () -> {
                logger.info("Running student archival job...");
                try {
                    int count = studentArchiveService.archiveOldStudents();
                    logger.info("Student archive completed: {} records moved.", count);
                } catch (Exception e) {
                    logger.error("Error in student archival job", e);
                }
            },
            0,
            7, TimeUnit.DAYS
        );

        // Run enrollment archive on the 1st day of every month (monthly)
        scheduler.scheduleAtFixedRate(
            () -> {
                logger.info("Running enrollment archival job...");
                try {
                    int count = enrollmentArchiveService.archiveOldEnrollments();
                    logger.info("Enrollment archive completed: {} records moved.", count);
                } catch (Exception e) {
                    logger.error("Error in enrollment archival job", e);
                }
            },
            0,
            30, TimeUnit.DAYS   // approximately monthly
        );

        logger.info("ArchiveScheduler started. Student archive weekly, enrollment archive monthly.");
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
        logger.info("ArchiveScheduler stopped.");
    }
}