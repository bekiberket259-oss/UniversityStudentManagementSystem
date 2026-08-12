package com.university.controller;

import com.university.model.Student;
import com.university.model.User;
import com.university.service.StudentService;
import com.university.service.DepartmentService;
import com.university.service.CampusService;
import com.university.service.impl.StudentServiceImpl;
import com.university.service.impl.DepartmentServiceImpl;
import com.university.service.impl.CampusServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@WebServlet("/profile/myprofile")
public class MyProfileServlet extends HttpServlet {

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
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        User user = (User) session.getAttribute("user");

        // Only students have a profile page (admins can view via admin area)
        if (!"STUDENT".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // Load the student record linked to this user
        Optional<Student> studentOpt = studentService.getStudentByUserId(user.getId());
        if (studentOpt.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Student record not found");
            return;
        }
        Student student = studentOpt.get();

        // Enrich with department/campus names
        if (student.getDepartmentId() != null) {
            departmentService.getDepartmentById(student.getDepartmentId())
                    .ifPresent(dept -> student.setDepartmentName(dept.getName()));
        }
        if (student.getCampusId() != null) {
            campusService.getCampusById(student.getCampusId())
                    .ifPresent(campus -> student.setCampusName(campus.getName()));
        }

        request.setAttribute("student", student);

        // Optionally provide the last password change date
        if (user.getUpdatedAt() != null) {
            String lastChange = user.getUpdatedAt()
                    .format(DateTimeFormatter.ofPattern("dd MMMM yyyy"));
            request.setAttribute("lastPasswordChange", lastChange);
        }

        request.getRequestDispatcher("/profile/myprofile.jsp").forward(request, response);
    }
}
