package com.university.security.password;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Data access contract for persisting password history.
 * Implement this interface to store hashes in a database table.
 */
public interface PasswordHistoryDAO {

    /** Inserts a new password hash for a user. */
    void insert(Long userId, String passwordHash, LocalDateTime createdAt);

    /** Returns the most recent N hashes for a user, ordered newest first. */
    List<String> getRecentHashes(Long userId, int limit);

    /** Removes all password history for a user (e.g., after admin reset). */
    void deleteAllForUser(Long userId);
}