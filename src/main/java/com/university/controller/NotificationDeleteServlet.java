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

@WebServlet("/notification/delete")
public class NotificationDeleteServlet extends HttpServlet {

    private NotificationService notificationService;

    @Override
    public void init() throws ServletException {
        notificationService = new NotificationServiceImpl();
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

        // CSRF validation
        if (!CsrfTokenStore.isValid(session, request.getParameter("_csrf"))) {
            FlashMessageUtil.setErrorMessage(session, "Invalid form submission.");
            response.sendRedirect(request.getContextPath() + "/notification/inbox");
            return;
        }
        session.removeAttribute(CsrfTokenStore.CSRF_TOKEN_SESSION_KEY);

        Long id = null;
        try {
            id = Long.parseLong(request.getParameter("id"));
        } catch (NumberFormatException e) {
            FlashMessageUtil.setErrorMessage(session, "Invalid notification ID.");
            response.sendRedirect(request.getContextPath() + "/notification/inbox");
            return;
        }

        try {
            notificationService.deleteNotification(id, user.getId());
            FlashMessageUtil.setSuccessMessage(session, "Notification deleted.");
        } catch (SecurityException e) {
            FlashMessageUtil.setErrorMessage(session, "Access denied.");
        }

        response.sendRedirect(request.getContextPath() + "/notification/inbox");
    }
}