package com.university.controller;

import com.university.model.Grade;
import com.university.model.User;
import com.university.service.GradeService;
import com.university.util.PaginationHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

@WebServlet("/grade/*")
public class GradeServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(GradeServlet.class);
    private GradeService gradeService;

    @Override
    public void init() {
        gradeService = (GradeService) getServletContext().getAttribute("gradeService");
        if (gradeService == null)
            throw new IllegalStateException("GradeService not available in ServletContext");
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
                listGrades(request, response);
                break;
            case "/enter":
                showGradeEntryForm(request, response);
                break;
            default:
                if (action.startsWith("/view/")) {
                    Long id = extractId(action);
                    if (id == null) response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid grade ID");
                    else viewGrade(request, response, id);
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
            case "/enter":
                enterGrade(request, response);
                break;
            default:
                if (action.startsWith("/edit/")) {
                    Long id = extractId(action);
                    if (id == null) response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid grade ID");
                    else updateGrade(request, response, id);
                } else {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                }
        }
    }

    private void listGrades(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int page = PaginationHelper.getPageParam(request);
        if (page < 1) page = 1;
        int pageSize = 20;
        try {
            var grades = gradeService.getAllGrades(page, pageSize);
            long total = gradeService.countAll();
            int totalPages = (int) Math.ceil((double) total / pageSize);
            if (page > totalPages && totalPages > 0) page = totalPages;
            request.setAttribute("grades", grades);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            request.getRequestDispatcher("/grade/gradeReport.jsp").forward(request, response);
        } catch (Exception e) {
            logger.error("Failed to list grades", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void showGradeEntryForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAuthorized(request.getSession(false), "INSTRUCTOR", "ADMIN")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        request.getRequestDispatcher("/grade/enterGrades.jsp").forward(request, response);
    }

    private void viewGrade(HttpServletRequest request, HttpServletResponse response, Long id)
            throws ServletException, IOException {
        try {
            Optional<Grade> grade = gradeService.getGradeById(id);
            if (grade.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Grade not found");
                return;
            }
            request.setAttribute("grade", grade.get());
            request.getRequestDispatcher("/grade/viewGrade.jsp").forward(request, response);
        } catch (Exception e) {
            logger.error("Failed to view grade", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void enterGrade(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        if (!isAuthorized(request.getSession(false), "INSTRUCTOR", "ADMIN")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String enrollmentIdStr = request.getParameter("enrollmentId");
        String letter = request.getParameter("letterGrade");
        String scoreStr = request.getParameter("numericScore");

        if (enrollmentIdStr == null || enrollmentIdStr.isBlank() || letter == null || letter.isBlank()) {
            request.setAttribute("error", "Enrollment ID and letter grade are required.");
            request.getRequestDispatcher("/grade/enterGrades.jsp").forward(request, response);
            return;
        }

        Long enrollmentId;
        Double score = null;
        try {
            enrollmentId = Long.parseLong(enrollmentIdStr.trim());
            if (scoreStr != null && !scoreStr.isBlank()) score = Double.parseDouble(scoreStr.trim());
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid numeric values.");
            request.getRequestDispatcher("/grade/enterGrades.jsp").forward(request, response);
            return;
        }

        User user = (User) request.getSession().getAttribute("user");
        Grade grade = new Grade();
        grade.setEnrollmentId(enrollmentId);
        grade.setLetterGrade(letter.trim());
        grade.setNumericScore(score);
        grade.setSubmittedBy(user.getId());
        grade.setSubmittedAt(LocalDateTime.now());
        grade.setApproved(false);

        try {
            Long id = gradeService.createGrade(grade);
            logger.info("Grade entered by user {}: enrollmentId={}, grade={}", user.getId(), enrollmentId, letter);
            response.sendRedirect(request.getContextPath() + "/grade/view/" + id);
        } catch (Exception e) {
            logger.error("Error entering grade", e);
            request.setAttribute("error", "Error entering grade: " + e.getMessage());
            request.getRequestDispatcher("/grade/enterGrades.jsp").forward(request, response);
        }
    }

    private void updateGrade(HttpServletRequest request, HttpServletResponse response, Long id)
            throws IOException, ServletException {
        if (!isAuthorized(request.getSession(false), "INSTRUCTOR", "ADMIN")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        Optional<Grade> existing;
        try {
            existing = gradeService.getGradeById(id);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }
        if (existing.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Grade not found");
            return;
        }

        Grade grade = existing.get();
        String newLetter = request.getParameter("letterGrade");
        String scoreStr = request.getParameter("numericScore");

        if (newLetter != null && !newLetter.isBlank()) grade.setLetterGrade(newLetter.trim());
        try {
            if (scoreStr != null && !scoreStr.isBlank()) grade.setNumericScore(Double.parseDouble(scoreStr.trim()));
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid numeric score.");
            request.setAttribute("grade", grade);
            request.getRequestDispatcher("/grade/editGrade.jsp").forward(request, response);
            return;
        }

        try {
            gradeService.updateGrade(grade);
            logger.info("Grade updated: id={}", id);
            response.sendRedirect(request.getContextPath() + "/grade/view/" + id);
        } catch (Exception e) {
            logger.error("Error updating grade", e);
            request.setAttribute("error", "Update failed: " + e.getMessage());
            request.setAttribute("grade", grade);
            request.getRequestDispatcher("/grade/editGrade.jsp").forward(request, response);
        }
    }
}