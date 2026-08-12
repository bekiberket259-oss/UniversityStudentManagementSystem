package com.university.service;

import com.university.model.AuditLog;
import com.university.model.User;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Manages audit trail entries and logging of critical actions.
 */
public interface AuditService {

    /** Records a login event. */
    void logLogin(Long userId, String ipAddress, boolean success);

    /** Records a logout event (usually called just before session invalidation). */
    void logLogout(User user);

    /** Records a generic action (create, update, delete) on an entity. */
    void logAction(Long userId, String action, String tableName, Long recordId,
                   String oldValue, String newValue, String ipAddress);

    /** Retrieves recent audit logs for a user. */
    List<AuditLog> getLogsForUser(Long userId, int page, int pageSize);

    /** Retrieves audit logs within a time window. */
    List<AuditLog> getLogsByTimeRange(LocalDateTime start, LocalDateTime end, int page, int pageSize);

    /** Returns the total number of audit entries. */
    long countAll();
}