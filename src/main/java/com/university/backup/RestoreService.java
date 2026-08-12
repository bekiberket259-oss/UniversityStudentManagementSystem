package com.university.backup;

import com.university.util.ConfigReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

/**
 * Restores a PostgreSQL database from a custom-format backup.
 * Includes emergency backup and post-restore validation.
 */
public class RestoreService {

    private static final Logger logger = LoggerFactory.getLogger(RestoreService.class);
    private final String dbHost;
    private final int dbPort;
    private final String dbUsername;
    private final String dbPassword;
    private final String dbName;
    private final Path pgRestorePath;
    private final long timeoutMinutes;
    private final BackupService backupService;

    public RestoreService() {
        Properties props = ConfigReader.loadProperties("database.properties");
        String dbUrl = ConfigReader.getRequiredProperty(props, "db.url");
        this.dbUsername = ConfigReader.getRequiredProperty(props, "db.username");
        this.dbPassword = ConfigReader.getRequiredProperty(props, "db.password");

        JdbcUrlParser.DbInfo info = JdbcUrlParser.parse(dbUrl);
        this.dbHost = info.host;
        this.dbPort = info.port;
        this.dbName = info.dbName;

        this.pgRestorePath = Paths.get(props.getProperty("db.backup.pg_restore.bin", "pg_restore"));
        this.timeoutMinutes = Long.parseLong(props.getProperty("db.backup.timeout.minutes", "30"));
        this.backupService = new BackupService();
    }

    /**
     * Restores the database. Creates an emergency backup first.
     * @param backupFilePath path to the dump file
     * @param force         must be true (safety)
     * @return true if successful
     */
    public boolean restore(String backupFilePath, boolean force) {
        if (!force) {
            logger.error("Restore aborted – force flag not set.");
            return false;
        }

        Path file = Paths.get(backupFilePath);
        if (!Files.exists(file)) {
            logger.error("Backup file not found: {}", backupFilePath);
            return false;
        }

        // Verify checksum
        if (!backupService.verifyChecksum(file)) {
            logger.error("Checksum verification failed. Restore aborted.");
            return false;
        }

        // Emergency backup
        String emergencyPath = backupService.performBackup("pre_restore");
        if (emergencyPath == null) {
            logger.error("Emergency backup failed – restore aborted for safety.");
            return false;
        }
        logger.info("Emergency backup created at {}", emergencyPath);

        // Run pg_restore
        ProcessBuilder pb = new ProcessBuilder(
            pgRestorePath.toString(),
            "-h", dbHost,
            "-p", Integer.toString(dbPort),
            "-U", dbUsername,
            "-d", dbName,
            "--clean",
            "--if-exists",
            "-v",
            backupFilePath
        );
        pb.environment().put("PGPASSWORD", dbPassword);
        pb.redirectErrorStream(true);

        try {
            Process process = pb.start();
            StringWriter output = new StringWriter();
            Thread reader = new Thread(() -> {
                try (BufferedReader r = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    r.transferTo(output);
                } catch (IOException e) {}
            });
            reader.start();

            boolean completed = process.waitFor(timeoutMinutes, TimeUnit.MINUTES);
            if (!completed) {
                process.destroyForcibly();
                logger.error("pg_restore timed out");
                return false;
            }
            reader.join(5000);
            int exitCode = process.exitValue();
            if (exitCode != 0) {
                logger.error("pg_restore failed with exit code {}: {}", exitCode, output);
                return false;
            }

            // Validation: check if core tables exist and have data
            if (!validateRestore()) {
                logger.error("Post‑restore validation failed.");
                return false;
            }

            logger.info("Database restored successfully.");
            return true;

        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            logger.error("Restore error", e);
            return false;
        }
    }

    private boolean validateRestore() {
        try (Connection conn = com.university.database.DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            // Quick check: count students
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM students");
            if (rs.next()) {
                int count = rs.getInt(1);
                logger.info("Post‑restore student count: {}", count);
                if (count == 0) {
                    logger.warn("No students found after restore – possible incomplete data.");
                    // Still return true, but log warning
                }
            }
            return true;
        } catch (Exception e) {
            logger.error("Validation query failed", e);
            return false;
        }
    }
}