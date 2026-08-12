package com.university.controller;

import com.university.model.User;
import com.university.service.NotificationService;
import com.university.service.impl.NotificationServiceImpl;
import com.university.util.CsrfTokenStore;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

@WebServlet("/notification/inbox")
public class NotificationInboxServlet extends HttpServlet {

    private NotificationService notificationService;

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

        int page = 1;
        try { page = Integer.parseInt(request.getParameter("page")); } catch (Exception ignored) {}
        String filter = request.getParameter("filter");

        Map<String, Object> data = notificationService.getInbox(user.getId(), page, filter);

        request.setAttribute("notifications", data.get("notifications"));
        request.setAttribute("currentPage", data.get("currentPage"));
        request.setAttribute("totalPages", data.get("totalPages"));
        request.setAttribute("unreadCount", data.get("unreadCount"));
        request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));

        request.getRequestDispatcher("/notification/inbox.jsp").forward(request, response);
    }
}