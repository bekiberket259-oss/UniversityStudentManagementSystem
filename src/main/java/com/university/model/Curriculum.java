package com.university.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Maps a course to a specific semester within a program's curriculum.
 */
public class Curriculum implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long programId;           // FK to Program
    private Long courseId;            // FK to Course
    private int semesterSequence;     // Recommended semester (e.g., 1, 2, 3)
    private boolean isMandatory;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Soft delete fields
    private boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;

    public Curriculum() {}

    public Curriculum(Long id, Long programId, Long courseId, int semesterSequence,
                      boolean isMandatory, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.programId = programId;
        this.courseId = courseId;
        this.semesterSequence = semesterSequence;
        this.isMandatory = isMandatory;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProgramId() { return programId; }
    public void setProgramId(Long programId) { this.programId = programId; }

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }

    public int getSemesterSequence() { return semesterSequence; }
    public void setSemesterSequence(int semesterSequence) { this.semesterSequence = semesterSequence; }

    public boolean isMandatory() { return isMandatory; }
    public void setMandatory(boolean mandatory) { isMandatory = mandatory; }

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
        if (!(o instanceof Curriculum that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Curriculum{" +
                "id=" + id +
                ", programId=" + programId +
                ", courseId=" + courseId +
                ", semesterSequence=" + semesterSequence +
                '}';
    }
}