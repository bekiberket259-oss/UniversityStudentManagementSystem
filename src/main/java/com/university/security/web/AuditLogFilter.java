package com.university.security.web;

import com.university.service.AuditService;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Set;

//@WebFilter(urlPatterns = "/*")
public class AuditLogFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(AuditLogFilter.class);
    private AuditService auditService;
    private static final Set<String> IGNORED_PATHS = Set.of("/css", "/js", "/images", "/fonts");

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        auditService = (AuditService) filterConfig.getServletContext().getAttribute("auditService");
        if (auditService == null) {
            logger.warn("AuditService not available – AuditLogFilter disabled");
        }
        logger.info("AuditLogFilter initialised");
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        String path = request.getRequestURI().substring(request.getContextPath().length());

        // Skip static resources to avoid noise
        if (isStaticResource(path)) {
            chain.doFilter(req, res);
            return;
        }

        long start = System.currentTimeMillis();
        try {
            chain.doFilter(req, res);
        } finally {
            if (auditService != null) {
                // Asynchronously log the request (simplified – use async or a queue)
                auditService.logAction(null, "HTTP_REQUEST", "request", null,
                        "method=" + request.getMethod() + "&path=" + path,
                        "status=" + ((jakarta.servlet.http.HttpServletResponse) res).getStatus(),
                        request.getRemoteAddr());
            }
        }
    }

    private boolean isStaticResource(String path) {
        return IGNORED_PATHS.stream().anyMatch(path::startsWith);
    }

    @Override
    public void destroy() { /* nothing */ }
}