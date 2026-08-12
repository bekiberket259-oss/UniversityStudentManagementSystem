package com.university.dao;

import com.university.model.EmailLog;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Data Access Object for {@link EmailLog} entities.
 * Tracks all outgoing emails for auditing and troubleshooting.
 */
public interface EmailLogDAO {

    /**
     * Inserts a new email log entry.
     * @param emailLog the log entry
     * @return the generated ID
     */
    Long insert(EmailLog emailLog);

    /**
     * Retrieves email logs for a specific recipient, newest first.
     * @param recipient email address
     * @param page page number
     * @param pageSize page size
     * @return list of email logs
     */
    List<EmailLog> findByRecipient(String recipient, int page, int pageSize);

    /**
     * Retrieves email logs within a time window.
     * @param start start timestamp
     * @param end end timestamp
     * @param page page number
     * @param pageSize page size
     * @return list of logs
     */
    List<EmailLog> findByTimeRange(LocalDateTime start, LocalDateTime end, int page, int pageSize);

    /**
     * Retrieves all failed email logs for retry or investigation.
     * @param page page number
     * @param pageSize page size
     * @return list of failed logs
     */
    List<EmailLog> findFailed(int page, int pageSize);

    /**
     * Updates the status (and error message) of an email log (e.g., after retry).
     * @param emailLog the updated log entry
     * @return true if successful
     */
    boolean updateStatus(EmailLog emailLog);

    /**
     * Purges old email log entries.
     * @param olderThan delete records older than this timestamp
     * @return number of deleted records
     */
    int purgeOldLogs(LocalDateTime olderThan);
}