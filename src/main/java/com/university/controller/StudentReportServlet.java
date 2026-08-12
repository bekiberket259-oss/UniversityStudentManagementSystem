package com.university.controller;

import com.university.dto.EnrollmentHistoryDTO;
import com.university.dto.GradeReportDTO;
import com.university.model.Student;
import com.university.model.User;
import com.university.service.CourseOfferingService;
import com.university.service.EnrollmentService;
import com.university.service.StudentService;
import com.university.service.impl.CourseOfferingServiceImpl;
import com.university.service.impl.EnrollmentServiceImpl;
import com.university.service.impl.StudentServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.Year;
import java.util.*;

@WebServlet("/admin/student-report")
public class StudentReportServlet extends HttpServlet {

    private StudentService studentService;
    private EnrollmentService enrollmentService;
    private CourseOfferingService courseOfferingService;

    @Override
    public void init() throws ServletException {
        studentService = new StudentServiceImpl();
        enrollmentService = new EnrollmentServiceImpl();
        courseOfferingService = new CourseOfferingServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        // 1. Authentication
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        User user = (User) session.getAttribute("user");

        // 2. Authorization – only admin, registrar, or instructor
        if (!"ADMIN".equalsIgnoreCase(user.getRole()) &&
            !"REGISTRAR".equalsIgnoreCase(user.getRole()) &&
            !"INSTRUCTOR".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        // 3. Load student list for the dropdown
        List<Student> allStudents = studentService.getAllStudents(1, Integer.MAX_VALUE);
        request.setAttribute("students", allStudents);

        // 4. Handle studentId parameter
        String studentIdParam = request.getParameter("studentId");
        if (studentIdParam != null && !studentIdParam.isBlank()) {
            Long studentId;
            try {
                studentId = Long.parseLong(studentIdParam.trim());
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid student ID");
                return;
            }

            // 5. Load the student and verify authorization
            Optional<Student> studentOpt = studentService.getStudentById(studentId);
            if (studentOpt.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Student not found");
                return;
            }
            Student selectedStudent = studentOpt.get();
            // Basic IDOR protection: instructor can only see students in their own offerings
            if ("INSTRUCTOR".equalsIgnoreCase(user.getRole())) {
                // Check if the instructor has any offering with this student enrolled
                // This is a simplified check; you may use a more efficient query
                boolean hasAccess = enrollmentService.findByStudentId(studentId).stream()
                        .flatMap(e -> courseOfferingService.getOfferingsByInstructor(user.getId()).stream()
                                .filter(o -> o.getId().equals(e.getCourseOfferingId())))
                        .findAny().isPresent();
                if (!hasAccess) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "You are not authorized to view this student's report");
                    return;
                }
            }

            request.setAttribute("selectedStudent", selectedStudent);

            // 6. Pagination for enrollment history
            int page = 1;
            int pageSize = 10;
            try {
                String pageParam = request.getParameter("page");
                if (pageParam != null) {
                    page = Integer.parseInt(pageParam);
                    if (page < 1) page = 1;
                }
            } catch (NumberFormatException ignored) {}

            // 7. Load enrollment history
            Map<String, Object> historyResult = enrollmentService.getEnrollmentHistory(
                    studentId, page, pageSize, null, null, "enrollmentDate");
            @SuppressWarnings("unchecked")
            List<EnrollmentHistoryDTO> historyList = (List<EnrollmentHistoryDTO>) historyResult.get("list");
            long totalItems = (long) historyResult.get("total");
            int totalPages = (int) Math.ceil((double) totalItems / pageSize);

            request.setAttribute("enrollmentHistory", historyList);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);

            // 8. Load cumulative GPA and completed credits from the grade report
            GradeReportDTO gradeReport = enrollmentService.getGradeReport(studentId);
            request.setAttribute("cumulativeGpa", gradeReport.getCumulativeGpa());
            request.setAttribute("completedCredits", gradeReport.getCompletedCredits());
        }

        // 9. Set current year for the footer
        request.setAttribute("currentYear", Year.now().getValue());

        // 10. Prevent caching of sensitive data
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, private");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        request.getRequestDispatcher("/student/studentreport.jsp").forward(request, response);
    }
}