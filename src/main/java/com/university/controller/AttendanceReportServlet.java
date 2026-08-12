package com.university.controller;

import com.university.model.User;
import com.university.model.Attendance;
import com.university.service.AttendanceService;
import com.university.service.CourseService;
import com.university.service.StudentService;
import com.university.util.PaginationHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.*;

@WebServlet("/attendance/report")
public class AttendanceReportServlet extends HttpServlet {

    private AttendanceService attendanceService;
    private StudentService studentService;
    private CourseService courseService;

    @Override
    public void init() {
        attendanceService = (AttendanceService) getServletContext().getAttribute("attendanceService");
        studentService = (StudentService) getServletContext().getAttribute("studentService");
        courseService = (CourseService) getServletContext().getAttribute("courseService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // ---- Authorization: determine what data the user can see ----
        Long filterStudentId = null;
        List<Long> allowedCourseOfferingIds = null;

        String role = currentUser.getRole().toUpperCase();
        switch (role) {
            case "STUDENT":
                // Student can only see their own attendance
                filterStudentId = currentUser.getId(); // or use studentService.findByUserId(currentUser.getId())
                // The student filter will be enforced; no extra course filter needed
                break;
            case "INSTRUCTOR":
                // Instructor can see attendance for courses they teach
                allowedCourseOfferingIds = courseService.getOfferingIdsByInstructor(currentUser.getId());
                if (allowedCourseOfferingIds == null || allowedCourseOfferingIds.isEmpty()) {
                    // no courses assigned -> empty report
                    request.setAttribute("attendanceRecords", Collections.emptyList());
                    request.setAttribute("totalRecords", 0L);
                    request.setAttribute("summary", getEmptySummary());
                    request.setAttribute("courseOfferings", Collections.emptyList());
                    request.getRequestDispatcher("/attendanceReport.jsp").forward(request, response);
                    return;
                }
                break;
            case "ADMIN":
            case "REGISTRAR":
                // Admin/Registrar can see everything – no pre‑filtering needed
                break;
            default:
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
        }

        // ---- Read filter parameters ----
        String studentIdParam = request.getParameter("studentId");
        String courseOfferingIdParam = request.getParameter("courseOfferingId");
        String startDateStr = request.getParameter("startDate");
        String endDateStr = request.getParameter("endDate");
        String statusParam = request.getParameter("status");
        int page = PaginationHelper.getPageParam(request);
        if (page < 1) page = 1;
        int pageSize = 25;   // configurable

        // Override student filter if user is student (ignore incoming param)
        if ("STUDENT".equals(role)) {
            studentIdParam = String.valueOf(filterStudentId);
        }

        Long studentId = parseLong(studentIdParam);
        Long courseOfferingId = parseLong(courseOfferingIdParam);
        LocalDate startDate = parseDate(startDateStr);
        LocalDate endDate = parseDate(endDateStr);
        Attendance.Status status = parseStatus(statusParam);

        // If instructor, restrict to only their course offerings
        if ("INSTRUCTOR".equals(role)) {
            if (courseOfferingId != null && !allowedCourseOfferingIds.contains(courseOfferingId)) {
                // instructor trying to access a course they don't teach → deny
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        }

        // ---- Fetch data from service ----
        List<Map<String, Object>> records;
        long totalRecords;
        Map<String, Object> summary;

        // Check if export requested
        if ("csv".equals(request.getParameter("export"))) {
            // Export ALL matching records (no pagination)
            records = attendanceService.getAttendanceReportData(studentId, courseOfferingId, startDate, endDate, status,
                    allowedCourseOfferingIds, 1, Integer.MAX_VALUE);
            exportCsv(response, records);
            return;
        }

        records = attendanceService.getAttendanceReportData(studentId, courseOfferingId, startDate, endDate, status,
                allowedCourseOfferingIds, page, pageSize);
        totalRecords = attendanceService.countAttendanceReportData(studentId, courseOfferingId, startDate, endDate, status,
                allowedCourseOfferingIds);
        summary = attendanceService.getAttendanceSummary(studentId, courseOfferingId, startDate, endDate, status,
                allowedCourseOfferingIds);

        // ---- Prepare data for dropdowns ----
        List<Map<String, Object>> students = Collections.emptyList();
        if ("ADMIN".equals(role) || "REGISTRAR".equals(role)) {
            // Load only students that are relevant? For simplicity, load all (in production, use pagination/search)
            students = studentService.getAllStudentsForDropdown();
        }

        List<Map<String, Object>> courseOfferings;
        if ("INSTRUCTOR".equals(role)) {
            courseOfferings = courseService.getOfferingsByIds(allowedCourseOfferingIds);
        } else {
            courseOfferings = courseService.getAllActiveOfferings();
        }

        int totalPages = (int) Math.ceil((double) totalRecords / pageSize);

        request.setAttribute("attendanceRecords", records);
        request.setAttribute("totalRecords", totalRecords);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("summary", summary);
        request.setAttribute("students", students);
        request.setAttribute("courseOfferings", courseOfferings);

        request.getRequestDispatcher("/attendanceReport.jsp").forward(request, response);
    }

    // ---------- Helper methods ----------
    private Long parseLong(String val) {
        try { return Long.parseLong(val.trim()); } catch (Exception e) { return null; }
    }

    private LocalDate parseDate(String val) {
        try { return LocalDate.parse(val); } catch (Exception e) { return null; }
    }

    private Attendance.Status parseStatus(String val) {
        if (val == null || val.isBlank()) return null;
        try { return Attendance.Status.valueOf(val.toUpperCase()); }
        catch (IllegalArgumentException e) { return null; }
    }

    private Map<String, Object> getEmptySummary() {
        Map<String, Object> summary = new HashMap<>();
        summary.put("presentPercent", 0);
        summary.put("absentPercent", 0);
        summary.put("latePercent", 0);
        summary.put("presentCount", 0);
        summary.put("absentCount", 0);
        summary.put("lateCount", 0);
        summary.put("totalCount", 0);
        return summary;
    }

    private void exportCsv(HttpServletResponse response, List<Map<String, Object>> records) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"attendance_report.csv\"");
        PrintWriter writer = response.getWriter();
        writer.println("Date,Student,Registration Number,Course Code,Course Title,Status,Remarks");
        for (Map<String, Object> rec : records) {
            writer.printf("%s,%s,%s,%s,%s,%s,%s\n",
                    rec.get("date"),
                    escapeCsv(rec.get("studentName")),
                    escapeCsv(rec.get("registrationNumber")),
                    escapeCsv(rec.get("courseCode")),
                    escapeCsv(rec.get("courseTitle")),
                    rec.get("status"),
                    escapeCsv(rec.get("remarks")));
        }
        writer.flush();
    }

    private String escapeCsv(Object value) {
        if (value == null) return "";
        String str = value.toString();
        if (str.contains(",") || str.contains("\"")) {
            return "\"" + str.replace("\"", "\"\"") + "\"";
        }
        return str;
    }
}