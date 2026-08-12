package com.university.controller;

import com.university.model.Enrollment;
import com.university.model.User;
import com.university.service.EnrollmentService;
import com.university.util.PaginationHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Objects;
import java.util.Optional;

@WebServlet("/enrollment/*")
public class EnrollmentServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(EnrollmentServlet.class);
    private EnrollmentService enrollmentService;

    @Override
    public void init() {
        enrollmentService = (EnrollmentService) getServletContext().getAttribute("enrollmentService");
        if (enrollmentService == null)
            throw new IllegalStateException("EnrollmentService not available in ServletContext");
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
                listEnrollments(request, response);
                break;
            case "/enroll":
                showEnrollForm(request, response);
                break;
            default:
                if (action.startsWith("/view/")) {
                    Long id = extractId(action);
                    if (id == null) response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid enrollment ID");
                    else viewEnrollment(request, response, id);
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
            case "/enroll":
                enrollStudent(request, response);
                break;
            case "/drop":
                dropCourse(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listEnrollments(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int page = PaginationHelper.getPageParam(request);
        if (page < 1) page = 1;
        int pageSize = 20;
        try {
            var enrollments = enrollmentService.getAllEnrollments(page, pageSize);
            long total = enrollmentService.countAll();
            int totalPages = (int) Math.ceil((double) total / pageSize);
            if (page > totalPages && totalPages > 0) page = totalPages;
            request.setAttribute("enrollments", enrollments);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            request.getRequestDispatcher("/enrollment/enrollmentHistory.jsp").forward(request, response);
        } catch (Exception e) {
            logger.error("Failed to list enrollments", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void showEnrollForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAuthorized(request.getSession(false), "ADMIN", "REGISTRAR")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        request.getRequestDispatcher("/enrollment/enrollStudent.jsp").forward(request, response);
    }

    private void viewEnrollment(HttpServletRequest request, HttpServletResponse response, Long id)
            throws ServletException, IOException {
        try {
            Optional<Enrollment> enrollment = enrollmentService.getEnrollmentById(id);
            if (enrollment.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Enrollment not found");
                return;
            }
            request.setAttribute("enrollment", enrollment.get());
            request.getRequestDispatcher("/enrollment/viewEnrollment.jsp").forward(request, response);
        } catch (Exception e) {
            logger.error("Failed to view enrollment", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void enrollStudent(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        if (!isAuthorized(request.getSession(false), "ADMIN", "REGISTRAR")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String studentIdStr = request.getParameter("studentId");
        String offeringIdStr = request.getParameter("courseOfferingId");

        if (studentIdStr == null || studentIdStr.isBlank() || offeringIdStr == null || offeringIdStr.isBlank()) {
            request.setAttribute("error", "Student ID and Course Offering ID are required.");
            request.getRequestDispatcher("/enrollment/enrollStudent.jsp").forward(request, response);
            return;
        }

        Long studentId, courseOfferingId;
        try {
            studentId = Long.parseLong(studentIdStr.trim());
            courseOfferingId = Long.parseLong(offeringIdStr.trim());
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid numeric IDs.");
            request.getRequestDispatcher("/enrollment/enrollStudent.jsp").forward(request, response);
            return;
        }

        try {
            Long enrollmentId = enrollmentService.enrollStudent(studentId, courseOfferingId);
            logger.info("Enrollment created: studentId={}, offeringId={}, id={}", studentId, courseOfferingId, enrollmentId);
            response.sendRedirect(request.getContextPath() + "/enrollment/view/" + enrollmentId);
        } catch (Exception e) {
            logger.error("Enrollment failed", e);
            request.setAttribute("error", "Enrollment failed: " + e.getMessage());
            request.getRequestDispatcher("/enrollment/enrollStudent.jsp").forward(request, response);
        }
    }

    private void dropCourse(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (!isAuthorized(request.getSession(false), "ADMIN", "REGISTRAR")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing enrollment ID");
            return;
        }
        Long id;
        try {
            id = Long.parseLong(idParam.trim());
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid enrollment ID");
            return;
        }

        try {
            enrollmentService.dropCourse(id);
            logger.info("Enrollment dropped: id={}", id);
            response.sendRedirect(request.getContextPath() + "/enrollment/list");
        } catch (Exception e) {
            logger.error("Drop failed", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Drop failed: " + e.getMessage());
        }
    }
}