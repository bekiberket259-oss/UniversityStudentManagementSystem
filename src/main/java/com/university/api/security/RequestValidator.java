package com.university.api.security;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.regex.Pattern;

/**
 * Validates incoming API requests for common security issues.
 */
public class RequestValidator {

    private static final Logger logger = LoggerFactory.getLogger(RequestValidator.class);

    // Basic injection patterns
    private static final Pattern SQL_INJECTION = Pattern.compile(".*([';]+|(--)+).*", Pattern.CASE_INSENSITIVE);
    private static final Pattern XSS_PATTERN = Pattern.compile(".*((<script>)|(javascript:)).*", Pattern.CASE_INSENSITIVE);

    /**
     * Performs a suite of validations on the request.
     *
     * @param request the HTTP request
     * @return true if the request is safe, false otherwise
     */
    public static boolean validate(HttpServletRequest request) {
        String path = request.getRequestURI();
        String query = request.getQueryString();
        String userAgent = request.getHeader("User-Agent");

        // Reject suspicious query strings
        if (query != null && (SQL_INJECTION.matcher(query).matches() || XSS_PATTERN.matcher(query).matches())) {
            logger.warn("Suspicious query string blocked: {}", query);
            return false;
        }

        // Validate path – simple length & character check
        if (path.length() > 2000 || containsIllegalChars(path)) {
            logger.warn("Invalid path length or characters: {}", path);
            return false;
        }

        // Deny requests without a valid User-Agent (optional)
        if (userAgent == null || userAgent.trim().isEmpty()) {
            logger.warn("Request missing User-Agent header");
            // In a real API, you might still allow it; adjust as needed.
            // return false;
        }

        return true;
    }

    private static boolean containsIllegalChars(String input) {
        // Reject any control characters or null bytes
        for (char c : input.toCharArray()) {
            if (Character.isISOControl(c) || c == '\0') {
                return true;
            }
        }
        return false;
    }
}