package com.university.security.web;

import com.university.security.context.AccessDecisionManager;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

//@WebFilter(urlPatterns = "/*")
public class AuthorizationFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(AuthorizationFilter.class);

    private static final Map<String, String> ROLE_REQUIREMENTS = new LinkedHashMap<>();
    static {
        // Administrator areas
        ROLE_REQUIREMENTS.put("/admin/.*", "ADMIN");
        ROLE_REQUIREMENTS.put("/api/admin/.*", "ADMIN");

        // Registrar areas
        ROLE_REQUIREMENTS.put("/registrar/.*", "REGISTRAR");
        ROLE_REQUIREMENTS.put("/api/registrar/.*", "REGISTRAR");

        // Instructor‑specific API endpoints
        ROLE_REQUIREMENTS.put("/api/instructor/.*", "INSTRUCTOR,ADMIN");

        // Student‑specific API endpoints (if any)
        ROLE_REQUIREMENTS.put("/api/student/.*", "STUDENT,ADMIN");

        // Attendance: view allowed for all authenticated; update restricted
        ROLE_REQUIREMENTS.put("/attendance/update", "INSTRUCTOR,ADMIN,REGISTRAR");

        // Course management (CRUD) – Registrar or Admin
        ROLE_REQUIREMENTS.put("/course/(add|edit|delete)", "ADMIN,REGISTRAR");

        // Enrollment actions – Registrar or Admin
        ROLE_REQUIREMENTS.put("/enrollment/(enroll|drop)", "ADMIN,REGISTRAR");

        // Grade entry – Instructor or Admin
        ROLE_REQUIREMENTS.put("/grade/enter", "INSTRUCTOR,ADMIN");

        // Attendance marking – Instructor or Admin
        ROLE_REQUIREMENTS.put("/attendance/mark", "INSTRUCTOR,ADMIN");

        // Reports – Admin, Registrar, Instructor
        ROLE_REQUIREMENTS.put("/report/.*", "ADMIN,REGISTRAR,INSTRUCTOR");
        ROLE_REQUIREMENTS.put("/attendance/mark", "INSTRUCTOR,ADMIN");
ROLE_REQUIREMENTS.put("/api/attendance/students", "INSTRUCTOR,ADMIN");
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("AuthorizationFilter initialised");
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String path = request.getRequestURI().substring(request.getContextPath().length());

        for (Map.Entry<String, String> entry : ROLE_REQUIREMENTS.entrySet()) {
            if (Pattern.matches(entry.getKey(), path)) {
                String[] requiredRoles = entry.getValue().split(",");
                if (!AccessDecisionManager.hasAnyRole(requiredRoles)) {
                    logger.warn("Access denied for user to {} (required roles: {})", path, entry.getValue());
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "You are not authorized to access this resource");
                    return;
                }
                break;
            }
        }
        chain.doFilter(req, res);
    }

    @Override
    public void destroy() {}
}