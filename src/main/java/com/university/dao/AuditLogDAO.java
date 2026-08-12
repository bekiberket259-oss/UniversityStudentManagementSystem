package com.university.dao;

import com.university.model.AuditLog;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Data Access Object for {@link AuditLog} entries.
 * Provides methods to record and query system audit trails.
 */
public interface AuditLogDAO {

    /**
     * Inserts a new audit log entry (usually called automatically by the service layer).
     * @param auditLog the log entry to insert
     * @return the generated log ID
     */
    Long insert(AuditLog auditLog);

    /**
     * Retrieves a paginated list of audit logs for a specific user.
     * @param userId the user ID
     * @param page page number
     * @param pageSize page size
     * @return list of audit logs
     */
    List<AuditLog> findByUserId(Long userId, int page, int pageSize);

    /**
     * Retrieves all audit logs within a time window.
     * @param start start timestamp (inclusive)
     * @param end end timestamp (inclusive)
     * @param page page number
     * @param pageSize page size
     * @return list of audit logs
     */
    List<AuditLog> findByTimeRange(LocalDateTime start, LocalDateTime end, int page, int pageSize);

    /**
     * Retrieves audit logs for a specific action type (e.g., LOGIN, DELETE).
     * @param action the action name
     * @param page page number
     * @param pageSize page size
     * @return matching logs
     */
    List<AuditLog> findByAction(String action, int page, int pageSize);

    /**
     * Retrieves all non‑deleted audit logs with pagination (newest first).
     * @param page page number
     * @param pageSize page size
     * @return list of audit logs
     */
    List<AuditLog> findAll(int page, int pageSize);

    /**
     * Counts all non‑deleted audit log entries.
     * @return total count
     */
    int countAll();

    /**
     * Soft‑deletes an audit log entry (rarely used).
     * @param logId the log ID
     * @param deletedBy user ID performing the deletion
     * @return true if successful
     */
    boolean softDelete(Long logId, Long deletedBy);

    /**
     * Permanently purges audit logs older than a given date.
     * @param olderThan delete logs before this timestamp
     * @return number of deleted records
     */
    int purgeOldLogs(LocalDateTime olderThan);
}