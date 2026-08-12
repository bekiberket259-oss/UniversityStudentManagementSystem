package com.university.controller;

import com.university.model.User;
import com.university.service.NotificationService;
import com.university.service.impl.NotificationServiceImpl;
import com.university.util.CsrfTokenStore;
import com.university.util.FlashMessageUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/notification/send")
public class SendNotificationServlet extends HttpServlet {

    private NotificationService notificationService;

    // Rate limiting – in‑memory (use a distributed store in production)
    private static final Map<Long, int[]> rateStore = new HashMap<>();
    private static final int MAX_SEND_REQUESTS = 5;
    private static final long TIME_WINDOW_MS = 10 * 60 * 1000L; // 10 minutes

    @Override
    public void init() throws ServletException {
        notificationService = new NotificationServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        User user = (User) session.getAttribute("user");
        if (!"ADMIN".equalsIgnoreCase(user.getRole()) &&
            !"REGISTRAR".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // Provide CSRF token
        request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
        request.getRequestDispatcher("/notification/sendNotification.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        User user = (User) session.getAttribute("user");
        if (!"ADMIN".equalsIgnoreCase(user.getRole()) &&
            !"REGISTRAR".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // CSRF validation
        String token = request.getParameter("_csrf");
        if (!CsrfTokenStore.isValid(session, token)) {
            FlashMessageUtil.setErrorMessage(session, "Invalid form submission.");
            response.sendRedirect(request.getContextPath() + "/notification/send");
            return;
        }
        session.removeAttribute(CsrfTokenStore.CSRF_TOKEN_SESSION_KEY);

        // Rate limiting per user
        synchronized (rateStore) {
            long now = System.currentTimeMillis();
            int[] data = rateStore.computeIfAbsent(user.getId(), k -> new int[]{0, (int) now});
            if (now - data[1] > TIME_WINDOW_MS) {
                data[0] = 0;
                data[1] = (int) now;
            }
            if (data[0] >= MAX_SEND_REQUESTS) {
                long waitSeconds = (data[1] + TIME_WINDOW_MS - now) / 1000;
                FlashMessageUtil.setErrorMessage(session,
                        "Too many notifications sent. Please wait " + waitSeconds + " seconds.");
                response.sendRedirect(request.getContextPath() + "/notification/send");
                return;
            }
            data[0]++;
        }

        // Extract parameters
        String userIdsRaw = request.getParameter("userIds");
        String title = request.getParameter("title");
        String message = request.getParameter("message");

        Map<String, String> errors = new HashMap<>();

        // Validate title
        if (title == null || title.isBlank() || title.length() > 100) {
            errors.put("title", "Title is required and must not exceed 100 characters.");
        }

        // Validate message
        if (message == null || message.isBlank() || message.length() > 2000) {
            errors.put("message", "Message is required and must not exceed 2000 characters.");
        }

        // Validate recipients
        Set<Long> validIds = new LinkedHashSet<>();
        if (userIdsRaw == null || userIdsRaw.isBlank()) {
            errors.put("userIds", "Please enter at least one user ID.");
        } else {
            String[] parts = userIdsRaw.split(",");
            for (String part : parts) {
                String trimmed = part.trim();
                if (trimmed.isEmpty()) continue;
                try {
                    Long id = Long.parseLong(trimmed);
                    if (id > 0) {
                        validIds.add(id);
                    }
                } catch (NumberFormatException ignored) {
                    // ignore malformed IDs
                }
            }
            if (validIds.isEmpty()) {
                errors.put("userIds", "No valid user IDs found.");
            } else if (validIds.size() > 100) {
                errors.put("userIds", "You can send to a maximum of 100 recipients at a time.");
            }
        }

        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
            request.getRequestDispatcher("/notification/sendNotification.jsp").forward(request, response);
            return;
        }

        // Call service to send notifications (service verifies recipient existence)
        try {
            notificationService.sendBulkNotification(validIds, title, message, user.getId());
            FlashMessageUtil.setSuccessMessage(session, "Notification sent to " + validIds.size() + " recipient(s).");
        } catch (IllegalArgumentException e) {
            FlashMessageUtil.setErrorMessage(session, e.getMessage());
        } catch (Exception e) {
            FlashMessageUtil.setErrorMessage(session, "Failed to send notification. Please try again.");
            getServletContext().log("Notification sending error", e);
        }

        // PRG redirect back to form (so success/error shown)
        response.sendRedirect(request.getContextPath() + "/notification/send");
    }
}