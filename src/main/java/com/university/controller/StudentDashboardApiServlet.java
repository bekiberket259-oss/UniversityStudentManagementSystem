package com.university.controller;

import com.university.model.User;
import com.university.service.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/api/student/dashboard/status")
public class StudentDashboardApiServlet extends HttpServlet {

    private StudentService studentService;
    private EnrollmentService enrollmentService;
    private AttendanceService attendanceService;

    @Override
    public void init() {
        studentService    = (StudentService)    getServletContext().getAttribute("studentService");
        enrollmentService = (EnrollmentService) getServletContext().getAttribute("enrollmentService");
        attendanceService = (AttendanceService) getServletContext().getAttribute("attendanceService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null || !"STUDENT".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        double gpa = 3.5;          // TODO: retrieve from logged-in student's record
        long enrolledCourses = safeCount(enrollmentService);
        double attendanceRate = 90.0; // placeholder

        String json = "{"
                + "\"gpa\":" + gpa + ","
                + "\"enrolledCourses\":" + enrolledCourses + ","
                + "\"attendanceRate\":" + attendanceRate
                + "}";

        PrintWriter out = response.getWriter();
        out.print(json);
        out.flush();
    }

    private long safeCount(EnrollmentService service) {
        if (service == null) return 0;
        try { return service.countAll(); }
        catch (Exception e) { getServletContext().log("StudentDashboardApi: EnrollmentService.countAll failed", e); return 0; }
    }
}