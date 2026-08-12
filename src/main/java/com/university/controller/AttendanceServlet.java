package com.university.controller;

import com.university.model.Attendance;
import com.university.model.User;
import com.university.service.AttendanceService;
import com.university.util.PaginationHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

@WebServlet("/attendance/*")
public class AttendanceServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(AttendanceServlet.class);
    private AttendanceService attendanceService;

    @Override
    public void init() {
        attendanceService = (AttendanceService) getServletContext().getAttribute("attendanceService");
        if (attendanceService == null)
            throw new IllegalStateException("AttendanceService not available in ServletContext");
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

    private void preventCaching(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        preventCaching(response);

        String action = request.getPathInfo();
        if (action == null || action.equals("/")) action = "/mark";

        switch (action) {
            case "/mark":
                showMarkAttendanceForm(request, response);
                break;
            case "/report":
                showAttendanceReport(request, response);
                break;
            default:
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
        if (action == null) action = "/mark";

        switch (action) {
            case "/mark":
                markAttendance(request, response);
                break;
            case "/update":
                updateAttendance(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showMarkAttendanceForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAuthorized(request.getSession(false), "INSTRUCTOR", "ADMIN")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        request.getRequestDispatcher("/attendance/markAttendance.jsp").forward(request, response);
    }

    private void showAttendanceReport(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int page = PaginationHelper.getPageParam(request);
        if (page < 1) page = 1;
        int pageSize = 20;
        try {
            var records = attendanceService.getAllAttendance(page, pageSize);
            long total = attendanceService.countAll();
            int totalPages = (int) Math.ceil((double) total / pageSize);
            if (page > totalPages && totalPages > 0) page = totalPages;
            request.setAttribute("attendanceRecords", records);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            request.getRequestDispatcher("/attendance/attendanceReport.jsp").forward(request, response);
        } catch (Exception e) {
            logger.error("Failed to load attendance report", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Could not load attendance data");
        }
    }

    private void markAttendance(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        if (!isAuthorized(request.getSession(false), "INSTRUCTOR", "ADMIN")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String studentIdParam = request.getParameter("studentId");
        String courseOfferingIdParam = request.getParameter("courseOfferingId");
        String dateStr = request.getParameter("date");
        String statusStr = request.getParameter("status");
        String remarks = request.getParameter("remarks");

        if (studentIdParam == null || studentIdParam.isBlank() ||
            courseOfferingIdParam == null || courseOfferingIdParam.isBlank() ||
            dateStr == null || dateStr.isBlank() ||
            statusStr == null || statusStr.isBlank()) {
            request.setAttribute("error", "All fields are required.");
            request.getRequestDispatcher("/attendance/markAttendance.jsp").forward(request, response);
            return;
        }

        Long studentId = null;
        Long courseOfferingId = null;
        LocalDate date = null;
        try {
            studentId = Long.parseLong(studentIdParam.trim());
            courseOfferingId = Long.parseLong(courseOfferingIdParam.trim());
            date = LocalDate.parse(dateStr.trim());
        } catch (NumberFormatException | java.time.format.DateTimeParseException e) {
            request.setAttribute("error", "Invalid numeric/date format.");
            request.getRequestDispatcher("/attendance/markAttendance.jsp").forward(request, response);
            return;
        }

        Attendance.Status status;
        try {
            status = Attendance.Status.valueOf(statusStr.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", "Invalid status. Use PRESENT, ABSENT, or LATE.");
            request.getRequestDispatcher("/attendance/markAttendance.jsp").forward(request, response);
            return;
        }

        Attendance att = new Attendance();
        att.setStudentId(studentId);
        att.setCourseOfferingId(courseOfferingId);
        att.setDate(date);
        att.setStatus(status);
        att.setRemarks(remarks);

        try {
            Long id = attendanceService.markAttendance(att);
            logger.info("Attendance marked by user {}: student={}, courseOffering={}, status={}",
                    ((User) request.getSession().getAttribute("user")).getId(), studentId, courseOfferingId, status);
            // TODO: audit log (mark attendance)
            response.sendRedirect(request.getContextPath() + "/attendance/report");
        } catch (Exception e) {
            logger.error("Error marking attendance", e);
            request.setAttribute("error", "Could not mark attendance: " + e.getMessage());
            request.getRequestDispatcher("/attendance/markAttendance.jsp").forward(request, response);
        }
    }

    private void updateAttendance(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (!isAuthorized(request.getSession(false), "INSTRUCTOR", "ADMIN")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String idParam = request.getParameter("id");
        String statusStr = request.getParameter("status");

        if (idParam == null || idParam.isBlank() || statusStr == null || statusStr.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing required parameters");
            return;
        }

        Long id;
        try {
            id = Long.parseLong(idParam.trim());
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid attendance ID");
            return;
        }

        Attendance.Status status;
        try {
            status = Attendance.Status.valueOf(statusStr.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid status. Use PRESENT, ABSENT, or LATE.");
            return;
        }

        Optional<Attendance> existing = attendanceService.getAttendanceById(id);
        if (existing.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Attendance record not found");
            return;
        }

        Attendance att = existing.get();
        att.setStatus(status);
        att.setRemarks(request.getParameter("remarks"));

        try {
            attendanceService.updateAttendance(att);
            logger.info("Attendance updated: id={}, new status={}", id, status);
            // TODO: audit log (update attendance)
            response.sendRedirect(request.getContextPath() + "/attendance/report");
        } catch (Exception e) {
            logger.error("Error updating attendance", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Update failed: " + e.getMessage());
        }
    }
}