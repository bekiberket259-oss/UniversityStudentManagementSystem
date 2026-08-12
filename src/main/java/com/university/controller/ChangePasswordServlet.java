package com.university.controller;

import com.university.model.User;
import com.university.service.UserService;
import com.university.service.impl.UserServiceImpl;
import com.university.util.CsrfTokenStore;
import com.university.util.FlashMessageUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@WebServlet("/profile/change-password")
public class ChangePasswordServlet extends HttpServlet {

    private UserService userService;

    // Rate limiting: user‑id → (attempt count, last attempt time millis)
    private static final Map<Long, int[]> attemptStore = new ConcurrentHashMap<>();
    private static final int MAX_ATTEMPTS = 5;
    private static final long TIME_WINDOW_MS = 15 * 60 * 1000L; // 15 minutes

    @Override
    public void init() throws ServletException {
        userService = new UserServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
        request.getRequestDispatcher("/profile/changepassword.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // CSRF validation
        String token = request.getParameter("_csrf");
        if (!CsrfTokenStore.isValid(session, token)) {
            FlashMessageUtil.setErrorMessage(session, "Invalid form submission.");
            response.sendRedirect(request.getContextPath() + "/profile/change-password");
            return;
        }
        session.removeAttribute(CsrfTokenStore.CSRF_TOKEN_SESSION_KEY);

        User user = (User) session.getAttribute("user");
        Long userId = user.getId();

        // ---------- Rate limiting ----------
        long now = System.currentTimeMillis();
        int[] attemptData = attemptStore.computeIfAbsent(userId, k -> new int[]{0, (int) now});
        // Check if time window expired → reset
        if (now - attemptData[1] > TIME_WINDOW_MS) {
            attemptData[0] = 0;
            attemptData[1] = (int) now;
        }
        if (attemptData[0] >= MAX_ATTEMPTS) {
            // Too many attempts
            long waitSeconds = (attemptData[1] + TIME_WINDOW_MS - now) / 1000;
            FlashMessageUtil.setErrorMessage(session,
                "Too many attempts. Please try again in " + waitSeconds + " seconds.");
            response.sendRedirect(request.getContextPath() + "/profile/change-password");
            return;
        }
        // Increment the attempt counter
        attemptData[0]++;

        // Read password fields
        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        Map<String, String> errors = new HashMap<>();
        if (currentPassword == null || currentPassword.isBlank()) {
            errors.put("currentPassword", "Current password is required.");
        }
        if (newPassword == null || newPassword.isBlank()) {
            errors.put("newPassword", "New password is required.");
        } else if (!newPassword.matches(
                "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{12,128}$")) {
            errors.put("newPassword",
                "Password must be 12‑128 chars with uppercase, lowercase, number, and special character.");
        }
        if (!newPassword.equals(confirmPassword)) {
            errors.put("confirmPassword", "Passwords do not match.");
        }
        if (newPassword != null && newPassword.equals(currentPassword)) {
            errors.put("newPassword", "New password must be different from current password.");
        }

        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
            request.getRequestDispatcher("/profile/changepassword.jsp").forward(request, response);
            return;
        }

        try {
            userService.changePassword(user.getId(), currentPassword, newPassword);
            // On success, clear rate‑limit for this user (they succeeded)
            attemptStore.remove(userId);
            FlashMessageUtil.setSuccessMessage(session,
                    "Password changed successfully. Please log in again.");
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/login");
        } catch (IllegalArgumentException e) {
            // Wrong current password or other business error – rate limit still counts
            errors.put("currentPassword", e.getMessage());
            request.setAttribute("errors", errors);
            request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
            request.getRequestDispatcher("/profile/changepassword.jsp").forward(request, response);
        }
    }
}