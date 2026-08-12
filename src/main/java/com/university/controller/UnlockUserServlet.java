package com.university.controller;

import com.university.model.User;
import com.university.service.AuditService;
import com.university.service.UserService;
import com.university.service.impl.AuditServiceImpl;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/users/unlock")
public class UnlockUserServlet extends HttpServlet {

    private UserService userService;
    private AuditService auditService;

    @Override
    public void init() {
        userService = (UserService) getServletContext().getAttribute("userService");
        if (userService == null) {
            throw new IllegalStateException("UserService not available");
        }
        auditService = (AuditService) getServletContext().getAttribute("auditService");
        if (auditService == null) {
            auditService = new AuditServiceImpl();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;

        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        if (!validateCsrf(session, request.getParameter("_csrf"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF token invalid");
            return;
        }

        Long targetUserId = parseLong(request.getParameter("id"));
        if (targetUserId == null) {
            sendRedirectWithMessage(request, response, "errorMessage", "Invalid user ID.");
            return;
        }

        User targetUser = userService.getUserById(targetUserId);
        if (targetUser == null) {
            sendRedirectWithMessage(request, response, "errorMessage", "User not found.");
            return;
        }

        // Unlock is allowed even for SUPER_ADMIN? Normally yes; you can adjust if needed.
        userService.unlockAccount(targetUserId);

        auditService.logAction(currentUser.getId(), "UNLOCK_USER", "users", targetUserId,
                "locked", "unlocked", request.getRemoteAddr());

        sendRedirectWithMessage(request, response, "successMessage", "Account unlocked successfully.");
    }

    private boolean validateCsrf(HttpSession session, String token) {
        String sessionToken = (String) session.getAttribute("csrfToken");
        return sessionToken != null && sessionToken.equals(token);
    }

    private void sendRedirectWithMessage(HttpServletRequest request, HttpServletResponse response,
                                         String msgType, String message) throws IOException {
        request.getSession().setAttribute(msgType, message);
        response.sendRedirect(request.getContextPath() + "/admin/users");
    }

    private Long parseLong(String value) {
        try {
            return Long.parseLong(value.trim());
        } catch (Exception e) {
            return null;
        }
    }
}