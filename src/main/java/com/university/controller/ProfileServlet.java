package com.university.controller;

import com.university.model.User;
import com.university.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Objects;

@WebServlet("/profile/*")
public class ProfileServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(ProfileServlet.class);
    private UserService userService;

    @Override
    public void init() {
        userService = (UserService) getServletContext().getAttribute("userService");
        if (userService == null) throw new IllegalStateException("UserService not available");
    }

    private boolean isValidCsrf(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return false;
        String sessionToken = (String) session.getAttribute("csrfToken");
        String requestToken = request.getParameter("_csrf");
        return sessionToken != null && Objects.equals(sessionToken, requestToken);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

        String action = request.getPathInfo();
        if (action == null || action.equals("/")) action = "/view";

        User user = (User) session.getAttribute("user");
        if (action.equals("/view")) {
            request.setAttribute("profile", user);
            request.getRequestDispatcher("/profile/myProfile.jsp").forward(request, response);
        } else if (action.equals("/changePassword")) {
            request.getRequestDispatcher("/profile/changePassword.jsp").forward(request, response);
        } else if (action.equals("/setup2FA")) {
            request.getRequestDispatcher("/profile/setup2FA.jsp").forward(request, response);
        } else {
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
        if (!isValidCsrf(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
            return;
        }

        String action = request.getPathInfo();
        if (action == null) action = "/";

        switch (action) {
            case "/changePassword":
                changePassword(request, response);
                break;
            case "/setup2FA":
                setup2FA(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void changePassword(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        User user = (User) request.getSession().getAttribute("user");
        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (currentPassword == null || newPassword == null || confirmPassword == null ||
            !newPassword.equals(confirmPassword)) {
            request.setAttribute("error", "Passwords do not match or fields are missing.");
            request.getRequestDispatcher("/profile/changePassword.jsp").forward(request, response);
            return;
        }

        try {
            boolean success = userService.changePassword(user.getId(), currentPassword, newPassword);
            if (success) {
                logger.info("Password changed for user {}", user.getId());
                request.setAttribute("message", "Password changed successfully.");
                request.getRequestDispatcher("/profile/changePassword.jsp").forward(request, response);
            } else {
                request.setAttribute("error", "Current password is incorrect.");
                request.getRequestDispatcher("/profile/changePassword.jsp").forward(request, response);
            }
        } catch (Exception e) {
            logger.error("Password change failed", e);
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/profile/changePassword.jsp").forward(request, response);
        }
    }

    private void setup2FA(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        User user = (User) request.getSession().getAttribute("user");
        String code = request.getParameter("code");

        try {
            boolean verified = userService.verify2FASetup(user.getId(), code);
            if (verified) {
                user.setTotpSecret("enabled"); // dummy update
                request.getSession().setAttribute("user", user);  // fixed: session() -> getSession()
                request.setAttribute("message", "2FA enabled successfully.");
            } else {
                request.setAttribute("error", "Invalid verification code.");
            }
        } catch (Exception e) {
            request.setAttribute("error", e.getMessage());
        }
        request.getRequestDispatcher("/profile/setup2FA.jsp").forward(request, response);
    }
}