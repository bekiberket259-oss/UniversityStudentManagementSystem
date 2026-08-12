package com.university.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Generic token for email verification and other email‑based actions.
 * Type can be VERIFICATION or PASSWORD_RESET (if preferred over PasswordResetToken).
 */
public class EmailToken implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum TokenType {
        VERIFICATION, PASSWORD_RESET
    }

    private Long id;
    private Long userId;              // FK to User
    private String tokenHash;         // SHA-256 of the random token
    private TokenType type;
    private LocalDateTime expiresAt;
    private boolean used;
    private LocalDateTime createdAt;

    // Soft delete fields
    private boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;

    public EmailToken() {}

    public EmailToken(Long id, Long userId, String tokenHash, TokenType type,
                      LocalDateTime expiresAt, boolean used, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.tokenHash = tokenHash;
        this.type = type;
        this.expiresAt = expiresAt;
        this.used = used;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getTokenHash() { return tokenHash; }
    public void setTokenHash(String tokenHash) { this.tokenHash = tokenHash; }
    public TokenType getType() { return type; }
    public void setType(TokenType type) { this.type = type; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
    public boolean isUsed() { return used; }
    public void setUsed(boolean used) { this.used = used; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
    public Long getDeletedBy() { return deletedBy; }
    public void setDeletedBy(Long deletedBy) { this.deletedBy = deletedBy; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EmailToken that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "EmailToken{" +
                "id=" + id +
                ", userId=" + userId +
                ", type=" + type +
                ", expiresAt=" + expiresAt +
                ", used=" + used +
                '}';
    }
}