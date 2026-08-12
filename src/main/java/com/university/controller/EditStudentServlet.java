package com.university.controller;

import com.university.model.Campus;
import com.university.model.Department;
import com.university.model.Student;
import com.university.model.User;
import com.university.service.CampusService;
import com.university.service.DepartmentService;
import com.university.service.StudentService;
import com.university.service.impl.CampusServiceImpl;
import com.university.service.impl.DepartmentServiceImpl;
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
import java.util.Optional;

@WebServlet("/admin/students/edit")
public class EditStudentServlet extends HttpServlet {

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

        // 2. Retrieve student ID from request (untrusted)
        String idParam = request.getParameter("id");
        Long studentId;
        try {
            studentId = Long.parseLong(idParam);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid student ID");
            return;
        }

        // 3. Load the student – if not found, show error
        Optional<Student> studentOpt = studentService.getStudentById(studentId);
        if (studentOpt.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Student not found");
            return;
        }
        Student student = studentOpt.get();

        // 4. Load dropdown data (departments, campuses)
        List<Department> departments = departmentService.getAllDepartments();
        List<Campus> campuses = campusService.getAllCampuses();

        request.setAttribute("student", student);
        request.setAttribute("departments", departments);
        request.setAttribute("campuses", campuses);

        // 5. Generate CSRF token
        String csrfToken = CsrfTokenStore.generateToken(session);
        request.setAttribute("csrfToken", csrfToken);

        // 6. Forward to the edit page
        request.getRequestDispatcher("/student/editStudent.jsp").forward(request, response);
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
            response.sendRedirect(request.getContextPath() + "/admin/students");
            return;
        }
        session.removeAttribute(CsrfTokenStore.CSRF_TOKEN_SESSION_KEY);

        // 3. Extract and validate parameters
        String idParam = request.getParameter("id");
        Long studentId;
        try {
            studentId = Long.parseLong(idParam);
        } catch (NumberFormatException e) {
            FlashMessageUtil.setErrorMessage(session, "Invalid student ID.");
            response.sendRedirect(request.getContextPath() + "/admin/students");
            return;
        }

        // 4. Load the student (again, from DB – not from hidden field)
        Optional<Student> existingOpt = studentService.getStudentById(studentId);
        if (existingOpt.isEmpty()) {
            FlashMessageUtil.setErrorMessage(session, "Student not found.");
            response.sendRedirect(request.getContextPath() + "/admin/students");
            return;
        }
        Student existingStudent = existingOpt.get();

        // 5. Server‑side validation of input fields
        Map<String, String> errors = new HashMap<>();

        String fullName = request.getParameter("fullName");
        String gender = request.getParameter("gender");
        String dobStr = request.getParameter("dob");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String program = request.getParameter("program");
        String deptIdStr = request.getParameter("departmentId");
        String campusIdStr = request.getParameter("campusId");
        String yearStr = request.getParameter("year");
        String status = request.getParameter("status");
        String versionStr = request.getParameter("version");

        // Full name
        if (fullName == null || fullName.isBlank() || fullName.length() < 2 || fullName.length() > 100) {
            errors.put("fullName", "Full name is required (2‑100 characters).");
        }

        // Gender
        if (gender == null || !List.of("Male", "Female", "Other").contains(gender)) {
            errors.put("gender", "Please select a valid gender.");
        }

        // Date of birth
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

        // Email
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            errors.put("email", "A valid email address is required.");
        }

        // Phone (optional)
        // Program
        if (program == null || program.isBlank() || program.length() < 2) {
            errors.put("program", "Program is required.");
        }

        // Department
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

        // Campus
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

        // Academic year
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

        // Status – only allow specific values (business rules could be more complex)
        if (status == null || !List.of("ACTIVE", "INACTIVE", "GRADUATED", "SUSPENDED").contains(status)) {
            errors.put("status", "Please select a valid status.");
        }

        // Version
        int version = 0;
        try {
            if (versionStr != null && !versionStr.isBlank()) {
                version = Integer.parseInt(versionStr);
            }
        } catch (NumberFormatException e) {
            errors.put("version", "Invalid version number.");
        }

        // If validation errors, re‑display the form with errors
        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            // Reload dropdowns and keep the original student object (to retain the reg number etc.)
            request.setAttribute("student", existingStudent);
            request.setAttribute("departments", departmentService.getAllDepartments());
            request.setAttribute("campuses", campusService.getAllCampuses());
            request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
            // Note: submitted values are available as request parameters, the JSP uses param.* or student.*
            request.getRequestDispatcher("/student/editStudent.jsp").forward(request, response);
            return;
        }

        // 6. Build updated student object (immutable ID, registration number untouched)
        Student updated = new Student();
        updated.setId(studentId);
        updated.setRegistrationNumber(existingStudent.getRegistrationNumber()); // unchanged
        updated.setFullName(fullName.trim());
        updated.setGender(gender);
        updated.setDob(dob);
        updated.setEmail(email.trim());
        updated.setPhone(phone != null ? phone.trim() : null);
        updated.setDepartmentId(departmentId);
        updated.setCampusId(campusId);
        updated.setProgram(program.trim());
        updated.setYear(year);
        updated.setStatus(status);
        updated.setVersion(version);           // optimistic locking

        try {
            // 7. Perform update via service (which should use version for optimistic locking)
            studentService.updateStudent(updated);
            FlashMessageUtil.setSuccessMessage(session, "Student updated successfully.");
            response.sendRedirect(request.getContextPath() + "/admin/students");
        } catch (RuntimeException e) {
            // Could be a concurrent modification (version mismatch) or other error
            getServletContext().log("Error updating student", e);
            if (e.getMessage() != null && e.getMessage().contains("Concurrent modification")) {
                request.setAttribute("errorMessage",
                        "This student was modified by another administrator. Please reload and try again.");
            } else {
                request.setAttribute("errorMessage", "An unexpected error occurred.");
            }
            // Reload the original student (as it was before the failed update) for the form
            request.setAttribute("student", existingStudent);
            request.setAttribute("departments", departmentService.getAllDepartments());
            request.setAttribute("campuses", campusService.getAllCampuses());
            request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
            request.getRequestDispatcher("/student/editStudent.jsp").forward(request, response);
        }
    }
}
