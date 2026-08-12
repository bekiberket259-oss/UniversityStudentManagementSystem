package com.university.controller;

import com.university.model.User;
import com.university.service.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/api/admin/dashboard/status")
public class AdminDashboardApiServlet extends HttpServlet {

    private StudentService studentService;
    private EnrollmentService enrollmentService;
    private CourseService courseService;

    @Override
    public void init() {
        studentService  = (StudentService)  getServletContext().getAttribute("studentService");
        enrollmentService = (EnrollmentService) getServletContext().getAttribute("enrollmentService");
        courseService   = (CourseService)   getServletContext().getAttribute("courseService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        long totalStudents   = safeCount(studentService);
        long activeCourses   = safeCount(courseService);
        long totalEnrollments = safeCount(enrollmentService);
        long pendingApprovals = 0;   // TODO: replace with real query
        long studentGrowth    = 5;   // TODO: replace with real calculation
        long dbStatus         = 1;   // 1 = UP, 0 = DOWN (from monitoring)
        long cacheStatus      = 1;
        long rmiStatus        = 1;

        String json = "{"
                + "\"totalStudents\":" + totalStudents + ","
                + "\"activeCourses\":" + activeCourses + ","
                + "\"totalEnrollments\":" + totalEnrollments + ","
                + "\"pendingApprovals\":" + pendingApprovals + ","
                + "\"studentGrowth\":" + studentGrowth + ","
                + "\"dbStatus\":" + dbStatus + ","
                + "\"cacheStatus\":" + cacheStatus + ","
                + "\"rmiStatus\":" + rmiStatus
                + "}";

        PrintWriter out = response.getWriter();
        out.print(json);
        out.flush();
    }

    // ---- Null‑safe counter helpers ----
    private long safeCount(StudentService service) {
        if (service == null) return 0;
        try { return service.countAll(); }
        catch (Exception e) { getServletContext().log("AdminDashboardApi: StudentService.countAll failed", e); return 0; }
    }

    private long safeCount(CourseService service) {
        if (service == null) return 0;
        try { return service.countAll(); }
        catch (Exception e) { getServletContext().log("AdminDashboardApi: CourseService.countAll failed", e); return 0; }
    }

    private long safeCount(EnrollmentService service) {
        if (service == null) return 0;
        try { return service.countAll(); }
        catch (Exception e) { getServletContext().log("AdminDashboardApi: EnrollmentService.countAll failed", e); return 0; }
    }
}