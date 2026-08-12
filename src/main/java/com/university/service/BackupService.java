package com.university.service;

/**
 * Service interface for database backup and restore operations.
 */
public interface BackupService {

    /**
     * Performs a full database backup and returns the file path.
     * @param backupType label (e.g., "daily", "manual", "pre_restore")
     * @return absolute path to the generated backup file, or null on failure
     */
    String performBackup(String backupType);

    /**
     * Restores the database from a backup file.
     * @param backupFilePath path to the .dump file
     * @param force must be true to proceed (safety flag)
     * @return true if restore succeeded
     */
    boolean restore(String backupFilePath, boolean force);

    /**
     * Verifies a backup file's checksum.
     */
    boolean verifyChecksum(String backupFilePath);

    /**
     * Returns the backup directory path.
     */
    String getBackupDirectory();
}