package com.university.controller;

import com.university.model.Course;
import com.university.model.Department;
import com.university.model.User;
import com.university.service.CourseService;
import com.university.service.DepartmentService;
import com.university.service.impl.CourseServiceImpl;
import com.university.service.impl.DepartmentServiceImpl;
import com.university.util.CsrfTokenStore;
import com.university.util.FlashMessageUtil;
import com.university.exception.DuplicateCourseException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/courses/add")
public class AddCourseServlet extends HttpServlet {

    private CourseService courseService;
    private DepartmentService departmentService;

    @Override
    public void init() throws ServletException {
        courseService = new CourseServiceImpl();
        departmentService = new DepartmentServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // ---------- Authorization ----------
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        User currentUser = (User) session.getAttribute("user");
        if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        // Load list of departments for the dropdown
        List<Department> departments = departmentService.getAllDepartments();
        request.setAttribute("departments", departments);

        // Generate CSRF token and store in session
        String csrfToken = CsrfTokenStore.generateToken(session);
        request.setAttribute("csrfToken", csrfToken);

        // Forward to the form
        request.getRequestDispatcher("/WEB-INF/views/admin/add_course.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // ---------- Authorization ----------
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        User currentUser = (User) session.getAttribute("user");
        if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        // ---------- 1. CSRF validation ----------
        String submittedToken = request.getParameter("csrfToken");
        if (!CsrfTokenStore.isValid(session, submittedToken)) {
            request.setAttribute("errorMessage", "Invalid or expired form submission. Please try again.");
            request.setAttribute("departments", departmentService.getAllDepartments());
            request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
            forwardToForm(request, response);
            return;
        }
        // Consume token
        session.removeAttribute(CsrfTokenStore.CSRF_TOKEN_SESSION_KEY);

        // ---------- 2. Extract parameters ----------
        String courseCode = request.getParameter("courseCode") != null ? request.getParameter("courseCode").trim() : "";
        String courseName = request.getParameter("courseName") != null ? request.getParameter("courseName").trim() : "";
        String deptIdStr = request.getParameter("departmentId");
        String creditsStr = request.getParameter("credits");
        String description = request.getParameter("description") != null ? request.getParameter("description").trim() : "";
        String syllabusUrl = request.getParameter("syllabus") != null ? request.getParameter("syllabus").trim() : "";

        // ---------- 3. Server‑side validation ----------
        Map<String, String> errors = new HashMap<>();
        Long departmentId = null;

        // Course code
        if (courseCode.isEmpty() || !courseCode.matches("^[A-Za-z0-9-]{2,20}$")) {
            errors.put("courseCode", "Course code must be 2‑20 characters (letters, numbers, hyphens).");
        }

        // Course name (title)
        if (courseName.isEmpty() || courseName.length() < 2 || courseName.length() > 100) {
            errors.put("courseName", "Course name is required (2‑100 characters).");
        }

        // Department
        if (deptIdStr == null || deptIdStr.isEmpty()) {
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

        // Credits (BigDecimal, 1-10 in 0.5 increments)
        BigDecimal credits = null;
        if (creditsStr == null || creditsStr.isEmpty()) {
            errors.put("credits", "Credits are required.");
        } else {
            try {
                credits = new BigDecimal(creditsStr);
                double val = credits.doubleValue();
                if (val < 1.0 || val > 10.0 || credits.multiply(BigDecimal.TEN).remainder(BigDecimal.valueOf(5)).compareTo(BigDecimal.ZERO) != 0) {
                    errors.put("credits", "Credits must be between 1 and 10, in increments of 0.5.");
                }
            } catch (NumberFormatException e) {
                errors.put("credits", "Credits must be a valid number.");
            }
        }

        // Syllabus URL (https only, max 500 chars)
        if (!syllabusUrl.isEmpty()) {
            if (syllabusUrl.length() > 500) {
                errors.put("syllabus", "Syllabus URL must be at most 500 characters.");
            } else {
                try {
                    URI uri = new URI(syllabusUrl);
                    if (!"https".equalsIgnoreCase(uri.getScheme())) {
                        errors.put("syllabus", "Only HTTPS URLs are allowed.");
                    }
                } catch (URISyntaxException e) {
                    errors.put("syllabus", "Invalid URL syntax.");
                }
            }
        }

        // Description length
        if (description.length() > 500) {
            errors.put("description", "Description must be at most 500 characters.");
        }

        // If validation fails, re‑display the form with preserved values
        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            preserveFormValues(request, courseCode, courseName, departmentId, creditsStr, description, syllabusUrl);
            request.setAttribute("departments", departmentService.getAllDepartments());
            request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
            forwardToForm(request, response);
            return;
        }

        // ---------- 4. Build Course object ----------
        Course course = new Course();
        course.setCode(courseCode);
        course.setTitle(courseName);
        course.setDepartmentId(departmentId);
        course.setCredits(credits);
        course.setDescription(description.isEmpty() ? null : description);
        course.setSyllabusUrl(syllabusUrl.isEmpty() ? null : syllabusUrl);
        course.setActive(true);    // new courses are active by default
        course.setCapacity(0);     // capacity will be updated later when offering is created

        try {
            courseService.createCourse(course);

            // ---------- 5. Success → POST‑Redirect‑GET ----------
            FlashMessageUtil.setSuccessMessage(session, "Course \"" + courseCode + "\" created successfully.");
            response.sendRedirect(request.getContextPath() + "/admin/courses");
        } catch (DuplicateCourseException e) {
            errors.put("courseCode", "A course with this code already exists.");
            request.setAttribute("errors", errors);
            preserveFormValues(request, courseCode, courseName, departmentId, creditsStr, description, syllabusUrl);
            request.setAttribute("departments", departmentService.getAllDepartments());
            request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
            forwardToForm(request, response);
        } catch (Exception e) {
            getServletContext().log("Error creating course", e);
            request.setAttribute("errorMessage", "An unexpected error occurred. Please try again later.");
            preserveFormValues(request, courseCode, courseName, departmentId, creditsStr, description, syllabusUrl);
            request.setAttribute("departments", departmentService.getAllDepartments());
            request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
            forwardToForm(request, response);
        }
    }

    private void preserveFormValues(HttpServletRequest request, String code, String name,
                                    Long deptId, String credits, String desc, String syllabus) {
        request.setAttribute("courseCode", code);
        request.setAttribute("courseName", name);
        if (deptId != null) {
            request.setAttribute("departmentId", deptId);
        }
        request.setAttribute("credits", credits);
        request.setAttribute("description", desc);
        request.setAttribute("syllabus", syllabus);
    }

    private void forwardToForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/admin/add_course.jsp").forward(request, response);
    }
}