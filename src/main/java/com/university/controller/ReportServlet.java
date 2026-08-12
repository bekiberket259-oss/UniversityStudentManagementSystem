package com.university.controller;

import com.university.model.User;
import com.university.service.ReportService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Objects;

@WebServlet("/report/*")
public class ReportServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(ReportServlet.class);
    private ReportService reportService;

    @Override
    public void init() {
        reportService = (ReportService) getServletContext().getAttribute("reportService");
        if (reportService == null) {
            throw new IllegalStateException("ReportService not available in ServletContext");
        }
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

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getPathInfo();
        if (action == null || action.equals("/")) {
            showReportPage(request, response);
        } else if (action.equals("/generate")) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Use POST to generate reports");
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
        if (action == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        if (action.equals("/generate")) {
            generateReport(request, response);
        } else if (action.equals("/export")) {
            exportReport(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showReportPage(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/report/selectReport.jsp").forward(request, response);
    }

    private void generateReport(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        User user = (User) request.getSession().getAttribute("user");
        String reportType = request.getParameter("type");
        String format = request.getParameter("format");

        if (reportType == null || format == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing report type or format");
            return;
        }
        reportType = reportType.toLowerCase().trim();
        format = format.toLowerCase().trim();

        if (!isReportAllowed(user, reportType)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "You are not authorised to generate this report");
            return;
        }

        try {
            String filePath = reportService.generateReport(reportType, format, user);
            // Here you would normally send the file; simplified example
            response.sendRedirect(request.getContextPath() + "/report?success=true");
            logger.info("Report generated: type={}, format={}, by user={}", reportType, format, user.getId());
        } catch (Exception e) {
            logger.error("Error generating report", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Report generation failed: " + e.getMessage());
        }
    }

    private void exportReport(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        User user = (User) request.getSession().getAttribute("user");
        String reportType = request.getParameter("type");
        String format = request.getParameter("format");

        if (reportType == null || format == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing report type or format");
            return;
        }

        if (!isReportAllowed(user, reportType)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "You are not authorised to generate this report");
            return;
        }

        try {
            String jobId = reportService.exportReportAsync(reportType, format, user);
            response.setContentType("application/json");
            response.getWriter().write("{\"status\":\"queued\",\"jobId\":\"" + jobId + "\"}");
            logger.info("Report export queued: type={}, format={}, jobId={}", reportType, format, jobId);
        } catch (Exception e) {
            logger.error("Error queuing report export", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    private boolean isReportAllowed(User user, String reportType) {
        String role = user.getRole().toUpperCase();
        switch (reportType) {
            case "students":
            case "enrollments":
                return "ADMIN".equals(role) || "REGISTRAR".equals(role);
            case "grades":
            case "attendance":
                return "ADMIN".equals(role) || "REGISTRAR".equals(role) || "INSTRUCTOR".equals(role);
            case "transcripts":
                return "ADMIN".equals(role) || "REGISTRAR".equals(role);
            default:
                return false;
        }
    }
}