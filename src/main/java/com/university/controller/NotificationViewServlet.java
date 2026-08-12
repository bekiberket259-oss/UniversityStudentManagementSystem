package com.university.controller;

import com.university.model.Notification;
import com.university.model.User;
import com.university.service.NotificationService;
import com.university.service.impl.NotificationServiceImpl;
import com.university.util.CsrfTokenStore;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/notification/view")
public class NotificationViewServlet extends HttpServlet {

    private NotificationService notificationService;

    @Override
    public void init() throws ServletException {
        notificationService = new NotificationServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Authentication
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        User user = (User) session.getAttribute("user");

        // 2. Validate the ID parameter
        Long id;
        try {
            id = Long.parseLong(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid notification ID.");
            return;
        }

        // 3. Load the notification (ownership verified inside the service)
        Notification notification;
        try {
            notification = notificationService.getNotification(id, user.getId());
        } catch (SecurityException e) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied.");
            return;
        }

        if (notification == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Notification not found.");
            return;
        }

        // 4. Automatically mark as read if it was unread
        if (!notification.isRead()) {
            notificationService.markAsRead(id, user.getId());
            notification.setRead(true);   // reflect the change for the JSP
        }

        // 5. Provide a CSRF token for the delete form in the JSP
        String csrfToken = CsrfTokenStore.generateToken(session);

        request.setAttribute("notification", notification);
        request.setAttribute("csrfToken", csrfToken);

        request.getRequestDispatcher("/notification/viewNotification.jsp").forward(request, response);
    }
}