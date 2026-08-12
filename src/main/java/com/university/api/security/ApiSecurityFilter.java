package com.university.api.security;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Security filter for the /api/* endpoints.
 * Checks API key (header "X-API-Key") or Bearer token (Authorization header).
 */
@WebFilter(urlPatterns = "/api/*")
public class ApiSecurityFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(ApiSecurityFilter.class);

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("ApiSecurityFilter initialized for /api/*");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // General request validation (XSS, SQL injection)
        if (!RequestValidator.validate(httpRequest)) {
            httpResponse.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid request");
            return;
        }

        // Try API Key authentication first
        String apiKey = httpRequest.getHeader("X-API-Key");
        if (apiKey != null && !apiKey.isEmpty()) {
            if (ApiKeyManager.isValidApiKey(apiKey)) {
                logger.debug("API key authenticated for client: {}", ApiKeyManager.getClientName(apiKey));
                chain.doFilter(request, response);
                return;
            } else {
                logger.warn("Invalid API key attempt: {}", apiKey);
                httpResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid API key");
                return;
            }
        }

        // Try Bearer token authentication
        String authHeader = httpRequest.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            String subject = TokenValidator.validateToken(token);
            if (subject != null) {
                logger.debug("Token authenticated for subject: {}", subject);
                chain.doFilter(request, response);
                return;
            } else {
                logger.warn("Invalid or expired token");
                httpResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired token");
                return;
            }
        }

        // No valid credentials
        logger.warn("Unauthorized API access attempt to: {}", httpRequest.getRequestURI());
        httpResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing API key or Bearer token");
    }

    @Override
    public void destroy() {
        logger.info("ApiSecurityFilter destroyed");
    }
}