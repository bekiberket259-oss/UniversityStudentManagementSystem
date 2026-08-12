package com.university.security.csrf;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Validates CSRF tokens using constant‑time comparison and length checks.
 */
public class CsrfValidator {

    private CsrfValidator() {}

    /**
     * @return true if the submitted token matches the session token.
     */
    public static boolean isValid(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }

        String sessionToken = (String) session.getAttribute(CsrfConstants.CSRF_SESSION_KEY);
        if (sessionToken == null) {
            return false;
        }

        // Obtain the token from request parameter or header
        String requestToken = request.getParameter(CsrfConstants.DEFAULT_PARAMETER_NAME);
        if (requestToken == null || requestToken.isBlank()) {
            requestToken = request.getHeader(CsrfConstants.DEFAULT_HEADER_NAME);
        }

        // Basic sanity checks
        if (requestToken == null || requestToken.length() > CsrfConstants.MAX_TOKEN_LENGTH) {
            return false;
        }

        // Constant‑time comparison to prevent timing attacks
        return MessageDigest.isEqual(
                sessionToken.getBytes(StandardCharsets.UTF_8),
                requestToken.getBytes(StandardCharsets.UTF_8));
    }
}