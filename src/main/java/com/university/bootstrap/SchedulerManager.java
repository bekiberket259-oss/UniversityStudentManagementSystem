package com.university.bootstrap;

import com.university.archive.ArchiveScheduler;
import com.university.backup.BackupScheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Manages all background schedulers.
 */
public class SchedulerManager {

    private static final Logger logger = LoggerFactory.getLogger(SchedulerManager.class);
    private BackupScheduler backupScheduler;
    private ArchiveScheduler archiveScheduler;

    public void start() {
        try {
            backupScheduler = new BackupScheduler();
            backupScheduler.start();
            logger.info("Backup scheduler started");
        } catch (Exception e) {
            logger.error("Failed to start backup scheduler", e);
        }
        try {
            archiveScheduler = new ArchiveScheduler();
            archiveScheduler.start();
            logger.info("Archive scheduler started");
        } catch (Exception e) {
            logger.error("Failed to start archive scheduler", e);
        }
    }

    public void stop() {
        if (backupScheduler != null) {
            try { backupScheduler.stop(); } catch (Exception e) { logger.warn("Backup stop failed", e); }
        }
        if (archiveScheduler != null) {
            try { archiveScheduler.stop(); } catch (Exception e) { logger.warn("Archive stop failed", e); }
        }
    }
}