package com.university.model;

import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;

public class Notification {
    private Long id;
    private Long recipientId;       // user who receives the notification
    private String senderName;
    private String messagePreview;  // first 150 chars
    private String fullMessage;
    private boolean read;
    private Timestamp createdAt;
    private Timestamp readAt;
    private boolean deleted;
    private String title;

    // convenience for JSP
    public String getFormattedTimestamp() {
        if (createdAt == null) return "—";
        return createdAt.toLocalDateTime()
                .format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm"));
    }

    public String getIsoTimestamp() {
        return createdAt != null ? createdAt.toInstant().toString() : "";
    }
    

    // Getters and setters …
    public String getTitle() { return title; }
public void setTitle(String title) { this.title = title; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getRecipientId() { return recipientId; }
    public void setRecipientId(Long recipientId) { this.recipientId = recipientId; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getMessagePreview() { return messagePreview; }
    public void setMessagePreview(String messagePreview) { this.messagePreview = messagePreview; }

    public String getFullMessage() { return fullMessage; }
    public void setFullMessage(String fullMessage) { this.fullMessage = fullMessage; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getReadAt() { return readAt; }
    public void setReadAt(Timestamp readAt) { this.readAt = readAt; }

    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }
}