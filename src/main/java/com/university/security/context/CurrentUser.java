package com.university.security.context;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * Immutable snapshot of the authenticated user.
 * Carries roles, permissions, and session metadata for security decisions.
 */
public final class CurrentUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long userId;
    private final String username;
    private final Set<String> roles;           // e.g., {"ADMIN"}
    private final Set<String> permissions;     // e.g., {"STUDENT_DELETE"}
    private final LocalDateTime authenticatedAt;
    private final String sessionId;
    private final String ipAddress;

    public CurrentUser(Long userId, String username,
                       Set<String> roles, Set<String> permissions,
                       String sessionId, String ipAddress) {
        this.userId = userId;
        this.username = username;
        this.roles = Set.copyOf(roles != null ? roles : Set.of());
        this.permissions = Set.copyOf(permissions != null ? permissions : Set.of());
        this.authenticatedAt = LocalDateTime.now();
        this.sessionId = sessionId;
        this.ipAddress = ipAddress;
    }

    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public Set<String> getRoles() { return roles; }
    public Set<String> getPermissions() { return permissions; }
    public LocalDateTime getAuthenticatedAt() { return authenticatedAt; }
    public String getSessionId() { return sessionId; }
    public String getIpAddress() { return ipAddress; }

    public boolean hasRole(String role) {
        return roles.stream().anyMatch(r -> r.equalsIgnoreCase(role));
    }

    public boolean hasPermission(String permission) {
        return permissions.contains(permission);
    }
}