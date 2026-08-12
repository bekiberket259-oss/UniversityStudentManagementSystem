package com.university.security.web;

import com.university.service.UserService;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

//@WebFilter(urlPatterns = "/login")
public class AccountLockoutFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(AccountLockoutFilter.class);
    private UserService userService;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        userService = (UserService) filterConfig.getServletContext().getAttribute("userService");
        if (userService == null) {
            logger.warn("UserService not available – AccountLockoutFilter disabled");
        }
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        if (userService == null) {
            chain.doFilter(req, res);
            return;
        }

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        if ("POST".equalsIgnoreCase(request.getMethod())) {
            String username = request.getParameter("username");
            if (username != null && !username.isBlank()) {
                try {
                    if (userService.isAccountLocked(username.trim())) {
                        logger.warn("Login attempt for locked account: {}", username);
                        request.setAttribute("error", "Invalid username or password.");
                        request.getRequestDispatcher("/login.jsp").forward(request, response);
                        return;
                    }
                } catch (Exception e) {
                    logger.error("Error checking lock status for {}", username, e);
                    // Continue to servlet – the servlet will handle the error
                }
            }
        }
        chain.doFilter(req, res);
    }

    @Override
    public void destroy() {}
}