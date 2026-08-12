package com.university.security.csrf;

import com.university.util.CsrfTokenStore;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

//@WebFilter("/*")   // or your specific URL pattern
public class CsrfFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        // Skip CSRF check for safe HTTP methods (GET, HEAD, OPTIONS, etc.)
        String method = req.getMethod().toUpperCase();
        if ("GET".equals(method) || "HEAD".equals(method) || "OPTIONS".equals(method)) {
            chain.doFilter(request, response);
            return;
        }

        // For state‑changing methods, validate the CSRF token
        HttpSession session = req.getSession(false);
        if (session == null) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
            return;
        }

        String sessionToken = (String) session.getAttribute(CsrfTokenStore.CSRF_TOKEN_SESSION_KEY);
        String requestToken = req.getParameter("_csrf");   // adjust if you use a header instead

        if (sessionToken == null || requestToken == null || !sessionToken.equals(requestToken)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
            return;
        }

        // Token valid – consume it (one‑time use) if desired, or keep it for AJAX
        session.removeAttribute(CsrfTokenStore.CSRF_TOKEN_SESSION_KEY);

        chain.doFilter(request, response);
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void destroy() {}
}