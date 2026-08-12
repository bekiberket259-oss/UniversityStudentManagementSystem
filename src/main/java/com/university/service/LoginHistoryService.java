package com.university.service;

import com.university.model.LoginHistory;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Tracks login attempts (successful and failed) for security auditing.
 */
public interface LoginHistoryService {

    /** Records a login attempt. */
    void recordLogin(Long userId, String ipAddress, String userAgent, boolean successful);

    /** Records a logout time for the last login of the user. */
    void recordLogout(Long userId);

    /** Returns the last successful login for a user. */
    LoginHistory getLastSuccessfulLogin(Long userId);

    /** Returns recent login history for a user. */
    List<LoginHistory> getLoginHistoryForUser(Long userId, int page, int pageSize);

    /** Counts failed login attempts since a given time (used for brute‑force detection). */
    int countFailedAttemptsSince(Long userId, LocalDateTime since);

    /** Purges old login records (cleanup). */
    void purgeOldRecords(LocalDateTime olderThan);
}