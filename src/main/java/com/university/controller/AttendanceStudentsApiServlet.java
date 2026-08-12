package com.university.controller;

import com.university.model.User;
import com.university.service.EnrollmentService;
import com.university.service.CourseService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

@WebServlet("/api/attendance/students")
public class AttendanceStudentsApiServlet extends HttpServlet {

    private EnrollmentService enrollmentService;
    private CourseService courseService;

    @Override
    public void init() {
        enrollmentService = (EnrollmentService) getServletContext().getAttribute("enrollmentService");
        courseService = (CourseService) getServletContext().getAttribute("courseService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;
        if (currentUser == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String offeringIdStr = request.getParameter("courseOfferingId");
        String dateStr = request.getParameter("date");   // optional – if we want existing attendance

        if (offeringIdStr == null || offeringIdStr.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing courseOfferingId");
            return;
        }

        Long courseOfferingId;
        try {
            courseOfferingId = Long.parseLong(offeringIdStr);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid courseOfferingId");
            return;
        }

        // Authorization: only instructor of this offering, or admin
        String role = currentUser.getRole().toUpperCase();
        if (!"ADMIN".equals(role)) {
            // check if instructor is assigned
            boolean authorized = false;
            try {
                authorized = courseService.getOfferingIdsByInstructor(currentUser.getId())
                                       .contains(courseOfferingId);
            } catch (Exception ignored) {}
            if (!authorized) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Not your course");
                return;
            }
        }

        // Fetch students (with optional existing attendance for the date)
        List<Map<String, Object>> students = enrollmentService.getEnrolledStudentsForOffering(courseOfferingId, dateStr);

        // Write JSON
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        out.print(toJson(students));
        out.flush();
    }

    private String toJson(List<Map<String, Object>> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            Map<String, Object> m = list.get(i);
            sb.append("{");
            sb.append("\"studentId\":").append(m.get("studentId")).append(",");
            sb.append("\"fullName\":\"").append(escapeJson((String) m.get("fullName"))).append("\",");
            sb.append("\"registrationNumber\":\"").append(escapeJson((String) m.get("registrationNumber"))).append("\",");
            sb.append("\"currentStatus\":\"").append(escapeJson((String) m.getOrDefault("currentStatus", ""))).append("\",");
            sb.append("\"remarks\":\"").append(escapeJson((String) m.getOrDefault("remarks", ""))).append("\"");
            sb.append("}");
            if (i < list.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}