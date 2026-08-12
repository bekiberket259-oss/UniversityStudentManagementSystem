package com.university.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Audit trail for every email sent by the system, capturing delivery status.
 */
public class EmailLog implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum EmailStatus {
        SENT, FAILED, PENDING
    }

    private Long id;
    private String recipient;
    private String subject;
    private String templateUsed;        // e.g., "welcome", "password-reset"
    private LocalDateTime sentAt;
    private EmailStatus status;
    private String errorMessage;        // Null if sent successfully

    // Soft delete fields
    private boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;

    public EmailLog() {}

    public EmailLog(Long id, String recipient, String subject, String templateUsed,
                    LocalDateTime sentAt, EmailStatus status, String errorMessage) {
        this.id = id;
        this.recipient = recipient;
        this.subject = subject;
        this.templateUsed = templateUsed;
        this.sentAt = sentAt;
        this.status = status;
        this.errorMessage = errorMessage;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getTemplateUsed() { return templateUsed; }
    public void setTemplateUsed(String templateUsed) { this.templateUsed = templateUsed; }
    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
    public EmailStatus getStatus() { return status; }
    public void setStatus(EmailStatus status) { this.status = status; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
    public Long getDeletedBy() { return deletedBy; }
    public void setDeletedBy(Long deletedBy) { this.deletedBy = deletedBy; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EmailLog emailLog)) return false;
        return Objects.equals(id, emailLog.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "EmailLog{" +
                "id=" + id +
                ", recipient='" + recipient + '\'' +
                ", subject='" + subject + '\'' +
                ", status=" + status +
                '}';
    }
}