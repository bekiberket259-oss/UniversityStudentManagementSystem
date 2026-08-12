package com.university.util;

import jakarta.servlet.http.HttpSession;
import java.security.SecureRandom;
import java.util.Base64;

public class CsrfTokenStore {
    public static final String CSRF_TOKEN_SESSION_KEY = "csrfToken";

    private static final SecureRandom random = new SecureRandom();

    /**
     * Generates a new CSRF token, stores it in the session, and returns it.
     */
    public static String generateToken(HttpSession session) {
        byte[] tokenBytes = new byte[32];
        random.nextBytes(tokenBytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
        session.setAttribute(CSRF_TOKEN_SESSION_KEY, token);
        return token;
    }

    /**
     * Validates the submitted token against the one stored in the session.
     */
    public static boolean isValid(HttpSession session, String submittedToken) {
        if (submittedToken == null) {
            return false;
        }
        Object storedToken = session.getAttribute(CSRF_TOKEN_SESSION_KEY);
        return storedToken != null && submittedToken.equals(storedToken);
    }
}