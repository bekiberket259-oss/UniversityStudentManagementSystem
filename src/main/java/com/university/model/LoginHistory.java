package com.university.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Records every login attempt (successful or failed) for security auditing.
 */
public class LoginHistory implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;                // FK to User
    private String ipAddress;
    private String device;              // e.g., "iPhone", "Windows Desktop"
    private String browser;             // e.g., "Chrome 120"
    private LocalDateTime loginTime;
    private LocalDateTime logoutTime;   // null if session is still active
    private boolean successful;         // true if login succeeded

    private LocalDateTime createdAt;

    // Soft delete fields
    private boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;

    public LoginHistory() {}

    public LoginHistory(Long id, Long userId, String ipAddress, String device,
                        String browser, LocalDateTime loginTime,
                        LocalDateTime logoutTime, boolean successful,
                        LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.ipAddress = ipAddress;
        this.device = device;
        this.browser = browser;
        this.loginTime = loginTime;
        this.logoutTime = logoutTime;
        this.successful = successful;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public String getDevice() { return device; }
    public void setDevice(String device) { this.device = device; }
    public String getBrowser() { return browser; }
    public void setBrowser(String browser) { this.browser = browser; }
    public LocalDateTime getLoginTime() { return loginTime; }
    public void setLoginTime(LocalDateTime loginTime) { this.loginTime = loginTime; }
    public LocalDateTime getLogoutTime() { return logoutTime; }
    public void setLogoutTime(LocalDateTime logoutTime) { this.logoutTime = logoutTime; }
    public boolean isSuccessful() { return successful; }
    public void setSuccessful(boolean successful) { this.successful = successful; }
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
        if (!(o instanceof LoginHistory that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "LoginHistory{" +
                "id=" + id +
                ", userId=" + userId +
                ", loginTime=" + loginTime +
                ", successful=" + successful +
                '}';
    }
}