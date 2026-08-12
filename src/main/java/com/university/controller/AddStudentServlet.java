package com.university.controller;

import com.university.model.Department;
import com.university.model.Campus;
import com.university.model.Student;
import com.university.model.User;
import com.university.service.DepartmentService;
import com.university.service.CampusService;
import com.university.service.StudentService;
import com.university.service.impl.DepartmentServiceImpl;
import com.university.service.impl.CampusServiceImpl;
import com.university.service.impl.StudentServiceImpl;
import com.university.util.CsrfTokenStore;
import com.university.util.FlashMessageUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/students/add")
public class AddStudentServlet extends HttpServlet {

    private DepartmentService departmentService;
    private CampusService campusService;
    private StudentService studentService;

    @Override
    public void init() throws ServletException {
        departmentService = new DepartmentServiceImpl();
        campusService = new CampusServiceImpl();          // see below
        studentService = new StudentServiceImpl();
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

        // 2. Load departments and campuses
        List<Department> departments = departmentService.getAllDepartments();
        List<Campus> campuses = campusService.getAllCampuses();

        request.setAttribute("departments", departments);
        request.setAttribute("campuses", campuses);

        // 3. CSRF token
        String csrfToken = CsrfTokenStore.generateToken(session);
        request.setAttribute("csrfToken", csrfToken);

        request.getRequestDispatcher("/student/addStudent.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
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

        // 2. CSRF validation
        String token = request.getParameter("_csrf");
        if (!CsrfTokenStore.isValid(session, token)) {
            FlashMessageUtil.setErrorMessage(session, "Invalid or expired form submission.");
            response.sendRedirect(request.getContextPath() + "/admin/students/add");
            return;
        }
        session.removeAttribute(CsrfTokenStore.CSRF_TOKEN_SESSION_KEY);

        // 3. Extract parameters
        String regNumber = request.getParameter("registrationNumber");
        String fullName = request.getParameter("fullName");
        String gender = request.getParameter("gender");
        String dobStr = request.getParameter("dob");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String deptIdStr = request.getParameter("departmentId");
        String campusIdStr = request.getParameter("campusId");
        String program = request.getParameter("program");
        String yearStr = request.getParameter("year");

        // 4. Server‑side validation
        Map<String, String> errors = new HashMap<>();

        if (regNumber == null || regNumber.isBlank() || regNumber.length() < 3 || regNumber.length() > 20) {
            errors.put("registrationNumber", "Registration number is required (3‑20 characters).");
        }
        if (fullName == null || fullName.isBlank() || fullName.length() < 2 || fullName.length() > 100) {
            errors.put("fullName", "Full name is required (2‑100 characters).");
        }
        if (gender == null || !List.of("Male", "Female", "Other").contains(gender)) {
            errors.put("gender", "Please select a valid gender.");
        }
        LocalDate dob = null;
        if (dobStr == null || dobStr.isBlank()) {
            errors.put("dob", "Date of birth is required.");
        } else {
            try {
                dob = LocalDate.parse(dobStr);
            } catch (Exception e) {
                errors.put("dob", "Invalid date format.");
            }
        }
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            errors.put("email", "A valid email address is required.");
        }
        // phone optional
        Long departmentId = null;
        if (deptIdStr == null || deptIdStr.isBlank()) {
            errors.put("departmentId", "Please select a department.");
        } else {
            try {
                departmentId = Long.parseLong(deptIdStr);
                if (!departmentService.existsById(departmentId)) {
                    errors.put("departmentId", "Selected department does not exist.");
                }
            } catch (NumberFormatException e) {
                errors.put("departmentId", "Invalid department ID.");
            }
        }
        Long campusId = null;
        if (campusIdStr == null || campusIdStr.isBlank()) {
            errors.put("campusId", "Please select a campus.");
        } else {
            try {
                campusId = Long.parseLong(campusIdStr);
                if (!campusService.existsById(campusId)) {
                    errors.put("campusId", "Selected campus does not exist.");
                }
            } catch (NumberFormatException e) {
                errors.put("campusId", "Invalid campus ID.");
            }
        }
        if (program == null || program.isBlank() || program.length() < 2) {
            errors.put("program", "Program is required.");
        }
        int year = 0;
        if (yearStr == null || yearStr.isBlank()) {
            errors.put("year", "Academic year is required.");
        } else {
            try {
                year = Integer.parseInt(yearStr);
                if (year < 1 || year > 6) {
                    errors.put("year", "Year must be between 1 and 6.");
                }
            } catch (NumberFormatException e) {
                errors.put("year", "Invalid year.");
            }
        }

        // If errors, reload departments/campuses and forward with errors
        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            request.setAttribute("departments", departmentService.getAllDepartments());
            request.setAttribute("campuses", campusService.getAllCampuses());
            request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
            request.getRequestDispatcher("/student/addStudent.jsp").forward(request, response);
            return;
        }

        // 5. Build Student object
        Student student = new Student();
        student.setRegistrationNumber(regNumber.trim());
        student.setFullName(fullName.trim());
        student.setGender(gender);
        student.setDob(dob);
        student.setEmail(email.trim());
        student.setPhone(phone != null ? phone.trim() : null);
        student.setDepartmentId(departmentId);
        student.setCampusId(campusId);
        student.setProgram(program.trim());
        student.setYear(year);
        student.setStatus("ACTIVE");   // default status

        // 6. Call service to create student
        try {
            Long studentId = studentService.createStudent(student);
            FlashMessageUtil.setSuccessMessage(session, "Student created successfully with ID " + studentId);
            response.sendRedirect(request.getContextPath() + "/admin/students");
        } catch (IllegalArgumentException e) {
            // likely duplicate registration number or validation failure from service
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("departments", departmentService.getAllDepartments());
            request.setAttribute("campuses", campusService.getAllCampuses());
            request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
            request.getRequestDispatcher("/student/addStudent.jsp").forward(request, response);
        } catch (Exception e) {
            getServletContext().log("Error creating student", e);
            request.setAttribute("errorMessage", "An unexpected error occurred. Please try again.");
            request.setAttribute("departments", departmentService.getAllDepartments());
            request.setAttribute("campuses", campusService.getAllCampuses());
            request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
            request.getRequestDispatcher("/student/addStudent.jsp").forward(request, response);
        }
    }
}