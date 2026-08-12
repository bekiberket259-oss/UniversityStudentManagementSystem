package com.university.dao;

import com.university.model.RateLimitLog;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Data Access Object for {@link RateLimitLog} records.
 * Used to track and enforce API rate limits.
 */
public interface RateLimitLogDAO {

    /**
     * Inserts a new rate limit log entry (or updates the existing one atomically).
     * @param log the log entry
     * @return the generated or updated record ID
     */
    Long insertOrUpdate(RateLimitLog log);

    /**
     * Finds the current rate limit record for an IP address and endpoint.
     * @param ipAddress the source IP
     * @param endpoint the protected endpoint (e.g., "/login")
     * @return an {@link Optional} containing the log if it exists
     */
    Optional<RateLimitLog> findByIpAndEndpoint(String ipAddress, String endpoint);

    /**
     * Resets the request count and window start for a specific record.
     * @param logId the log ID
     * @return true if successful
     */
    boolean resetWindow(Long logId);

    /**
     * Sets the blocked‑until timestamp (when rate limiting kicks in).
     * @param logId the log ID
     * @param blockedUntil the timestamp until which the IP is blocked
     * @return true if successful
     */
    boolean blockIp(Long logId, LocalDateTime blockedUntil);

    /**
     * Hard deletes old rate limit logs (cleanup job).
     * @param olderThan delete records older than this timestamp
     * @return number of deleted records
     */
    int purgeOldRecords(LocalDateTime olderThan);
}