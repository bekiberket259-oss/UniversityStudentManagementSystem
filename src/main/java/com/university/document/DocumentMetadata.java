package com.university.document;

public class DocumentMetadata {
    private Long studentId;
    private String originalFileName;
    private String mimeType;
    private long fileSize;
    private String description;
    private Long uploadedBy;

    public DocumentMetadata() {}

    public DocumentMetadata(Long studentId, String originalFileName, String mimeType,
                            long fileSize, String description, Long uploadedBy) {
        this.studentId = studentId;
        this.originalFileName = originalFileName;
        this.mimeType = mimeType;
        this.fileSize = fileSize;
        this.description = description;
        this.uploadedBy = uploadedBy;
    }

    // Getters and setters...
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getOriginalFileName() { return originalFileName; }
    public void setOriginalFileName(String originalFileName) { this.originalFileName = originalFileName; }

    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }

    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(Long uploadedBy) { this.uploadedBy = uploadedBy; }
}