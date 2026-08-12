package com.university.audit;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * An auditable event that occurs in the system (login, create, update, delete, etc.).
 * This object is passed to registered {@link AuditListener}s.
 */
public class AuditEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long userId;                // who performed the action (nullable for system actions)
    private String action;              // e.g., "LOGIN", "CREATE_STUDENT", "DELETE_COURSE"
    private String tableName;           // affected database table, e.g., "students"
    private Long recordId;              // primary key of the affected record
    private String oldValue;            // JSON or description of previous state
    private String newValue;            // JSON or description of new state
    private String ipAddress;           // IP of the user
    private LocalDateTime timestamp;    // when the event occurred

    public AuditEvent() {
        this.timestamp = LocalDateTime.now();
    }

    public AuditEvent(Long userId, String action, String tableName, Long recordId,
                      String oldValue, String newValue, String ipAddress) {
        this.userId = userId;
        this.action = action;
        this.tableName = tableName;
        this.recordId = recordId;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.ipAddress = ipAddress;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and setters --------------------------------------------------

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }

    public Long getRecordId() { return recordId; }
    public void setRecordId(Long recordId) { this.recordId = recordId; }

    public String getOldValue() { return oldValue; }
    public void setOldValue(String oldValue) { this.oldValue = oldValue; }

    public String getNewValue() { return newValue; }
    public void setNewValue(String newValue) { this.newValue = newValue; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AuditEvent that)) return false;
        return Objects.equals(userId, that.userId) &&
               Objects.equals(action, that.action) &&
               Objects.equals(tableName, that.tableName) &&
               Objects.equals(recordId, that.recordId) &&
               Objects.equals(timestamp, that.timestamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, action, tableName, recordId, timestamp);
    }

    @Override
    public String toString() {
        return "AuditEvent{" +
                "userId=" + userId +
                ", action='" + action + '\'' +
                ", tableName='" + tableName + '\'' +
                ", recordId=" + recordId +
                ", timestamp=" + timestamp +
                '}';
    }
}