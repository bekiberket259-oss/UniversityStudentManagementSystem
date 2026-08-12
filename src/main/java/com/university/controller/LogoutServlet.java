package com.university.controller;

import com.university.model.User;
import com.university.service.AuditService;          // assumes you have an AuditService
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Objects;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    private AuditService auditService;

    @Override
    public void init() {
        auditService = (AuditService) getServletContext().getAttribute("auditService");
        // auditService may be null – we still perform logout without audit
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // 1. CSRF validation
        String sessionToken = (String) session.getAttribute("csrfToken");
        String requestToken = request.getParameter("_csrf");
        if (sessionToken == null || !Objects.equals(sessionToken, requestToken)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
            return;
        }

        // 2. Audit logout before destroying the session
        User user = (User) session.getAttribute("user");
        if (auditService != null && user != null) {
            auditService.logLogout(user);
        }

        // 3. Clear any persistent remember-me cookies (if used)
        Cookie rememberMe = new Cookie("rememberMe", "");
        rememberMe.setMaxAge(0);
        rememberMe.setPath(request.getContextPath() + "/");
        response.addCookie(rememberMe);

        // 4. Invalidate the session
        session.invalidate();

        // 5. Redirect to login
        response.sendRedirect(request.getContextPath() + "/login");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        // Logout must always be a POST action; redirect GET away
        response.sendRedirect(request.getContextPath() + "/dashboard");
    }
}