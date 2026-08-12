package com.university.controller;

import com.university.model.Student;
import com.university.model.User;
import com.university.model.Department;
import com.university.model.Campus;
import com.university.service.StudentService;
import com.university.service.DepartmentService;
import com.university.service.CampusService;
import com.university.service.impl.StudentServiceImpl;
import com.university.service.impl.DepartmentServiceImpl;
import com.university.service.impl.CampusServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@WebServlet("/admin/students/view")
public class ViewStudentServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(ViewStudentServlet.class);

    private StudentService studentService;
    private DepartmentService departmentService;
    private CampusService campusService;

    @Override
    public void init() throws ServletException {
        studentService = new StudentServiceImpl();
        departmentService = new DepartmentServiceImpl();
        campusService = new CampusServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        // 1. Authentication & authorization
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        User user = (User) session.getAttribute("user");
        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        // 2. Get and validate student ID
        String idParam = request.getParameter("id");
        Long studentId;
        try {
            studentId = Long.parseLong(idParam);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid student ID");
            return;
        }

        // 3. Load student
        Optional<Student> studentOpt = studentService.getStudentById(studentId);
        if (studentOpt.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Student not found");
            return;
        }
        Student student = studentOpt.get();

        // 4. Enrich with department and campus names (optional – depends on your JSP)
        if (student.getDepartmentId() != null) {
            departmentService.getDepartmentById(student.getDepartmentId())
                    .ifPresent(dept -> student.setDepartmentName(dept.getName()));
        }
        if (student.getCampusId() != null) {
            campusService.getCampusById(student.getCampusId())
                    .ifPresent(campus -> student.setCampusName(campus.getName()));
        }

        // 5. Forward to JSP
        request.setAttribute("student", student);
        request.getRequestDispatcher("/student/viewStudent.jsp").forward(request, response);
    }
}