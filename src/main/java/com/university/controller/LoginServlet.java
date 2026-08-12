package com.university.controller;

import com.university.model.User;
import com.university.service.UserService;
import com.university.service.impl.UserServiceImpl;
import com.university.util.CsrfTokenStore;
import com.university.util.FlashMessageUtil;
import org.mindrot.jbcrypt.BCrypt;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private UserService userService;

    @Override
    public void init() throws ServletException {
        userService = new UserServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        // If already logged in, redirect to dashboard
        if (session != null && session.getAttribute("user") != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        // Generate CSRF token – this automatically creates a session if one doesn't exist
        String csrfToken = CsrfTokenStore.generateToken(request.getSession(true));
        request.setAttribute("csrfToken", csrfToken);

        // Consume flash messages only if a session already existed (may be null)
        if (session != null) {
            String msg = FlashMessageUtil.consumeSuccessMessage(session);
            if (msg != null) request.setAttribute("message", msg);
            String err = FlashMessageUtil.consumeErrorMessage(session);
            if (err != null) request.setAttribute("error", err);
        }

        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(true);

        // 1. CSRF validation
        String submittedToken = request.getParameter("_csrf");
        if (!CsrfTokenStore.isValid(session, submittedToken)) {
            FlashMessageUtil.setErrorMessage(session, "Invalid or expired form submission.");
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        session.removeAttribute(CsrfTokenStore.CSRF_TOKEN_SESSION_KEY); // consume token

        // 2. Read credentials
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            request.setAttribute("error", "Username and password are required.");
            request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        // 3. Look up user by username
        User user = userService.getUserByUsername(username);

        // ==================== TEMPORARY DEBUG ====================
        System.out.println("===== LOGIN DEBUG =====");
        System.out.println("Username entered: [" + username + "]");
        System.out.println("User found: " + (user != null));

        if (user != null) {
            System.out.println("User ID: " + user.getId());
            System.out.println("DB username: [" + user.getUsername() + "]");
            System.out.println("Role: [" + user.getRole() + "]");
            System.out.println("Locked: " + user.isAccountLocked());
            System.out.println("Deleted: " + user.isDeleted());
            System.out.println("Hash exists: " +
                    (user.getPasswordHash() != null && !user.getPasswordHash().isBlank()));
            System.out.println("Hash prefix: " +
                    (user.getPasswordHash() != null && user.getPasswordHash().length() >= 4
                            ? user.getPasswordHash().substring(0, 4)
                            : "NONE"));
        }

        boolean passwordCorrect = false;
        if (user != null && user.getPasswordHash() != null) {
            try {
                passwordCorrect = BCrypt.checkpw(password, user.getPasswordHash());
            } catch (Exception e) {
                System.out.println("BCrypt ERROR: " + e.getMessage());
                e.printStackTrace();
            }
        }
        System.out.println("Password correct: " + passwordCorrect);
        System.out.println("=======================");
        // ==================== END DEBUG ====================

        if (user == null || !passwordCorrect) {
            request.setAttribute("error", "Invalid username or password.");
            request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        // 4. Check if account is locked
        if (user.isAccountLocked()) {
            request.setAttribute("error", "Your account has been locked. Please contact support.");
            request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        // 5. Successful login – store user in session
        session.setAttribute("user", user);
        session.setAttribute("role", user.getRole());
        userService.resetFailedAttempts(user.getId());

        // 6. Regenerate CSRF token for the authenticated session
        CsrfTokenStore.generateToken(session);

        // 7. Redirect to the appropriate dashboard based on role
        String redirectUrl;
        switch (user.getRole().toUpperCase()) {
            case "ADMIN":
                redirectUrl = "/admin/dashboard";
                break;
            case "REGISTRAR":
                redirectUrl = "/admin/dashboard";   // or a dedicated registrar dashboard
                break;
            case "INSTRUCTOR":
                redirectUrl = "/instructor/dashboard";
                break;
            case "STUDENT":
                redirectUrl = "/student/dashboard";
                break;
            default:
                redirectUrl = "/dashboard";
        }
        response.sendRedirect(request.getContextPath() + redirectUrl);
    }
}