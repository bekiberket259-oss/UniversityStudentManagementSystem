package com.university.controller;

import com.university.model.User;
import com.university.service.*;
import com.university.util.PaginationHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Objects;

@WebServlet("/admin/*")
public class AdminServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(AdminServlet.class);
    private UserService userService;
    private AuditService auditService;
    private CampusService campusService;      // ensure CampusService.java exists in com.university.service
    private EmailService emailService;

    @Override
    public void init() {
        userService = (UserService) getServletContext().getAttribute("userService");
        auditService = (AuditService) getServletContext().getAttribute("auditService");
        campusService = (CampusService) getServletContext().getAttribute("campusService");
        emailService = (EmailService) getServletContext().getAttribute("emailService");
    }

    private boolean isAuthorized(HttpSession session, String... allowedRoles) {
        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() == null) return false;
        for (String role : allowedRoles) {
            if (role.equalsIgnoreCase(user.getRole())) return true;
        }
        return false;
    }

    private boolean isValidCsrf(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return false;
        String sessionToken = (String) session.getAttribute("csrfToken");
        String requestToken = request.getParameter("_csrf");
        return sessionToken != null && Objects.equals(sessionToken, requestToken);
    }

    private void preventCaching(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (!isAuthorized(session, "ADMIN")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        preventCaching(response);

        String action = request.getPathInfo();
        if (action == null || action.equals("/")) action = "/dashboard";

        switch (action) {
            case "/dashboard":
                showAdminDashboard(request, response);
                break;
            case "/users":
                listUsers(request, response);
                break;
            case "/roles":
                listRoles(request, response);
                break;
            case "/auditLogs":
                showAuditLogs(request, response);
                break;
            case "/campuses":
                listCampuses(request, response);
                break;
            case "/announcement":
                showAnnouncementForm(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (!isAuthorized(session, "ADMIN")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (!isValidCsrf(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
            return;
        }

        String action = request.getPathInfo();
        if (action == null) action = "/";

        switch (action) {
            case "/lockUser":
                lockUser(request, response);
                break;
            case "/unlockUser":
                unlockUser(request, response);
                break;
            case "/sendAnnouncement":
                sendAnnouncement(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // ---------- Dashboard ----------
    private void showAdminDashboard(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("userCount", userService.countAll());
        request.getRequestDispatcher("/dashboard/AdminDashboard.jsp").forward(request, response);
    }

    // ---------- User management ----------
    private void listUsers(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int page = PaginationHelper.getPageParam(request);
        if (page < 1) page = 1;
        int pageSize = 20;
        try {
            var users = userService.getAllUsers(page, pageSize);
            long total = userService.countAll();
            int totalPages = (int) Math.ceil((double) total / pageSize);
            request.setAttribute("users", users);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            request.getRequestDispatcher("/admin/manageUsers.jsp").forward(request, response);
        } catch (Exception e) {
            logger.error("Failed to list users", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to load user list");
        }
    }

    private void lockUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String userIdStr = request.getParameter("userId");
        if (userIdStr == null || userIdStr.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing user ID");
            return;
        }
        Long userId;
        try {
            userId = Long.parseLong(userIdStr.trim());
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid user ID");
            return;
        }
        try {
            userService.lockAccount(userId);
            logger.info("Admin locked user {}", userId);
            response.sendRedirect(request.getContextPath() + "/admin/users");
        } catch (Exception e) {
            logger.error("Error locking user", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Could not lock user");
        }
    }

    private void unlockUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String userIdStr = request.getParameter("userId");
        if (userIdStr == null || userIdStr.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing user ID");
            return;
        }
        Long userId;
        try {
            userId = Long.parseLong(userIdStr.trim());
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid user ID");
            return;
        }
        try {
            userService.unlockAccount(userId);
            logger.info("Admin unlocked user {}", userId);
            response.sendRedirect(request.getContextPath() + "/admin/users");
        } catch (Exception e) {
            logger.error("Error unlocking user", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Could not unlock user");
        }
    }

    // ---------- Roles ----------
    private void listRoles(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/admin/manageRoles.jsp").forward(request, response);
    }

    // ---------- Audit Logs ----------
    private void showAuditLogs(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int page = PaginationHelper.getPageParam(request);
        if (page < 1) page = 1;
        // In a real implementation, call auditService.getLogsForUser(...) etc.
        request.getRequestDispatcher("/admin/auditLogs.jsp").forward(request, response);
    }

    // ---------- Campuses ----------
    private void listCampuses(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int page = PaginationHelper.getPageParam(request);
        if (page < 1) page = 1;
        try {
            var campuses = campusService.getAllCampuses(page, 20);
            request.setAttribute("campuses", campuses);
            request.getRequestDispatcher("/admin/campusManagement.jsp").forward(request, response);
        } catch (Exception e) {
            logger.error("Failed to list campuses", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to load campuses");
        }
    }

    // ---------- Announcements ----------
    private void showAnnouncementForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/admin/sendAnnouncement.jsp").forward(request, response);
    }

    private void sendAnnouncement(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String subject = request.getParameter("subject");
        String message = request.getParameter("message");
        String recipientsType = request.getParameter("recipients"); // "ALL_STUDENTS", etc.

        if (subject == null || subject.isBlank() || message == null || message.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Subject and message required");
            return;
        }
        logger.info("Admin sending announcement: {}", subject);
        // emailService.sendAnnouncement(recipientList, subject, message);
        response.sendRedirect(request.getContextPath() + "/admin/announcement?sent=true");
    }
}