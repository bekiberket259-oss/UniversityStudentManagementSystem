package com.university.controller;

import com.university.model.User;
import com.university.service.AuditService;
import com.university.service.UserService;
import com.university.service.impl.AuditServiceImpl;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/users/delete")
public class DeleteUserServlet extends HttpServlet {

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

        // Prevent deleting yourself
        if (targetUserId.equals(currentUser.getId())) {
            sendRedirectWithMessage(request, response, "errorMessage", "You cannot delete your own account.");
            return;
        }

        User targetUser = userService.getUserById(targetUserId);
        if (targetUser == null) {
            sendRedirectWithMessage(request, response, "errorMessage", "User not found.");
            return;
        }

        // Protect SUPER_ADMIN from deletion
        if ("SUPER_ADMIN".equalsIgnoreCase(targetUser.getRole())) {
            sendRedirectWithMessage(request, response, "errorMessage", "Cannot delete a SUPER_ADMIN account.");
            return;
        }

        // Perform soft delete: set enabled = false (or call a dedicated disable method)
        // Assuming your UserService has a disableUser method; otherwise, you can directly update the DAO.
        // For simplicity, we'll use a hypothetical disableUser method.
        // In your UserServiceImpl, you can implement it to set user.setEnabled(false) and update.
        // Here we'll call userService.disableUser(targetUserId);
        // If you don't have that method yet, you can do:
        targetUser.setEnabled(false);
        userService.updateUser(targetUser);   // updateUser must be present in UserService

        auditService.logAction(currentUser.getId(), "DISABLE_USER", "users", targetUserId,
                "enabled", "disabled", request.getRemoteAddr());

        sendRedirectWithMessage(request, response, "successMessage", "User account disabled successfully.");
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