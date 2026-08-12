package com.university.controller;

import com.university.model.User;
import com.university.service.UserService;
import com.university.service.impl.UserServiceImpl;
import com.university.util.CsrfTokenStore;
import com.university.util.FlashMessageUtil;
import com.university.util.TOTPUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/profile/setup-2fa")   // ← matches the JSP action
public class Setup2FAServlet extends HttpServlet {

    private UserService userService;
    private static final String PENDING_TOTP_SECRET = "pendingTotpSecret";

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
        User user = (User) session.getAttribute("user");

        // Determine 2FA state
        String state;
        String secretKey = null;
        if (user.getTotpSecret() != null && !user.getTotpSecret().isBlank() && user.isTotpEnabled()) {
            state = "ENABLED";
        } else {
            String pendingSecret = (String) session.getAttribute(PENDING_TOTP_SECRET);
            if (pendingSecret != null) {
                state = "SETUP_PENDING";
                secretKey = pendingSecret;
            } else {
                state = "DISABLED";
            }
        }

        request.setAttribute("twoFactorState", state);
        if (secretKey != null) {
            request.setAttribute("secretKey", secretKey);
        }
        request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));

        request.getRequestDispatcher("/profile/setup2fa.jsp").forward(request, response);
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
        String token = request.getParameter("_csrf");
        if (!CsrfTokenStore.isValid(session, token)) {
            FlashMessageUtil.setErrorMessage(session, "Invalid form submission.");
            response.sendRedirect(request.getContextPath() + "/profile/setup-2fa");
            return;
        }
        session.removeAttribute(CsrfTokenStore.CSRF_TOKEN_SESSION_KEY);

        String action = request.getParameter("action");

        if ("start".equals(action)) {
            String secret = TOTPUtil.generateSecretKey();
            session.setAttribute(PENDING_TOTP_SECRET, secret);
            FlashMessageUtil.setSuccessMessage(session, "Secret generated. Please scan the QR code.");
        } else if ("verify".equals(action)) {
            String pendingSecret = (String) session.getAttribute(PENDING_TOTP_SECRET);
            String totpCode = request.getParameter("totpCode");
            if (pendingSecret == null || totpCode == null || !totpCode.matches("\\d{6}")) {
                FlashMessageUtil.setErrorMessage(session, "Invalid verification attempt.");
            } else if (TOTPUtil.validateCode(pendingSecret, totpCode)) {
                userService.enable2FA(user.getId(), pendingSecret);   // ensure this method is implemented
                session.removeAttribute(PENDING_TOTP_SECRET);
                FlashMessageUtil.setSuccessMessage(session, "Two‑factor authentication enabled successfully.");
            } else {
                FlashMessageUtil.setErrorMessage(session, "Invalid code. Please try again.");
            }
        } else if ("disable".equals(action)) {
            String currentPassword = request.getParameter("currentPassword");
            String totpCode = request.getParameter("totpCode");
            if (currentPassword == null || currentPassword.isBlank()) {
                FlashMessageUtil.setErrorMessage(session, "Current password is required to disable 2FA.");
            } else {
                try {
                    userService.disable2FA(user.getId(), currentPassword, totpCode);   // ensure this method is implemented
                    session.removeAttribute(PENDING_TOTP_SECRET);
                    FlashMessageUtil.setSuccessMessage(session, "Two‑factor authentication has been disabled.");
                } catch (IllegalArgumentException e) {
                    FlashMessageUtil.setErrorMessage(session, e.getMessage());
                }
            }
        }

        response.sendRedirect(request.getContextPath() + "/profile/setup-2fa");
    }
}