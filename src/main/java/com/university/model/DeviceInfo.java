package com.university.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Stores details about a device or browser used by a user.
 * Used for security notifications and multi‑device tracking.
 */
public class DeviceInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;              // FK to User
    private String deviceName;        // e.g., "MacBook Pro"
    private String os;                // e.g., "macOS 14.2"
    private String browser;           // e.g., "Firefox 121"
    private LocalDateTime lastUsed;
    private boolean trusted;          // optionally mark as trusted device for 2FA

    private LocalDateTime createdAt;

    // Soft delete fields
    private boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;

    public DeviceInfo() {}

    public DeviceInfo(Long id, Long userId, String deviceName, String os,
                      String browser, LocalDateTime lastUsed, boolean trusted,
                      LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.deviceName = deviceName;
        this.os = os;
        this.browser = browser;
        this.lastUsed = lastUsed;
        this.trusted = trusted;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getDeviceName() { return deviceName; }
    public void setDeviceName(String deviceName) { this.deviceName = deviceName; }

    public String getOs() { return os; }
    public void setOs(String os) { this.os = os; }

    public String getBrowser() { return browser; }
    public void setBrowser(String browser) { this.browser = browser; }

    public LocalDateTime getLastUsed() { return lastUsed; }
    public void setLastUsed(LocalDateTime lastUsed) { this.lastUsed = lastUsed; }

    public boolean isTrusted() { return trusted; }
    public void setTrusted(boolean trusted) { this.trusted = trusted; }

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
        if (!(o instanceof DeviceInfo that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "DeviceInfo{" +
                "id=" + id +
                ", userId=" + userId +
                ", deviceName='" + deviceName + '\'' +
                ", lastUsed=" + lastUsed +
                '}';
    }
}
