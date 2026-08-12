package com.university.controller;

import com.university.dto.EnrollmentHistoryDTO;
import com.university.model.User;
import com.university.model.Student;
import com.university.service.EnrollmentService;
import com.university.service.StudentService;
import com.university.service.impl.EnrollmentServiceImpl;
import com.university.service.impl.StudentServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;  

@WebServlet("/student/enrollment-history")
public class EnrollmentHistoryServlet extends HttpServlet {

    private EnrollmentService enrollmentService;
    private StudentService studentService;

    @Override
    public void init() throws ServletException {
        enrollmentService = new EnrollmentServiceImpl();
        studentService = new StudentServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Authentication & authorization
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        User user = (User) session.getAttribute("user");
        if (!"STUDENT".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        // 2. Get the student’s internal ID
        Optional<Student> studentOpt = studentService.getStudentByUserId(user.getId());
        if (studentOpt.isEmpty()) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Student record not found");
            return;
        }
        Long studentId = studentOpt.get().getId();

        // 3. Parse request parameters
        int page = 1;
        int pageSize = 20;
        try {
            String pageParam = request.getParameter("page");
            if (pageParam != null) {
                page = Integer.parseInt(pageParam);
                if (page < 1) page = 1;
            }
        } catch (NumberFormatException ignored) {}

        String search = request.getParameter("search");
        String status = request.getParameter("status");
        String sort = request.getParameter("sort");
        if (sort == null || sort.isBlank()) {
            sort = "enrollmentDate";
        }

        // 4. Fetch data via service
        Map<String, Object> result = enrollmentService.getEnrollmentHistory(
                studentId, page, pageSize, search, status, sort);

        @SuppressWarnings("unchecked")
        List<EnrollmentHistoryDTO> enrollments = (List<EnrollmentHistoryDTO>) result.get("list");
        long totalItems = (long) result.get("total");
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);

        // 5. Set attributes for JSP
        request.setAttribute("enrollments", enrollments);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalItems", totalItems);

        // Forward to the JSP
        request.getRequestDispatcher("/student/enrollmentHistory.jsp").forward(request, response);
    }
}