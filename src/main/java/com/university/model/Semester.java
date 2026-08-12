package com.university.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public class Semester implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum TermType {
        FALL, SPRING, SUMMER
    }

    private Long id;
    private TermType termType;          // FALL, SPRING, SUMMER
    private Long academicYearId;        // FK to AcademicYear
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate registrationDeadline;  // Last day to register for courses
    private boolean isCurrent;               // Currently active semester
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Soft delete fields
    private boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;

    // ---------- Transient display field (not persisted) ----------
    private transient String name;      // e.g., "Fall 2025"

    public Semester() {}

    public Semester(Long id, TermType termType, Long academicYearId,
                    LocalDate startDate, LocalDate endDate,
                    LocalDate registrationDeadline, boolean isCurrent,
                    LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.termType = termType;
        this.academicYearId = academicYearId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.registrationDeadline = registrationDeadline;
        this.isCurrent = isCurrent;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // ---------- Getters and Setters ----------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public TermType getTermType() { return termType; }
    public void setTermType(TermType termType) { this.termType = termType; }
    public Long getAcademicYearId() { return academicYearId; }
    public void setAcademicYearId(Long academicYearId) { this.academicYearId = academicYearId; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public LocalDate getRegistrationDeadline() { return registrationDeadline; }
    public void setRegistrationDeadline(LocalDate registrationDeadline) { this.registrationDeadline = registrationDeadline; }
    public boolean isCurrent() { return isCurrent; }
    public void setCurrent(boolean current) { isCurrent = current; }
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

    // Transient name getter/setter
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    // ---------- equals, hashCode, toString ----------

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Semester semester)) return false;
        return Objects.equals(id, semester.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Semester{" +
                "id=" + id +
                ", termType=" + termType +
                ", academicYearId=" + academicYearId +
                ", isCurrent=" + isCurrent +
                '}';
    }
}