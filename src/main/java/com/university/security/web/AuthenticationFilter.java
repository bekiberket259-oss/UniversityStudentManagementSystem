package com.university.security.web;

import com.university.security.context.CurrentUser;
import com.university.security.context.SecurityContext;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Set;

//@WebFilter(urlPatterns = "/*")
public class AuthenticationFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationFilter.class);
    private static final Set<String> PUBLIC_PATHS = Set.of(
        "/login", "/logout", "/forgotPassword", "/resetPassword",
        "/css", "/js", "/images", "/fonts", "/favicon.ico", "/api/public"
    );

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("AuthenticationFilter initialised");
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String path = request.getRequestURI().substring(request.getContextPath().length());

        if (isPublicPath(path)) {
            chain.doFilter(req, res);
            return;
        }

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            logger.debug("Unauthenticated access to {} – redirecting to login", path);
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Set the current user into the security context
        CurrentUser currentUser = (CurrentUser) session.getAttribute("currentUser");
        SecurityContext.setCurrentUser(currentUser);
        try {
            chain.doFilter(req, res);
        } finally {
            SecurityContext.clear();
        }
    }

    private boolean isPublicPath(String path) {
        return PUBLIC_PATHS.stream().anyMatch(path::startsWith);
    }

    @Override
    public void destroy() {}
}