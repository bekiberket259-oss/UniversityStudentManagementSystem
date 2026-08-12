package com.university.controller;

import com.university.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    // Mapping from role (uppercase) to dashboard JSP
    private static final Map<String, String> DASHBOARD_PAGES = new HashMap<>();
    static {
        DASHBOARD_PAGES.put("ADMIN", "/dashboard/AdminDashboard.jsp");
        DASHBOARD_PAGES.put("REGISTRAR", "/dashboard/RegistrarDashboard.jsp");
        DASHBOARD_PAGES.put("INSTRUCTOR", "/dashboard/InstructorDashboard.jsp");
        DASHBOARD_PAGES.put("STUDENT", "/dashboard/StudentDashboard.jsp");
    }
    private static final String DEFAULT_DASHBOARD = "/dashboard.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Prevent browser caching of authenticated pages
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");
        String role = user.getRole();                       // could be null
        if (role == null) role = "";
        role = role.toUpperCase();                          // normalise

        String dashboardPage = DASHBOARD_PAGES.getOrDefault(role, DEFAULT_DASHBOARD);

        // Pre‑load dashboard statistics (if service available)
        // DashboardService dashService = ...;  // obtain via ServletContext
        // request.setAttribute("studentCount", dashService.getStudentCount());
        // ... etc.

        request.getRequestDispatcher(dashboardPage).forward(request, response);
    }
}