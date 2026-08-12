package com.university.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Tracks an approval workflow request (e.g., course creation, grade change, enrollment override).
 */
public class WorkflowApproval implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum ApprovalType {
        COURSE_CREATION, GRADE_CHANGE, ENROLLMENT_OVERRIDE, SPECIAL_REQUEST
    }

    public enum ApprovalStatus {
        PENDING, APPROVED, REJECTED
    }

    private Long id;
    private Long requesterId;          // FK to User (who submitted the request)
    private Long approverId;           // FK to User (who needs to approve – nullable until assigned)
    private ApprovalType type;
    private ApprovalStatus status;
    private String dataJson;           // JSON payload with request details (e.g., new grade value)
    private String comments;           // Reason or notes from requester/approver
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;

    // Soft delete fields
    private boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;

    public WorkflowApproval() {}

    public WorkflowApproval(Long id, Long requesterId, Long approverId,
                            ApprovalType type, ApprovalStatus status,
                            String dataJson, String comments,
                            LocalDateTime createdAt, LocalDateTime resolvedAt) {
        this.id = id;
        this.requesterId = requesterId;
        this.approverId = approverId;
        this.type = type;
        this.status = status;
        this.dataJson = dataJson;
        this.comments = comments;
        this.createdAt = createdAt;
        this.resolvedAt = resolvedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getRequesterId() { return requesterId; }
    public void setRequesterId(Long requesterId) { this.requesterId = requesterId; }
    public Long getApproverId() { return approverId; }
    public void setApproverId(Long approverId) { this.approverId = approverId; }
    public ApprovalType getType() { return type; }
    public void setType(ApprovalType type) { this.type = type; }
    public ApprovalStatus getStatus() { return status; }
    public void setStatus(ApprovalStatus status) { this.status = status; }
    public String getDataJson() { return dataJson; }
    public void setDataJson(String dataJson) { this.dataJson = dataJson; }
    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }
    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
    public Long getDeletedBy() { return deletedBy; }
    public void setDeletedBy(Long deletedBy) { this.deletedBy = deletedBy; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkflowApproval that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "WorkflowApproval{" +
                "id=" + id +
                ", type=" + type +
                ", status=" + status +
                ", requesterId=" + requesterId +
                '}';
    }
}