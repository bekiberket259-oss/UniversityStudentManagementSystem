package com.university.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class CourseOffering implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long courseId;
    private Long semesterId;
    private Long instructorId;
    private int capacity;
    private int enrolledCount;
    private LocalDateTime withdrawalDeadline;
    private String schedule;                    // e.g. "Mon/Wed 10:00-11:30, Room B-204"
    private boolean waitlistEnabled;            // whether waitlist is available
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Soft‑delete fields
    private boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;

    // ---------- Transient display fields (not persisted) ----------
    private transient String courseCode;
    private transient String courseTitle;
    private transient String semesterName;   // e.g., "Semester I"

    public CourseOffering() {}

    // Getters and Setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }

    public Long getSemesterId() { return semesterId; }
    public void setSemesterId(Long semesterId) { this.semesterId = semesterId; }

    public Long getInstructorId() { return instructorId; }
    public void setInstructorId(Long instructorId) { this.instructorId = instructorId; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public int getEnrolledCount() { return enrolledCount; }
    public void setEnrolledCount(int enrolledCount) { this.enrolledCount = enrolledCount; }

    public LocalDateTime getWithdrawalDeadline() { return withdrawalDeadline; }
    public void setWithdrawalDeadline(LocalDateTime withdrawalDeadline) {
        this.withdrawalDeadline = withdrawalDeadline;
    }

    public String getSchedule() { return schedule; }
    public void setSchedule(String schedule) { this.schedule = schedule; }

    public boolean isWaitlistEnabled() { return waitlistEnabled; }
    public void setWaitlistEnabled(boolean waitlistEnabled) { this.waitlistEnabled = waitlistEnabled; }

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

    // Transient getters/setters
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }

    public String getSemesterName() { return semesterName; }
    public void setSemesterName(String semesterName) { this.semesterName = semesterName; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CourseOffering that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "CourseOffering{" +
                "id=" + id +
                ", courseId=" + courseId +
                ", semesterId=" + semesterId +
                ", instructorId=" + instructorId +
                ", capacity=" + capacity +
                ", enrolledCount=" + enrolledCount +
                '}';
    }
}