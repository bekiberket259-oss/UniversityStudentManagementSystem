package com.university.controller;

import com.university.model.Attendance;
import com.university.model.User;
import com.university.service.AttendanceService;
import com.university.service.CourseService;
import com.university.service.EnrollmentService;
import com.university.service.AuditService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

@WebServlet("/attendance/mark")
public class AttendanceMarkServlet extends HttpServlet {

    private AttendanceService attendanceService;
    private CourseService courseService;
    private EnrollmentService enrollmentService;
    private AuditService auditService;

    @Override
    public void init() {
        attendanceService = (AttendanceService) getServletContext().getAttribute("attendanceService");
        courseService = (CourseService) getServletContext().getAttribute("courseService");
        enrollmentService = (EnrollmentService) getServletContext().getAttribute("enrollmentService");
        auditService = (AuditService) getServletContext().getAttribute("auditService");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        HttpSession session = request.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;
        if (currentUser == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        // CSRF
        String sessionToken = (String) session.getAttribute("csrfToken");
        String requestToken = request.getParameter("_csrf");
        if (sessionToken == null || !sessionToken.equals(requestToken)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
            return;
        }

        // Only INSTRUCTOR or ADMIN
        String role = currentUser.getRole().toUpperCase();
        if (!"ADMIN".equals(role) && !"INSTRUCTOR".equals(role)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // Read parameters
        String offeringIdStr = request.getParameter("courseOfferingId");
        String dateStr = request.getParameter("date");

        if (offeringIdStr == null || dateStr == null) {
            redirectWithMessage(request, response, "errorMessage", "Missing course offering or date.");
            return;
        }

        Long courseOfferingId;
        LocalDate date;
        try {
            courseOfferingId = Long.parseLong(offeringIdStr);
            date = LocalDate.parse(dateStr);
        } catch (Exception e) {
            redirectWithMessage(request, response, "errorMessage", "Invalid course offering or date.");
            return;
        }

        // Date must not be in the future
        if (date.isAfter(LocalDate.now())) {
            redirectWithMessage(request, response, "errorMessage", "Cannot mark attendance for a future date.");
            return;
        }

        // Instructor must be assigned to this offering (unless admin)
        if (!"ADMIN".equals(role)) {
            boolean authorized = false;
            try {
                authorized = courseService.getOfferingIdsByInstructor(currentUser.getId())
                                          .contains(courseOfferingId);
            } catch (Exception ignored) {}
            if (!authorized) {
                redirectWithMessage(request, response, "errorMessage", "You are not assigned to this course.");
                return;
            }
        }

        // Get valid enrolled student IDs
        List<Long> validStudentIds = enrollmentService.getEnrolledStudentIds(courseOfferingId);
        if (validStudentIds == null) validStudentIds = Collections.emptyList();

        // Build list of Attendance records from submitted parameters
        List<Attendance> records = new ArrayList<>();
        Enumeration<String> paramNames = request.getParameterNames();
        while (paramNames.hasMoreElements()) {
            String param = paramNames.nextElement();
            if (param.startsWith("status_")) {
                String studentIdStr = param.substring("status_".length());
                Long studentId;
                try {
                    studentId = Long.parseLong(studentIdStr);
                } catch (NumberFormatException e) {
                    continue;   // ignore invalid
                }

                // Validate student belongs to offering
                if (!validStudentIds.contains(studentId)) {
                    redirectWithMessage(request, response, "errorMessage", "Invalid student: " + studentIdStr);
                    return;
                }

                String statusStr = request.getParameter(param);
                Attendance.Status status;
                try {
                    status = Attendance.Status.valueOf(statusStr.toUpperCase());
                } catch (IllegalArgumentException e) {
                    redirectWithMessage(request, response, "errorMessage", "Invalid status: " + statusStr);
                    return;
                }

                String remarks = request.getParameter("remarks_" + studentIdStr);
                if (remarks == null) remarks = "";

                Attendance att = new Attendance();
                att.setStudentId(studentId);
                att.setCourseOfferingId(courseOfferingId);
                att.setDate(date);
                att.setStatus(status);
                att.setRemarks(remarks);
                records.add(att);
            }
        }

        if (records.isEmpty()) {
            redirectWithMessage(request, response, "errorMessage", "No attendance records to save.");
            return;
        }

        // Save all records in a transaction
        try {
            attendanceService.saveAttendanceBatch(records);
        } catch (Exception e) {
            getServletContext().log("Error saving attendance batch", e);
            redirectWithMessage(request, response, "errorMessage", "An error occurred while saving attendance. Please try again.");
            return;
        }

        // Audit log
        if (auditService != null) {
            auditService.logAction(currentUser.getId(), "MARK_ATTENDANCE", "attendance", null,
                    "courseOfferingId=" + courseOfferingId + " date=" + date + " count=" + records.size(),
                    null, request.getRemoteAddr());
        }

        redirectWithMessage(request, response, "successMessage", "Attendance saved successfully for " + records.size() + " students.");
    }

    private void redirectWithMessage(HttpServletRequest request, HttpServletResponse response,
                                     String msgType, String message) throws IOException {
        request.getSession().setAttribute(msgType, message);
        response.sendRedirect(request.getContextPath() + "/attendance/mark");
    }
}