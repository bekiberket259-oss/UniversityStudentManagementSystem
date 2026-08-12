package com.university.security.csrf;

import jakarta.servlet.http.HttpSession;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * Generates and manages CSRF tokens per HTTP session.
 */
public class CsrfTokenManager {

    private static final SecureRandom RANDOM = new SecureRandom();

    private CsrfTokenManager() {}

    /**
     * Returns the current CSRF token for the session.
     * If none exists, a new one is generated and stored.
     */
    public static String getToken(HttpSession session) {
        if (session == null) {
            return null;
        }
        String token = (String) session.getAttribute(CsrfConstants.CSRF_SESSION_KEY);
        if (token == null) {
            token = generateToken();
            session.setAttribute(CsrfConstants.CSRF_SESSION_KEY, token);
        }
        return token;
    }

    /**
     * Generates a fresh token and stores it in the session.
     * Should be called after login and after privilege changes.
     */
    public static String regenerateToken(HttpSession session) {
        String token = generateToken();
        session.setAttribute(CsrfConstants.CSRF_SESSION_KEY, token);
        return token;
    }

    private static String generateToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}