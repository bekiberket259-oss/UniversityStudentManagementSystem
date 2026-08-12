package com.university.dao;

import com.university.model.UserSession;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for {@link UserSession} entities.
 * Tracks active HTTP sessions for users (concurrency, security).
 */
public interface UserSessionDAO {

    /**
     * Inserts a new user session record.
     * @param session the session to insert
     * @return the generated session ID
     */
    Long insert(UserSession session);

    /**
     * Finds a session by its primary key.
     * @param id the session ID
     * @return an {@link Optional} containing the session
     */
    Optional<UserSession> findById(Long id);

    /**
     * Finds the currently active session(s) for a user.
     * @param userId the user ID
     * @return list of active sessions
     */
    List<UserSession> findActiveByUserId(Long userId);

    /**
     * Updates the last accessed timestamp of a session.
     * @param sessionId the session ID
     * @return true if successful
     */
    boolean updateLastAccessed(Long sessionId);

    /**
     * Marks a session as expired (sets active = false, expiredAt = now).
     * @param sessionId the session ID
     * @return true if successful
     */
    boolean expireSession(Long sessionId);

    /**
     * Expires all active sessions for a user (e.g., after password change, forced logout).
     * @param userId the user ID
     * @return number of sessions expired
     */
    int expireAllForUser(Long userId);

    /**
     * Soft‑deletes a session record.
     * @param sessionId the session ID
     * @param deletedBy user ID performing the deletion
     * @return true if successful
     */
    boolean softDelete(Long sessionId, Long deletedBy);

    /**
     * Purges old expired session records.
     * @return number of deleted records
     */
    int purgeExpiredSessions();
}