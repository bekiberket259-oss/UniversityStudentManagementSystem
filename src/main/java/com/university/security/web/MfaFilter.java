package com.university.security.web;

import com.university.model.User;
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
public class MfaFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(MfaFilter.class);
    private static final Set<String> MFA_REQUIRED_ROLES = Set.of("ADMIN");

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("MfaFilter initialised for roles: {}", MFA_REQUIRED_ROLES);
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            chain.doFilter(req, res);
            return;
        }

        User user = (User) session.getAttribute("user");
        String path = request.getRequestURI();

        if (path.endsWith("/setup2FA") || path.endsWith("/verify2FA")) {
            chain.doFilter(req, res);
            return;
        }

        if (MFA_REQUIRED_ROLES.contains(user.getRole().toUpperCase())) {
            Boolean mfaDone = (Boolean) session.getAttribute("mfaVerified");
            if (mfaDone == null || !mfaDone) {
                if (user.getTotpSecret() != null && !user.getTotpSecret().isEmpty()) {
                    response.sendRedirect(request.getContextPath() + "/profile/verify2FA");
                } else {
                    response.sendRedirect(request.getContextPath() + "/profile/setup2FA");
                }
                return;
            }
        }
        chain.doFilter(req, res);
    }

    @Override
    public void destroy() { /* nothing */ }
}