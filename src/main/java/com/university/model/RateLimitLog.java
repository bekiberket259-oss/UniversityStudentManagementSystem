package com.university.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Records rate‑limiting events to prevent abuse of endpoints (login, password reset, API).
 */
public class RateLimitLog implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String ipAddress;            // The source IP being tracked
    private String endpoint;             // e.g., "/login", "/api/students"
    private int requestCount;            // Number of requests in the current window
    private LocalDateTime windowStart;   // Start of the rate‑limit window
    private LocalDateTime blockedUntil;  // null if not currently blocked
    private LocalDateTime createdAt;

    // Soft delete (unlikely, but kept for consistency)
    private boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;

    public RateLimitLog() {}

    public RateLimitLog(Long id, String ipAddress, String endpoint, int requestCount,
                        LocalDateTime windowStart, LocalDateTime blockedUntil,
                        LocalDateTime createdAt) {
        this.id = id;
        this.ipAddress = ipAddress;
        this.endpoint = endpoint;
        this.requestCount = requestCount;
        this.windowStart = windowStart;
        this.blockedUntil = blockedUntil;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public String getEndpoint() { return endpoint; }
    public void setEndpoint(String endpoint) { this.endpoint = endpoint; }
    public int getRequestCount() { return requestCount; }
    public void setRequestCount(int requestCount) { this.requestCount = requestCount; }
    public LocalDateTime getWindowStart() { return windowStart; }
    public void setWindowStart(LocalDateTime windowStart) { this.windowStart = windowStart; }
    public LocalDateTime getBlockedUntil() { return blockedUntil; }
    public void setBlockedUntil(LocalDateTime blockedUntil) { this.blockedUntil = blockedUntil; }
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
        if (!(o instanceof RateLimitLog that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "RateLimitLog{" +
                "id=" + id +
                ", ipAddress='" + ipAddress + '\'' +
                ", endpoint='" + endpoint + '\'' +
                ", requestCount=" + requestCount +
                '}';
    }
}