package com.university.async;

import com.university.backup.BackupService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A background task that performs a database backup.
 * Calls the BackupService (which handles the actual backup logic).
 */
public class BackupTask implements Runnable {

    private static final Logger logger = LoggerFactory.getLogger(BackupTask.class);

    private final String backupType;  // "full", "incremental", etc.

    public BackupTask(String backupType) {
        this.backupType = backupType;
    }

    @Override
    public void run() {
        try {
            logger.info("Starting {} backup task...", backupType);
            BackupService service = new BackupService();
            service.performBackup(backupType);
            logger.info("{} backup completed successfully.", backupType);
        } catch (Exception e) {
            logger.error("{} backup failed", backupType, e);
        }
    }
}