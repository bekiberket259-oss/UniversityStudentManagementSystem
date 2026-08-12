package com.university.controller;

import com.university.util.CsrfTokenStore;
import com.university.util.FlashMessageUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/forgotPassword")
public class ForgotPasswordServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(true);   // create session if missing

        // Generate a CSRF token and store it in the session (same as LoginServlet)
        String csrfToken = CsrfTokenStore.generateToken(session);
        // Also store in request scope so the JSP can read it via ${csrfToken} if needed,
        // but your original JSP uses sessionScope.csrfToken, which is fine.
        request.setAttribute("csrfToken", csrfToken);

        // Prevent browser caching of sensitive pages
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        request.getRequestDispatcher("/forgotPassword.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/forgotPassword");
            return;
        }

        // CSRF validation
        String submittedToken = request.getParameter("_csrf");
        if (!CsrfTokenStore.isValid(session, submittedToken)) {
            FlashMessageUtil.setErrorMessage(session, "Invalid or expired form submission.");
            response.sendRedirect(request.getContextPath() + "/forgotPassword");
            return;
        }
        session.removeAttribute(CsrfTokenStore.CSRF_TOKEN_SESSION_KEY); // consume token

        // Read email (you can add real reset logic later)
        String email = request.getParameter("email");
        if (email == null || email.isBlank()) {
            request.setAttribute("error", "Email address is required.");
            // Regenerate a new token for the form
            request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
            request.getRequestDispatcher("/forgotPassword.jsp").forward(request, response);
            return;
        }

        // For now, just show a success message
        request.setAttribute("message", "If an account with that email exists, a reset link has been sent.");
        request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session)); // new token for further requests
        request.getRequestDispatcher("/forgotPassword.jsp").forward(request, response);
    }
}