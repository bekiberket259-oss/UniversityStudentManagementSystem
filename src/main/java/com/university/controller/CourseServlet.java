package com.university.controller;

import com.university.model.Course;
import com.university.model.User;
import com.university.service.CourseService;
import com.university.util.PaginationHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

@WebServlet("/course/*")
public class CourseServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(CourseServlet.class);
    private CourseService courseService;

    @Override
    public void init() {
        courseService = (CourseService) getServletContext().getAttribute("courseService");
        if (courseService == null)
            throw new IllegalStateException("CourseService not available in ServletContext");
    }

    private boolean isAuthorized(HttpSession session, String... allowedRoles) {
        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() == null) return false;
        for (String role : allowedRoles) {
            if (role.equalsIgnoreCase(user.getRole())) return true;
        }
        return false;
    }

    private boolean isValidCsrf(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return false;
        String sessionToken = (String) session.getAttribute("csrfToken");
        String requestToken = request.getParameter("_csrf");
        return sessionToken != null && Objects.equals(sessionToken, requestToken);
    }

    private void preventCaching(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
    }

    private Long extractId(String pathInfo) {
        if (pathInfo == null) return null;
        String[] parts = pathInfo.split("/");
        if (parts.length < 2) return null;
        try { return Long.parseLong(parts[parts.length - 1]); }
        catch (NumberFormatException e) { return null; }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        preventCaching(response);

        String action = request.getPathInfo();
        if (action == null || action.equals("/")) action = "/list";

        switch (action) {
            case "/list":
                listCourses(request, response);
                break;
            case "/add":
                showAddForm(request, response);
                break;
            default:
                Long id = extractId(action);
                if (id == null) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid course ID");
                    return;
                }
                if (action.startsWith("/view/")) {
                    viewCourse(request, response, id);
                } else if (action.startsWith("/edit/")) {
                    showEditForm(request, response, id);
                } else if (action.startsWith("/delete/")) {
                    response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Delete requires POST");
                } else {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                }
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (!isValidCsrf(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
            return;
        }

        String action = request.getPathInfo();
        if (action == null) action = "/list";

        switch (action) {
            case "/add":
                addCourse(request, response);
                break;
            case "/delete":
                deleteCourse(request, response);
                break;
            default:
                Long id = extractId(action);
                if (id == null) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid course ID");
                    return;
                }
                if (action.startsWith("/edit/")) {
                    updateCourse(request, response, id);
                } else {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                }
        }
    }

    private void listCourses(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int page = PaginationHelper.getPageParam(request);
        if (page < 1) page = 1;
        int pageSize = 20;
        try {
            var courses = courseService.getAllCourses(page, pageSize);
            long total = courseService.countAll();
            int totalPages = (int) Math.ceil((double) total / pageSize);
            if (page > totalPages && totalPages > 0) page = totalPages;
            request.setAttribute("courses", courses);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            request.getRequestDispatcher("/course/courseList.jsp").forward(request, response);
        } catch (Exception e) {
            logger.error("Failed to list courses", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Could not load course list");
        }
    }

    private void showAddForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAuthorized(request.getSession(false), "ADMIN", "REGISTRAR")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        request.getRequestDispatcher("/course/addCourse.jsp").forward(request, response);
    }

    private void addCourse(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        if (!isAuthorized(request.getSession(false), "ADMIN", "REGISTRAR")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String code = request.getParameter("code");
        String title = request.getParameter("title");
        String creditsStr = request.getParameter("credits");
        String deptStr = request.getParameter("departmentId");
        String capacityStr = request.getParameter("capacity");

        if (code == null || code.isBlank() || title == null || title.isBlank()) {
            request.setAttribute("error", "Course code and title are required.");
            request.getRequestDispatcher("/course/addCourse.jsp").forward(request, response);
            return;
        }

        Course course = new Course();
        try {
            course.setCode(code.trim());
            course.setTitle(title.trim());

            // Credits as BigDecimal (validated)
            if (creditsStr != null && !creditsStr.isBlank()) {
                BigDecimal credits = new BigDecimal(creditsStr);
                if (credits.compareTo(BigDecimal.ONE) < 0 || credits.compareTo(BigDecimal.TEN) > 0 ||
                    credits.multiply(BigDecimal.TEN).remainder(BigDecimal.valueOf(5)).compareTo(BigDecimal.ZERO) != 0) {
                    request.setAttribute("error", "Credits must be between 1 and 10 in 0.5 increments.");
                    request.getRequestDispatcher("/course/addCourse.jsp").forward(request, response);
                    return;
                }
                course.setCredits(credits);
            }

            if (deptStr != null && !deptStr.isBlank())
                course.setDepartmentId(Long.parseLong(deptStr));
            if (capacityStr != null && !capacityStr.isBlank())
                course.setCapacity(Integer.parseInt(capacityStr));

        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid numeric value.");
            request.getRequestDispatcher("/course/addCourse.jsp").forward(request, response);
            return;
        }

        try {
            Long id = courseService.createCourse(course);
            logger.info("Course created by user {}: code={}, title={}",
                    ((User) request.getSession().getAttribute("user")).getId(), code, title);
            response.sendRedirect(request.getContextPath() + "/course/view/" + id);
        } catch (Exception e) {
            logger.error("Error creating course", e);
            request.setAttribute("error", "Error creating course: " + e.getMessage());
            request.getRequestDispatcher("/course/addCourse.jsp").forward(request, response);
        }
    }

    private void viewCourse(HttpServletRequest request, HttpServletResponse response, Long id)
            throws ServletException, IOException {
        try {
            Optional<Course> course = courseService.getCourseById(id);
            if (course.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Course not found");
                return;
            }
            request.setAttribute("course", course.get());
            request.getRequestDispatcher("/course/viewCourse.jsp").forward(request, response);
        } catch (Exception e) {
            logger.error("Failed to view course {}", id, e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response, Long id)
            throws ServletException, IOException {
        if (!isAuthorized(request.getSession(false), "ADMIN", "REGISTRAR")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        try {
            Optional<Course> course = courseService.getCourseById(id);
            if (course.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Course not found");
                return;
            }
            request.setAttribute("course", course.get());
            request.getRequestDispatcher("/course/editCourse.jsp").forward(request, response);
        } catch (Exception e) {
            logger.error("Failed to load course for edit", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void updateCourse(HttpServletRequest request, HttpServletResponse response, Long id)
            throws IOException, ServletException {
        if (!isAuthorized(request.getSession(false), "ADMIN", "REGISTRAR")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        Optional<Course> existing;
        try {
            existing = courseService.getCourseById(id);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }
        if (existing.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Course not found");
            return;
        }
        Course course = existing.get();
        try {
            String code = request.getParameter("code");
            if (code != null && !code.isBlank()) course.setCode(code.trim());
            String title = request.getParameter("title");
            if (title != null && !title.isBlank()) course.setTitle(title.trim());

            // Credits as BigDecimal
            String creditsStr = request.getParameter("credits");
            if (creditsStr != null && !creditsStr.isBlank()) {
                BigDecimal credits = new BigDecimal(creditsStr);
                // Optional: add similar validation as in addCourse
                course.setCredits(credits);
            }

            String deptStr = request.getParameter("departmentId");
            if (deptStr != null && !deptStr.isBlank()) course.setDepartmentId(Long.parseLong(deptStr));
            String capacityStr = request.getParameter("capacity");
            if (capacityStr != null && !capacityStr.isBlank()) course.setCapacity(Integer.parseInt(capacityStr));

            courseService.updateCourse(course);
            logger.info("Course updated: id={}", id);
            response.sendRedirect(request.getContextPath() + "/course/view/" + id);
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid numeric input.");
            request.setAttribute("course", course);
            request.getRequestDispatcher("/course/editCourse.jsp").forward(request, response);
        } catch (Exception e) {
            logger.error("Error updating course", e);
            request.setAttribute("error", "Update failed: " + e.getMessage());
            request.setAttribute("course", course);
            request.getRequestDispatcher("/course/editCourse.jsp").forward(request, response);
        }
    }

    private void deleteCourse(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (!isAuthorized(request.getSession(false), "ADMIN", "REGISTRAR")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing course ID");
            return;
        }
        Long id;
        try { id = Long.parseLong(idParam.trim()); }
        catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid course ID");
            return;
        }
        User user = (User) request.getSession().getAttribute("user");
        try {
            courseService.deleteCourse(id, user.getId());
            logger.info("Course deleted by user {}: id={}", user.getId(), id);
            response.sendRedirect(request.getContextPath() + "/course/list");
        } catch (Exception e) {
            logger.error("Error deleting course", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Delete failed: " + e.getMessage());
        }
    }
}