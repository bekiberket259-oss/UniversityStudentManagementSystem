package com.university.controller;

import com.university.model.User;
import com.university.service.*;
import com.university.service.impl.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private StudentService studentService;
    private CourseService courseService;
    private EnrollmentService enrollmentService;

    @Override
    public void init() throws ServletException {
        // Use concrete implementations directly (no ServletContext needed)
        studentService = new StudentServiceImpl();
        courseService = new CourseServiceImpl();
        enrollmentService = new EnrollmentServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        /*HttpSession session = request.getSession(false);
        // 1. Authorisation – only admin can access
        if (session == null || session.getAttribute("user") == null ||
            !"ADMIN".equalsIgnoreCase(((User)session.getAttribute("user")).getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }
*/
        // 2. Gather dashboard data (these are placeholder values;
        //    replace with real service calls when you have the data)
        request.setAttribute("totalStudents", safeCount(studentService));
        request.setAttribute("activeCourses", safeCount(courseService));
        request.setAttribute("totalEnrollments", safeCount(enrollmentService));
        request.setAttribute("pendingApprovals", 0);   // TODO: replace with real query
        request.setAttribute("studentGrowth", 5);       // TODO: replace with real calculation
        request.setAttribute("totalDepartments", 8);    // TODO: replace with real data

        // Placeholder recent activities (fetch from audit logs in production)
        List<Map<String, String>> recentActivities = new ArrayList<>();
        Map<String, String> act = new HashMap<>();
        act.put("actor", "System");
        act.put("action", "Dashboard viewed");
        act.put("module", "Admin");
        act.put("severity", "LOW");
        act.put("relativeTime", "Just now");
        act.put("ipAddress", request.getRemoteAddr());
        recentActivities.add(act);
        request.setAttribute("recentActivities", recentActivities);

        // 3. Forward to the admin dashboard JSP
        request.getRequestDispatcher("/dashboard/admindashboard.jsp").forward(request, response);
    }

    // Null‑safe counter helper
    private long safeCount(StudentService service) {
        try { return service.countAll(); } catch (Exception e) { return 0; }
    }
    private long safeCount(CourseService service) {
        try { return service.countAll(); } catch (Exception e) { return 0; }
    }
    private long safeCount(EnrollmentService service) {
        try { return service.countAll(); } catch (Exception e) { return 0; }
    }
}