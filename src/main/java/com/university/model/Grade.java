package com.university.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class Grade implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long enrollmentId;               // FK to Enrollment (optional, if you keep it)
    private String letterGrade;              // e.g., A, B+, C, F
    private Double numericScore;             // e.g., 92.5 (original, still kept)
    private Double gradePoint;               // NEW: e.g., 4.0 (as required by history)
    private Long submittedBy;                // FK to User (Instructor)
    private LocalDateTime submittedAt;
    private boolean approved;                // original
    private boolean published;               // NEW: true if grade is officially released
    private String remarks;

    // Soft delete fields
    private boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Grade() {}

    // Existing constructor can be left as is, just add new getters/setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(Long enrollmentId) { this.enrollmentId = enrollmentId; }
    public String getLetterGrade() { return letterGrade; }
    public void setLetterGrade(String letterGrade) { this.letterGrade = letterGrade; }
    public Double getNumericScore() { return numericScore; }
    public void setNumericScore(Double numericScore) { this.numericScore = numericScore; }
    public Double getGradePoint() { return gradePoint; }
    public void setGradePoint(Double gradePoint) { this.gradePoint = gradePoint; }
    public Long getSubmittedBy() { return submittedBy; }
    public void setSubmittedBy(Long submittedBy) { this.submittedBy = submittedBy; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
    public boolean isApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }
    public boolean isPublished() { return published; }
    public void setPublished(boolean published) { this.published = published; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
    public Long getDeletedBy() { return deletedBy; }
    public void setDeletedBy(Long deletedBy) { this.deletedBy = deletedBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Grade grade)) return false;
        return Objects.equals(id, grade.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Grade{" +
                "id=" + id +
                ", enrollmentId=" + enrollmentId +
                ", letterGrade='" + letterGrade + '\'' +
                ", gradePoint=" + gradePoint +
                '}';
    }
}