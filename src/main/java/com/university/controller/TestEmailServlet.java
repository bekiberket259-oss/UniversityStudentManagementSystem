package com.university.controller;

import com.university.email.EmailMessage;
import com.university.model.User;
import com.university.service.EmailService;
import com.university.email.EmailServiceImpl;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/admin/settings/test-email")
public class TestEmailServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null || !"SUPER_ADMIN".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // CSRF check
        String sessionToken = (String) session.getAttribute("csrfToken");
        String requestToken = request.getParameter("_csrf");
        if (sessionToken == null || !sessionToken.equals(requestToken)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        try {
            EmailService emailService = new EmailServiceImpl(); // or get from context
            emailService.sendAsync(new EmailMessage(
                user.getEmail(),
                "DMU Portal – Test Email",
                "<p>This is a test email from the University Student Management System.</p>" +
                "<p>Your SMTP settings are configured correctly.</p>"
            ));
            writeJson(response, "{\"success\":true}");
        } catch (Exception e) {
            writeJson(response, "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
        }
    }

    private void writeJson(HttpServletResponse response, String json) throws IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        out.print(json);
        out.flush();
    }
}