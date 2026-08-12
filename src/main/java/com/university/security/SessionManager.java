package com.university.security;

import com.university.dao.UserSessionDAO;
import com.university.util.ConfigReader;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Properties;

public final class SessionManager {

    private static final Logger logger = LoggerFactory.getLogger(SessionManager.class);
    private static final int SESSION_TIMEOUT_MINUTES;

    static {
        int timeout = 30;
        try {
            Properties props = ConfigReader.loadProperties("security.properties");
            timeout = Integer.parseInt(
                    ConfigReader.getProperty(props, "session.timeout.minutes", "30"));
        } catch (Exception e) {
            logger.warn("Could not load session timeout, using 30 minutes", e);
        }
        SESSION_TIMEOUT_MINUTES = timeout;
        logger.info("Session timeout set to {} minutes", SESSION_TIMEOUT_MINUTES);
    }

    private SessionManager() {}

    public static void configureSession(HttpSession session) {
        if (session == null) return;
        session.setMaxInactiveInterval(SESSION_TIMEOUT_MINUTES * 60);
        logger.debug("Session {} configured (timeout {} min)", session.getId(), SESSION_TIMEOUT_MINUTES);
    }

    /**
     * Invalidates all sessions for the given user (including the current one).
     * If you need to preserve the current session, extend {@link UserSessionDAO} with
     * a method that excludes a specific session ID.
     *
     * @param userId     the user ID
     * @param currentSessionId (not used currently – all sessions are invalidated)
     * @param sessionDAO the DAO for user sessions (may be null)
     */
    public static void invalidateOtherSessions(Long userId, String currentSessionId, UserSessionDAO sessionDAO) {
        if (sessionDAO == null) {
            logger.debug("UserSessionDAO not available – cannot invalidate other sessions");
            return;
        }
        try {
            // Expire all active sessions for the user (existing method)
            sessionDAO.expireAllForUser(userId);
            logger.info("Invalidated all sessions for user {}", userId);
        } catch (Exception e) {
            logger.error("Failed to invalidate sessions for user {}", userId, e);
        }
    }

    public static int getTimeoutMinutes() {
        return SESSION_TIMEOUT_MINUTES;
    }
}