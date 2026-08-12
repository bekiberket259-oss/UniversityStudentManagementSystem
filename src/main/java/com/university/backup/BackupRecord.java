package com.university.backup;

import java.time.LocalDateTime;

public class BackupRecord {

    private String backupType;
    private String fileName;
    private long fileSize;
    private String checksum;
    private String status;       // "SUCCESS" or "FAILED"
    private String errorMsg;
    private LocalDateTime timestamp = LocalDateTime.now();

    public BackupRecord() {}

    public BackupRecord(String backupType, String fileName, long fileSize, String checksum, String status, String errorMsg) {
        this.backupType = backupType;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.checksum = checksum;
        this.status = status;
        this.errorMsg = errorMsg;
    }

    // Getters and setters --------------------------------------------------
    public String getBackupType() { return backupType; }
    public void setBackupType(String backupType) { this.backupType = backupType; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }

    public String getChecksum() { return checksum; }
    public void setChecksum(String checksum) { this.checksum = checksum; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getErrorMsg() { return errorMsg; }
    public void setErrorMsg(String errorMsg) { this.errorMsg = errorMsg; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}