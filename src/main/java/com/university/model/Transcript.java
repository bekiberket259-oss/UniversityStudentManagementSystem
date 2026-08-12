package com.university.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a generated transcript document for a student.
 * The actual PDF is stored on disk, and the path is recorded here.
 */
public class Transcript implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long studentId;                // FK to Student
    private LocalDateTime generatedDate;
    private String contentPath;            // File path to the PDF transcript
    private int version;                   // e.g., 1, 2 (updated versions)
    private Long generatedBy;              // FK to User (Registrar)
    private String description;            // e.g., "Official Transcript for Graduate School"

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Soft delete fields
    private boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;

    public Transcript() {}

    public Transcript(Long id, Long studentId, LocalDateTime generatedDate,
                      String contentPath, int version, Long generatedBy,
                      String description, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.studentId = studentId;
        this.generatedDate = generatedDate;
        this.contentPath = contentPath;
        this.version = version;
        this.generatedBy = generatedBy;
        this.description = description;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public LocalDateTime getGeneratedDate() { return generatedDate; }
    public void setGeneratedDate(LocalDateTime generatedDate) { this.generatedDate = generatedDate; }
    public String getContentPath() { return contentPath; }
    public void setContentPath(String contentPath) { this.contentPath = contentPath; }
    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }
    public Long getGeneratedBy() { return generatedBy; }
    public void setGeneratedBy(Long generatedBy) { this.generatedBy = generatedBy; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Transcript that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Transcript{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", version=" + version +
                '}';
    }
}