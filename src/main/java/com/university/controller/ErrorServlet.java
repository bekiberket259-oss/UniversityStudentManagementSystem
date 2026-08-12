package com.university.controller;

import com.university.util.ConfigReader;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import java.util.UUID;

/**
 * Central error handler that prepares attributes for error.jsp.
 * Configured in web.xml to catch error codes and exceptions.
 */
@WebServlet("/error")
public class ErrorServlet extends HttpServlet {

    private String supportEmail;
    private String supportPhone;

    @Override
    public void init() {
        try {
            Properties emailProps = ConfigReader.loadProperties("email.properties");
            supportEmail = emailProps.getProperty("support.email", "support@dmu.edu.et");
            supportPhone = emailProps.getProperty("support.phone", "+251-123-456789");
        } catch (Exception e) {
            supportEmail = "support@dmu.edu.et";
            supportPhone = "+251-123-456789";
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Generate a unique reference ID for this error
        String referenceId = UUID.randomUUID().toString().substring(0, 8);
        request.setAttribute("referenceId", referenceId);

        // Timestamp
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss"));
        request.setAttribute("timestamp", timestamp);

        // Check authentication
        boolean authenticated = request.getSession(false) != null
                && request.getSession().getAttribute("user") != null;
        request.setAttribute("authenticated", authenticated);

        // Determine status code (set by container or previous filter)
        Integer statusCode = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
        if (statusCode == null) {
            statusCode = (Integer) request.getAttribute("javax.servlet.error.status_code"); // fallback
        }
        request.setAttribute("statusCode", statusCode);

        // Error message (if any)
        String errorMessage = (String) request.getAttribute("jakarta.servlet.error.message");
        if (errorMessage == null) {
            errorMessage = (String) request.getAttribute("errorMessage"); // custom attribute from servlets
        }
        request.setAttribute("errorMessage", errorMessage);

        // Support contact
        request.setAttribute("supportEmail", supportEmail);
        request.setAttribute("supportPhone", supportPhone);

        // Dynamic year
        request.setAttribute("currentYear", Year.now().getValue());

        // Logo existence (optional, set by AppStartupListener)
        if (request.getServletContext().getAttribute("logoExists") == null) {
            request.getServletContext().setAttribute("logoExists", false);
        }

        // Forward to error.jsp
        request.getRequestDispatcher("/error.jsp").forward(request, response);

        // Log the error for support
        getServletContext().log("Error [" + referenceId + "]: " + statusCode + " - " + errorMessage);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}