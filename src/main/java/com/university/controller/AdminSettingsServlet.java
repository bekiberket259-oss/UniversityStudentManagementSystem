package com.university.controller;

import com.university.dao.SystemSettingsDAO;
import com.university.dao.impl.SystemSettingsDAOImpl;
import com.university.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/admin/settings")
public class AdminSettingsServlet extends HttpServlet {

    private SystemSettingsDAO settingsDAO;

    @Override
    public void init() {
        settingsDAO = new SystemSettingsDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Only SUPER_ADMIN can access this page
        User currentUser = (User) request.getSession().getAttribute("user");
        if (currentUser == null || !"SUPER_ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        Map<String, String> settings = settingsDAO.getAllSettings();
        request.setAttribute("systemSettings", settings);
        request.getRequestDispatcher("/systemSettings.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // CSRF check
        String sessionToken = (String) session.getAttribute("csrfToken");
        String requestToken = request.getParameter("_csrf");
        if (sessionToken == null || !sessionToken.equals(requestToken)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null || !"SUPER_ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String action = request.getParameter("action");
        if ("restoreDefaults".equals(action)) {
            restoreDefaults();
            session.setAttribute("successMessage", "Settings restored to factory defaults.");
            response.sendRedirect(request.getContextPath() + "/admin/settings");
            return;
        }

        // Save all incoming parameters (skip _csrf, action, saveSection)
        Map<String, String[]> paramMap = request.getParameterMap();
        for (String key : paramMap.keySet()) {
            if ("_csrf".equals(key) || "action".equals(key) || "saveSection".equals(key)) {
                continue;
            }
            String value = paramMap.get(key)[0];
            if (value == null) value = "";
            // Do not overwrite SMTP password if left blank
            if ("smtpPassword".equals(key) && value.isEmpty()) {
                continue;
            }
            settingsDAO.setSetting(key, value);
        }

        session.setAttribute("successMessage", "Settings saved successfully.");
        response.sendRedirect(request.getContextPath() + "/admin/settings");
    }

    private void restoreDefaults() {
        Map<String, String> defaults = new LinkedHashMap<>();
        defaults.put("university.name", "Debre Markos University");
        defaults.put("system.timezone", "Africa/Addis_Ababa");
        defaults.put("system.language", "en");
        defaults.put("security.session.timeout", "30");
        defaults.put("security.lockout.threshold", "5");
        defaults.put("security.lockout.duration", "15");
        defaults.put("password.min.length", "12");
        defaults.put("password.require.uppercase", "true");
        defaults.put("password.require.lowercase", "true");
        defaults.put("password.require.digit", "true");
        defaults.put("password.require.special", "true");
        defaults.put("password.history.size", "5");
        defaults.put("security.2fa.enabled", "false");
        defaults.put("rate.limit.login", "10");
        defaults.put("rate.limit.api", "60");
        defaults.put("mail.smtp.host", "smtp.gmail.com");
        defaults.put("mail.smtp.port", "587");
        defaults.put("mail.username", "");
        defaults.put("mail.smtp.auth", "true");
        defaults.put("mail.smtp.starttls.enable", "true");
        defaults.put("mail.default.from", "noreply@dmu.edu.et");
        defaults.put("db.backup.dir", "/var/backups/usms");
        defaults.put("db.backup.retention.days", "30");
        defaults.put("db.backup.retention.max.count", "30");
        defaults.put("db.backup.schedule", "02:00");
        defaults.put("notification.enrollment", "true");
        defaults.put("notification.grade", "true");
        defaults.put("notification.announcement", "true");
        defaults.put("audit.retention.days", "365");
        defaults.put("audit.login", "true");
        defaults.put("audit.user.changes", "true");
        defaults.put("system.maintenance.mode", "false");
        settingsDAO.replaceAllSettings(defaults);
    }
}