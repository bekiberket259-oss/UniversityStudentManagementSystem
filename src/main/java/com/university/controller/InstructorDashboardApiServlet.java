package com.university.controller;

import com.university.model.User;
import com.university.service.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/api/instructor/dashboard/status")
public class InstructorDashboardApiServlet extends HttpServlet {

    private CourseService courseService;
    private GradeService gradeService;
    private AttendanceService attendanceService;

    @Override
    public void init() {
        courseService     = (CourseService)     getServletContext().getAttribute("courseService");
        gradeService      = (GradeService)      getServletContext().getAttribute("gradeService");
        attendanceService = (AttendanceService) getServletContext().getAttribute("attendanceService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null || !"INSTRUCTOR".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        long myCourses      = safeCount(courseService);
        long totalStudents  = 0;   // TODO: count students in instructor's courses
        long pendingGrades  = 0;   // TODO: replace with real query
        double attendanceRate = 85.0; // placeholder

        String json = "{"
                + "\"myCourses\":" + myCourses + ","
                + "\"totalStudents\":" + totalStudents + ","
                + "\"pendingGrades\":" + pendingGrades + ","
                + "\"attendanceRate\":" + attendanceRate
                + "}";

        PrintWriter out = response.getWriter();
        out.print(json);
        out.flush();
    }

    private long safeCount(CourseService service) {
        if (service == null) return 0;
        try { return service.countAll(); }
        catch (Exception e) { getServletContext().log("InstructorDashboardApi: CourseService.countAll failed", e); return 0; }
    }
}