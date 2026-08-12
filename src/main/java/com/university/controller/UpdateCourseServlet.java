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
import java.util.Map;
import java.util.Optional;

@WebServlet("/admin/courses/update")
public class UpdateCourseServlet extends HttpServlet {

    private CourseService courseService;
    private DepartmentService departmentService;

    @Override
    public void init() throws ServletException {
        courseService = new CourseServiceImpl();
        departmentService = new DepartmentServiceImpl();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // 1. Authentication & Authorization
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        User currentUser = (User) session.getAttribute("user");
        if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        // 2. CSRF validation
        String submittedToken = request.getParameter("_csrf");
        if (!CsrfTokenStore.isValid(session, submittedToken)) {
            request.setAttribute("error", "Invalid or expired form submission.");
            forwardToEditForm(request, response);
            return;
        }
        // Consume token
        session.removeAttribute(CsrfTokenStore.CSRF_TOKEN_SESSION_KEY);

        // 3. Extract parameters
        String courseIdParam = request.getParameter("courseId");
        String code = request.getParameter("code") != null ? request.getParameter("code").trim() : "";
        String title = request.getParameter("title") != null ? request.getParameter("title").trim() : "";
        String deptIdStr = request.getParameter("departmentId");
        String creditsStr = request.getParameter("credits");
        String capacityStr = request.getParameter("capacity");
        String description = request.getParameter("description") != null ? request.getParameter("description").trim() : "";
        String syllabusUrl = request.getParameter("syllabusUrl") != null ? request.getParameter("syllabusUrl").trim() : "";
        String activeParam = request.getParameter("active");   // "on" if checked, null otherwise
        String versionStr = request.getParameter("version");   // hidden field for optimistic locking

        // 4. Basic existence check for courseId
        if (courseIdParam == null || courseIdParam.isEmpty()) {
            request.setAttribute("error", "Missing course ID.");
            forwardToEditForm(request, response);
            return;
        }
        Long courseId;
        try {
            courseId = Long.parseLong(courseIdParam);
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid course ID.");
            forwardToEditForm(request, response);
            return;
        }

        // 5. Retrieve existing course (for authorization & version)
        Optional<Course> existingCourseOpt;
        try {
            existingCourseOpt = courseService.getCourseById(courseId);
        } catch (Exception e) {
            getServletContext().log("Error retrieving course", e);
            request.setAttribute("error", "Unable to load course.");
            forwardToEditForm(request, response);
            return;
        }
        if (existingCourseOpt.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Course not found");
            return;
        }
        Course existingCourse = existingCourseOpt.get();

        // (Optional) Verify admin has permission to modify this specific course – simplified here

        // 6. Server‑side validation (same rules as client)
        Map<String, String> errors = new HashMap<>();
        Long departmentId = null;

        // Course code
        if (code.isEmpty() || !code.matches("^[A-Za-z0-9-]{2,20}$")) {
            errors.put("code", "Course code must be 2‑20 characters (letters, numbers, hyphens).");
        }

        // Title
        if (title.isEmpty() || title.length() < 2 || title.length() > 100) {
            errors.put("title", "Title is required (2‑100 characters).");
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

        // Capacity
        int capacity = 0;
        if (capacityStr != null && !capacityStr.isEmpty()) {
            try {
                capacity = Integer.parseInt(capacityStr);
                if (capacity < 0 || capacity > 10000) {
                    errors.put("capacity", "Capacity must be between 0 and 10,000.");
                }
            } catch (NumberFormatException e) {
                errors.put("capacity", "Capacity must be a number.");
            }
        } else {
            capacity = existingCourse.getCapacity();   // keep old value if not submitted
        }

        // Description length
        if (description.length() > 500) {
            errors.put("description", "Description must be at most 500 characters.");
        }

        // Syllabus URL (https only, max 500)
        if (!syllabusUrl.isEmpty()) {
            if (syllabusUrl.length() > 500) {
                errors.put("syllabusUrl", "Syllabus URL must be at most 500 characters.");
            } else {
                try {
                    URI uri = new URI(syllabusUrl);
                    if (!"https".equalsIgnoreCase(uri.getScheme())) {
                        errors.put("syllabusUrl", "Only HTTPS URLs are allowed.");
                    }
                } catch (URISyntaxException e) {
                    errors.put("syllabusUrl", "Invalid URL syntax.");
                }
            }
        }

        // If validation fails, re‑display edit form with errors and preserved values
        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            // Preserve submitted values (they will be available as request parameters after forward)
            // We need to load departments again
            request.setAttribute("departments", departmentService.getAllDepartments());
            // Also keep the original course object so the form knows which course we are editing
            request.setAttribute("course", existingCourse);
            // Generate fresh CSRF token for the form
            request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
            // Forward back to edit form (the URL in the browser will remain /admin/courses/update, 
            // but the JSP will be rendered). We need to forward to the edit page JSP.
            request.getRequestDispatcher("/course/editCourse.jsp").forward(request, response);
            return;
        }

        // 7. Build updated course object
        Course updatedCourse = new Course();
        updatedCourse.setId(courseId);
        updatedCourse.setCode(code);
        updatedCourse.setTitle(title);
        updatedCourse.setDepartmentId(departmentId);
        updatedCourse.setCredits(credits);
        updatedCourse.setCapacity(capacity);
        updatedCourse.setActive("on".equals(activeParam));
        updatedCourse.setDescription(description.isEmpty() ? null : description);
        updatedCourse.setSyllabusUrl(syllabusUrl.isEmpty() ? null : syllabusUrl);

        // 8. Optimistic locking: set version if provided
        if (versionStr != null && !versionStr.isEmpty()) {
            try {
                updatedCourse.setVersion(Integer.parseInt(versionStr));
            } catch (NumberFormatException ignored) {}
        } else {
            // If no version field, use the one from DB (if your Course model has it)
            // Otherwise skip – you should add version to Course model for concurrency control
            updatedCourse.setVersion(existingCourse.getVersion());
        }

        // 9. Attempt to update
        try {
            courseService.updateCourse(updatedCourse);
            FlashMessageUtil.setSuccessMessage(session,
                    "Course \"" + code + "\" updated successfully.");
            response.sendRedirect(request.getContextPath() + "/admin/courses");
        } catch (DuplicateCourseException e) {
            errors.put("code", "A course with this code already exists.");
            request.setAttribute("errors", errors);
            request.setAttribute("departments", departmentService.getAllDepartments());
            request.setAttribute("course", existingCourse);
            request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
            request.getRequestDispatcher("/course/editCourse.jsp").forward(request, response);
        } catch (RuntimeException e) {
            // Could be a concurrent modification (version mismatch) or other error
            getServletContext().log("Error updating course", e);
            request.setAttribute("error", "An error occurred. The course may have been modified by another administrator. Please reload and try again.");
            request.setAttribute("departments", departmentService.getAllDepartments());
            request.setAttribute("course", existingCourse);
            request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
            request.getRequestDispatcher("/course/editCourse.jsp").forward(request, response);
        }
    }

    private void forwardToEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // This is called when there's a major error and we can't load the course
        // Redirect to course list instead
        response.sendRedirect(request.getContextPath() + "/admin/courses");
    }
}