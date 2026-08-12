package com.university.controller;

import com.university.backup.BackupService;
import com.university.model.User;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@WebServlet("/admin/backup/create")
public class AdminBackupServlet extends HttpServlet {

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

        BackupService backupService = new BackupService();
        String filePath = backupService.performBackup("manual");

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        if (filePath != null) {
            String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            out.print("{\"success\":true,\"time\":\"" + now + "\"}");
        } else {
            out.print("{\"success\":false,\"message\":\"Backup failed\"}");
        }
        out.flush();
    }
}