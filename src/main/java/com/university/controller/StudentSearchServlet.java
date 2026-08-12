package com.university.controller;

import com.university.model.Student;
import com.university.service.StudentService;
import com.university.service.impl.StudentServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/student/search")
public class StudentSearchServlet extends HttpServlet {

    private StudentService studentService;

    @Override
    public void init() throws ServletException {
        // You must implement StudentServiceImpl or use your existing student service
        studentService = new StudentServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Simple authorization: must be logged in
        if (request.getSession(false) == null ||
            request.getSession(false).getAttribute("user") == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String query = request.getParameter("q");
        if (query == null || query.trim().length() < 2) {
            response.setContentType("application/json");
            response.getWriter().write("[]");
            return;
        }

        // Fetch up to 15 matching students
        List<Student> students = studentService.searchStudents(query.trim(), 15);

        // Build JSON array: [{"id":..., "fullName":..., "studentId":...}, ...]
        StringBuilder json = new StringBuilder("[");
        boolean first = true;
        for (Student s : students) {
            if (!first) json.append(",");
            json.append("{\"id\":").append(s.getId())
                .append(",\"fullName\":\"").append(escapeJson(s.getFullName()))
                .append("\",\"studentId\":\"").append(escapeJson(s.getStudentId())).append("\"}");
            first = false;
        }
        json.append("]");

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json.toString());
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
    }
}
