package com.university.security.context;

import com.university.model.AuditLog;   // your existing audit model
import com.university.service.AuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Policy‑based access decision manager.
 * Combines role and permission checks, logs access decisions.
 */
public class AccessDecisionManager {

    private static final Logger logger = LoggerFactory.getLogger(AccessDecisionManager.class);
    private static AuditService auditService;   // set by application bootstrap

    private AccessDecisionManager() {}

    /** Called once at startup to inject the audit service. */
    public static void setAuditService(AuditService service) {
        auditService = service;
    }

    /**
     * Returns true if the current user has the required role OR the required permission.
     */
    public static boolean isAllowed(String requiredRole, String requiredPermission) {
        CurrentUser user = SecurityContext.getCurrentUser();
        if (user == null) {
            logDecision(null, requiredRole, requiredPermission, false);
            return false;
        }

        boolean allowed = false;
        if (requiredRole != null && !requiredRole.isEmpty()) {
            allowed = user.hasRole(requiredRole);
        }
        if (!allowed && requiredPermission != null && !requiredPermission.isEmpty()) {
            allowed = user.hasPermission(requiredPermission);
        }

        logDecision(user, requiredRole, requiredPermission, allowed);
        return allowed;
    }

    /** Convenience for servlets: checks if the user has any of the given roles. */
    public static boolean hasAnyRole(String... roles) {
        CurrentUser user = SecurityContext.getCurrentUser();
        if (user == null) return false;
        for (String role : roles) {
            if (user.hasRole(role)) return true;
        }
        return false;
    }

    private static void logDecision(CurrentUser user, String role, String permission, boolean granted) {
        logger.debug("Access decision: user={}, role={}, perm={}, granted={}",
                user != null ? user.getUsername() : "anonymous", role, permission, granted);

        if (auditService != null && user != null) {
            try {
                // Log to audit table (simplified – you can pass more details)
                auditService.logAction(user.getUserId(),
                        granted ? "ACCESS_ALLOWED" : "ACCESS_DENIED",
                        "permission_check", null,
                        "role=" + role + ",perm=" + permission, null, user.getIpAddress());
            } catch (Exception e) {
                logger.warn("Failed to record access audit log", e);
            }
        }
    }
}
