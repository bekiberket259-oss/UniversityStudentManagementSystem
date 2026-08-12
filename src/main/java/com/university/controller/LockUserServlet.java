package com.university.controller;

import com.university.model.User;
import com.university.service.AuditService;
import com.university.service.UserService;
import com.university.service.impl.AuditServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/users/lock")
public class LockUserServlet extends HttpServlet {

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
            auditService = new AuditServiceImpl(); // fallback
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;

        // 1. Authentication & Authorization
        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // 2. CSRF validation
        String sessionToken = (String) session.getAttribute("csrfToken");
        String requestToken = request.getParameter("_csrf");
        if (sessionToken == null || !sessionToken.equals(requestToken)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF token invalid");
            return;
        }

        Long targetUserId = parseLong(request.getParameter("id"));
        if (targetUserId == null) {
            sendRedirectWithMessage(request, response, "errorMessage", "Invalid user ID.");
            return;
        }

        // 3. Prevent locking yourself
        if (targetUserId.equals(currentUser.getId())) {
            sendRedirectWithMessage(request, response, "errorMessage", "You cannot lock your own account.");
            return;
        }

        User targetUser = userService.getUserById(targetUserId);
        if (targetUser == null) {
            sendRedirectWithMessage(request, response, "errorMessage", "User not found.");
            return;
        }

        // 4. Protect SUPER_ADMIN / system roles (adjust as needed)
        if ("SUPER_ADMIN".equalsIgnoreCase(targetUser.getRole())) {
            sendRedirectWithMessage(request, response, "errorMessage", "Cannot lock a SUPER_ADMIN account.");
            return;
        }

        // 5. Perform lock
        userService.lockAccount(targetUserId);

        // 6. Audit log
        auditService.logAction(currentUser.getId(), "LOCK_USER", "users", targetUserId,
                "unlocked", "locked", request.getRemoteAddr());

        sendRedirectWithMessage(request, response, "successMessage", "Account locked successfully.");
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