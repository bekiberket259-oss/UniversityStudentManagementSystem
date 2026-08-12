package com.university.backup;

import com.university.util.ConfigReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Full production backup service for PostgreSQL.
 */
public class BackupService {

    private static final Logger logger = LoggerFactory.getLogger(BackupService.class);

    private final Path backupDir;
    private final String dbUrl;
    private final String dbUsername;
    private final String dbPassword;
    private final String dbName;
    private final String dbHost;
    private final int dbPort;

    private final Path pgDumpPath;
    private final long timeoutMinutes;
    private final boolean generateChecksum;
    private final int maxBackupCount;
    private final int maxBackupAgeDays;
    private final AtomicBoolean backupRunning = new AtomicBoolean(false);

    private final BackupHistoryDAO historyDAO = new BackupHistoryDAO();

    public BackupService() {
        Properties props = ConfigReader.loadProperties("database.properties");
        this.dbUrl = ConfigReader.getRequiredProperty(props, "db.url");
        this.dbUsername = ConfigReader.getRequiredProperty(props, "db.username");
        this.dbPassword = ConfigReader.getRequiredProperty(props, "db.password");

        JdbcUrlParser.DbInfo info = JdbcUrlParser.parse(dbUrl);
        this.dbHost = info.host;
        this.dbPort = info.port;
        this.dbName = info.dbName;

        String dirProp = props.getProperty("db.backup.dir", System.getProperty("user.home") + "/usms_backups");
        this.backupDir = Paths.get(dirProp);
        try { Files.createDirectories(backupDir); } catch (IOException e) { throw new RuntimeException(e); }

        this.pgDumpPath = Paths.get(props.getProperty("db.backup.pg_dump.bin", "pg_dump"));
        this.timeoutMinutes = Long.parseLong(props.getProperty("db.backup.timeout.minutes", "30"));
        this.generateChecksum = Boolean.parseBoolean(props.getProperty("db.backup.checksum", "true"));
        this.maxBackupCount = Integer.parseInt(props.getProperty("db.backup.retention.max.count", "30"));
        this.maxBackupAgeDays = Integer.parseInt(props.getProperty("db.backup.retention.max.days", "90"));
    }

    /**
     * Performs a backup of the database. Only one backup can run at a time.
     * @param backupType 'daily', 'manual', 'pre_restore'
     * @return path to backup file, or null if failure
     */
    public String performBackup(String backupType) {
        if (!backupRunning.compareAndSet(false, true)) {
            logger.warn("Backup already in progress – skipping {}", backupType);
            return null;
        }
        try {
            return doPerformBackup(backupType);
        } finally {
            backupRunning.set(false);
        }
    }

