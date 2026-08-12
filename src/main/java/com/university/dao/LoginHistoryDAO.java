package com.university.dao;

import com.university.model.LoginHistory;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Data Access Object for {@link LoginHistory} records.
 * Used to track and audit user login activity.
 */
public interface LoginHistoryDAO {

    /**
     * Inserts a new login history record.
     * @param loginHistory the record to insert
     * @return the generated record ID
     */
    Long insert(LoginHistory loginHistory);

    /**
     * Retrieves login history for a specific user, most recent first.
     * @param userId the user ID
     * @param page page number
     * @param pageSize page size
     * @return list of login history entries
     */
    List<LoginHistory> findByUserId(Long userId, int page, int pageSize);

    /**
     * Retrieves all login attempts within a date range.
     * @param start start timestamp (inclusive)
     * @param end end timestamp (inclusive)
     * @param page page number
     * @param pageSize page size
     * @return list of login history entries
     */
    List<LoginHistory> findByTimeRange(LocalDateTime start, LocalDateTime end, int page, int pageSize);

    /**
     * Finds the last successful login for a user.
     * @param userId the user ID
     * @return the most recent successful LoginHistory, or null if none
     */
    LoginHistory findLastSuccessfulLogin(Long userId);

    /**
     * Counts failed login attempts for a user since a given timestamp.
     * @param userId the user ID
     * @param since the timestamp to count from
     * @return count of failed attempts
     */
    int countFailedAttemptsSince(Long userId, LocalDateTime since);

    /**
     * Records a logout time for the given session / user.
     * @param userId the user ID
     * @param sessionId optional session ID (can be used to identify the session)
     * @return true if updated successfully
     */
    boolean recordLogout(Long userId, String sessionId);

    /**
     * Soft‑deletes a login history record (rarely needed).
     * @param logId the log ID
     * @param deletedBy user ID performing the deletion
     * @return true if successful
     */
    boolean softDelete(Long logId, Long deletedBy);

    /**
     * Purges old login history records (e.g., older than 1 year).
     * @param olderThan delete records before this timestamp
     * @return number of deleted records
     */
    int purgeOldRecords(LocalDateTime olderThan);
}