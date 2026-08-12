package com.university.security.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

//@WebFilter(urlPatterns = "/*")
public class WebSecurityHeadersFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(WebSecurityHeadersFilter.class);

    private static final String HSTS_HEADER = "max-age=31536000; includeSubDomains; preload";
    private static final String X_FRAME_OPTIONS = "DENY";
    private static final String X_CONTENT_TYPE_OPTIONS = "nosniff";
    private static final String REFERRER_POLICY = "strict-origin-when-cross-origin";
    private static final String X_XSS_PROTECTION = "1; mode=block";
    private static final String PERMISSIONS_POLICY = "camera=(), microphone=(), geolocation=(), interest-cohort=()";
    private static final String CSP =
            "default-src 'self'; " +
            "script-src 'self' 'unsafe-inline' 'unsafe-eval' https://cdn.jsdelivr.net; " +
            "style-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net https://fonts.googleapis.com; " +
            "font-src 'self' https://fonts.gstatic.com; " +
            "img-src 'self' data:; " +
            "frame-ancestors 'none'; " +
            "form-action 'self'; " +
            "base-uri 'self';";

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("WebSecurityHeadersFilter initialised");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        if (request.isSecure()) {
            httpResponse.setHeader("Strict-Transport-Security", HSTS_HEADER);
        }
        httpResponse.setHeader("X-Frame-Options", X_FRAME_OPTIONS);
        httpResponse.setHeader("X-Content-Type-Options", X_CONTENT_TYPE_OPTIONS);
        httpResponse.setHeader("Referrer-Policy", REFERRER_POLICY);
        httpResponse.setHeader("X-XSS-Protection", X_XSS_PROTECTION);
        httpResponse.setHeader("Permissions-Policy", PERMISSIONS_POLICY);
        httpResponse.setHeader("Content-Security-Policy", CSP);
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() { /* nothing */ }
}