    private String doPerformBackup(String backupType) {
        // 1. Check disk space
        if (!checkDiskSpace()) {
            logBackupFailure(backupType, null, "Insufficient disk space");
            return null;
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = dbName + "_" + backupType + "_" + timestamp + ".dump";
        Path backupFile = backupDir.resolve(fileName);
        Path checksumFile = generateChecksum ? backupDir.resolve(fileName + ".sha256") : null;
        long fileSize = 0;
        String checksum = null;

        try {
            ProcessBuilder pb = new ProcessBuilder(
                pgDumpPath.toString(),
                "-Fc",
                "-h", dbHost,
                "-p", Integer.toString(dbPort),
                "-U", dbUsername,
                "-f", backupFile.toAbsolutePath().toString(),
                dbName
            );
            pb.environment().put("PGPASSWORD", dbPassword);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            StringWriter output = new StringWriter();
            Thread reader = new Thread(() -> {
                try (BufferedReader r = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    r.transferTo(output);
                } catch (IOException e) { /* ignore */ }
            });
            reader.start();

            boolean completed = process.waitFor(timeoutMinutes, TimeUnit.MINUTES);
            if (!completed) {
                process.destroyForcibly();
                logBackupFailure(backupType, null, "Timeout after " + timeoutMinutes + " min");
                deleteQuietly(backupFile);
                return null;
            }
            reader.join(5000);
            int exitCode = process.exitValue();
            if (exitCode != 0) {
                logBackupFailure(backupType, null, "pg_dump exit code " + exitCode + ": " + output.toString());
                deleteQuietly(backupFile);
                return null;
            }

            fileSize = Files.size(backupFile);
            if (fileSize == 0) {
                logBackupFailure(backupType, null, "Backup file is empty");
                deleteQuietly(backupFile);
                return null;
            }

            if (generateChecksum) {
                checksum = sha256Hex(backupFile);
                Files.writeString(checksumFile, checksum);
                logger.info("Checksum saved: {}", checksumFile);
            }

            // Retention
            purgeOldBackups();

            // Log success to database
            logBackupSuccess(backupType, fileName, fileSize, checksum);
            logger.info("Backup created: {} ({} bytes)", backupFile, fileSize);
            return backupFile.toAbsolutePath().toString();

        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            logBackupFailure(backupType, null, e.getMessage());
            deleteQuietly(backupFile);
            if (checksumFile != null) deleteQuietly(checksumFile);
            return null;
        }
    }

    public boolean verifyChecksum(Path backupFile) {
        Path checksumFile = Paths.get(backupFile.toString() + ".sha256");
        if (!Files.exists(checksumFile)) {
            logger.warn("No checksum file for {}", backupFile);
            return false;
        }
        try {
            String expected = Files.readString(checksumFile).trim();
            String actual = sha256Hex(backupFile);
            return expected.equalsIgnoreCase(actual);
        } catch (IOException e) {
            logger.error("Checksum verification error", e);
            return false;
        }
    }

    // ---------- helpers ----------
    private boolean checkDiskSpace() {
        try {
            FileStore store = Files.getFileStore(backupDir);
            long usable = store.getUsableSpace();
            long required = 1024L * 1024 * 1024; // 1 GB minimum
            if (usable < required) {
                logger.error("Disk space low: {} bytes available, need at least {}", usable, required);
                return false;
            }
            return true;
        } catch (IOException e) {
            logger.error("Cannot check disk space", e);
            return false;
        }
    }

    private void purgeOldBackups() {
        // count-based retention
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(backupDir, "*.dump")) {
            List<Path> files = new java.util.ArrayList<>();
            stream.forEach(files::add);
            if (files.size() <= maxBackupCount) return;
            files.sort(Comparator.comparingLong(p -> {
                try { return Files.getLastModifiedTime(p).toMillis(); } catch (IOException e) { return 0L; }
            }));
            while (files.size() > maxBackupCount) {
                Path toDelete = files.remove(0);
                Files.deleteIfExists(toDelete);
                Files.deleteIfExists(Paths.get(toDelete.toString() + ".sha256"));
                logger.info("Retention: deleted old backup {}", toDelete.getFileName());
            }
        } catch (IOException e) { logger.error("Retention purge error", e); }

        // age-based retention
        LocalDateTime cutoff = LocalDateTime.now().minusDays(maxBackupAgeDays);
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(backupDir, "*.dump")) {
            for (Path file : stream) {
                if (Files.getLastModifiedTime(file).toInstant().isBefore(cutoff.atZone(java.time.ZoneId.systemDefault()).toInstant())) {
                    Files.deleteIfExists(file);
                    Files.deleteIfExists(Paths.get(file.toString() + ".sha256"));
                    logger.info("Age retention: deleted {}", file.getFileName());
                }
            }
        } catch (IOException e) { logger.error("Age retention error", e); }
    }

    private String sha256Hex(Path file) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            try (InputStream is = Files.newInputStream(file)) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = is.read(buffer)) != -1) md.update(buffer, 0, read);
            }
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) { throw new RuntimeException(e); }
    }

    private void deleteQuietly(Path path) {
        try { if (path != null) Files.deleteIfExists(path); } catch (IOException ignored) {}
    }

    private void logBackupSuccess(String type, String fileName, long size, String checksum) {
        BackupRecord r = new BackupRecord(type, fileName, size, checksum, "SUCCESS", null);
        historyDAO.save(r);
    }

    private void logBackupFailure(String type, String fileName, String error) {
        BackupRecord r = new BackupRecord(type, fileName != null ? fileName : "unknown", 0, null, "FAILED", error);
        historyDAO.save(r);
    }

    public Path getBackupDir() { return backupDir; }
}