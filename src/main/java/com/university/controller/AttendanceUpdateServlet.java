package com.university.controller;

import com.university.model.User;
import com.university.model.Attendance;
import com.university.service.AttendanceService;
import com.university.service.AuditService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Objects;

@WebServlet("/attendance/update")
public class AttendanceUpdateServlet extends HttpServlet {

    private AttendanceService attendanceService;
    private AuditService auditService;

    @Override
    public void init() {
        attendanceService = (AttendanceService) getServletContext().getAttribute("attendanceService");
        auditService = (AuditService) getServletContext().getAttribute("auditService");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;
        if (currentUser == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        // ---- CSRF protection ----
        String sessionToken = (String) session.getAttribute("csrfToken");
        String requestToken = request.getHeader("X-CSRF-TOKEN");
        if (requestToken == null) {
            requestToken = request.getParameter("_csrf");
        }
        if (sessionToken == null || !Objects.equals(sessionToken, requestToken)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
            return;
        }

        // ---- Input validation ----
        String idStr = request.getParameter("id");
        String statusStr = request.getParameter("status");
        String remarks = request.getParameter("remarks");

        if (idStr == null || statusStr == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing parameters");
            return;
        }

        Long attendanceId;
        try {
            attendanceId = Long.parseLong(idStr);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid attendance ID");
            return;
        }

        Attendance.Status newStatus;
        try {
            newStatus = Attendance.Status.valueOf(statusStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid status");
            return;
        }

        // ---- Authorization – verify the user is allowed to update this record ----
        Attendance existing = attendanceService.getAttendanceById(attendanceId).orElse(null);
        if (existing == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        boolean authorized = false;
        String role = currentUser.getRole().toUpperCase();
        if ("ADMIN".equals(role) || "REGISTRAR".equals(role)) {
            authorized = true;
        } else if ("INSTRUCTOR".equals(role)) {
            // Check if this instructor is assigned to the course offering of this attendance record
            authorized = attendanceService.isInstructorOfOffering(currentUser.getId(), existing.getCourseOfferingId());
        }

        if (!authorized) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "You are not authorized to modify this record");
            return;
        }

        // ---- Update with optimistic locking (the service should handle version check) ----
        existing.setStatus(newStatus);
        existing.setRemarks(remarks);
        try {
            boolean updated = attendanceService.updateAttendance(existing); // should check version column
            if (!updated) {
                response.sendError(HttpServletResponse.SC_CONFLICT, "Record was modified by another user. Please refresh.");
                return;
            }
        } catch (Exception e) {
            getServletContext().log("Error updating attendance", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Update failed");
            return;
        }

        // ---- Audit logging ----
        if (auditService != null) {
            auditService.logAction(currentUser.getId(), "UPDATE_ATTENDANCE", "attendance", attendanceId,
                    "status:" + existing.getStatus() + ", remarks:" + existing.getRemarks(),
                    "status:" + newStatus + ", remarks:" + remarks,
                    request.getRemoteAddr());
        }

        response.setStatus(HttpServletResponse.SC_OK);
    }
}