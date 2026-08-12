package com.university.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class Document implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String fileName;          // original file name
    private String description;
    private long fileSize;            // in bytes
    private String filePath;          // full path to stored file (instead of storedFileName)
    private String mimeType;
    private Long studentId;
    private String uploadedBy;
    private LocalDateTime uploadedDate; // renamed from uploadDate for consistency
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;

    public Document() {}

    // Getters and setters – all present, just showing the renamed ones
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(String uploadedBy) { this.uploadedBy = uploadedBy; }

    public LocalDateTime getUploadedDate() { return uploadedDate; }
    public void setUploadedDate(LocalDateTime uploadedDate) { this.uploadedDate = uploadedDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }

    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }

    public Long getDeletedBy() { return deletedBy; }
    public void setDeletedBy(Long deletedBy) { this.deletedBy = deletedBy; }

    // Convenience methods for the list JSP
    public String getFormattedFileSize() {
        if (fileSize < 1024) return fileSize + " B";
        long kb = fileSize / 1024;
        if (kb < 1024) return kb + " KB";
        double mb = kb / 1024.0;
        return String.format("%.1f MB", mb);
    }

    public String getFormattedUploadDate() {
        if (uploadedDate == null) return "—";
        return uploadedDate.toString().replace("T", " ");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Document)) return false;
        return Objects.equals(id, ((Document) o).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}