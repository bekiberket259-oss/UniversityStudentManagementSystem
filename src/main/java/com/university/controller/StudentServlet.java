package com.university.controller;

import com.university.model.Student;
import com.university.model.User;
import com.university.service.StudentService;
import com.university.util.PaginationHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Objects;
import java.util.Optional;

/**
 * Handles student CRUD and listing.
 * All destructive actions require a valid CSRF token and appropriate role.
 * Services are retrieved from the ServletContext (set by AppStartupListener).
 */
@WebServlet("/student/*")
public class StudentServlet extends HttpServlet {

    private StudentService studentService;

    @Override
    public void init() {
        studentService = (StudentService) getServletContext().getAttribute("studentService");
        if (studentService == null) {
            throw new IllegalStateException("StudentService not available in ServletContext");
        }
    }

    // ---------- Authorization ----------
    private boolean isAuthorized(HttpSession session, String... allowedRoles) {
        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() == null) return false;
        for (String role : allowedRoles) {
            if (role.equalsIgnoreCase(user.getRole())) return true;
        }
        return false;
    }

    // ---------- CSRF protection ----------
    private boolean isValidCsrf(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return false;
        String sessionToken = (String) session.getAttribute("csrfToken");
        String requestToken = request.getParameter("_csrf");
        return sessionToken != null && Objects.equals(sessionToken, requestToken);
    }

    // ---------- Safe ID extraction ----------
    private Long extractId(String pathInfo) {
        if (pathInfo == null) return null;
        String[] parts = pathInfo.split("/");
        if (parts.length < 2) return null;
        try {
            return Long.parseLong(parts[parts.length - 1]);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // ========== GET ==========
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getPathInfo();
        if (action == null || action.equals("/")) {
            action = "/list";
        }

        switch (action) {
            case "/list":
                listStudents(request, response);
                break;
            case "/add":
                showAddForm(request, response);
                break;
            default:
                Long id = extractId(action);
                if (id == null) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid student ID");
                    return;
                }
                if (action.startsWith("/view/")) {
                    viewStudent(request, response, id);
                } else if (action.startsWith("/edit/")) {
                    showEditForm(request, response, id);
                } else if (action.startsWith("/delete/")) {
                    // Delete must be a POST – reject GET attempts
                    response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Delete requires POST");
                } else {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                }
        }
    }

    // ========== POST ==========
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // CSRF validation for all POST actions
        if (!isValidCsrf(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
            return;
        }

        String action = request.getPathInfo();
        if (action == null) action = "/list";

        switch (action) {
            case "/add":
                addStudent(request, response);
                break;
            case "/delete":
                deleteStudent(request, response);
                break;
            default:
                Long id = extractId(action);
                if (id == null) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid student ID");
                    return;
                }
                if (action.startsWith("/edit/")) {
                    updateStudent(request, response, id);
                } else {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                }
        }
    }

    // ---------- Business methods ----------
    private void listStudents(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int page = PaginationHelper.getPageParam(request);
        if (page < 1) page = 1;

        int pageSize = 20;
        var students = studentService.getAllStudents(page, pageSize);
        long total = studentService.countAll();
        int totalPages = (int) Math.ceil((double) total / pageSize);
        if (page > totalPages && totalPages > 0) page = totalPages;

        request.setAttribute("students", students);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.getRequestDispatcher("/student/studentList.jsp").forward(request, response);
    }

    private void showAddForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAuthorized(request.getSession(false), "ADMIN", "REGISTRAR")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        request.getRequestDispatcher("/student/addStudent.jsp").forward(request, response);
    }

    private void addStudent(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        if (!isAuthorized(request.getSession(false), "ADMIN", "REGISTRAR")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        Student student = new Student();
        try {
            populateStudentFromRequest(request, student);
            Long id = studentService.createStudent(student);
            // TODO: audit log (create)
            response.sendRedirect(request.getContextPath() + "/student/view/" + id);
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid number: " + e.getMessage());
            request.setAttribute("student", student);
            request.getRequestDispatcher("/student/addStudent.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("error", "Error creating student: " + e.getMessage());
            request.setAttribute("student", student);
            request.getRequestDispatcher("/student/addStudent.jsp").forward(request, response);
        }
    }

    private void viewStudent(HttpServletRequest request, HttpServletResponse response, Long id)
            throws ServletException, IOException {
        Optional<Student> student = studentService.getStudentById(id);
        if (student.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Student not found");
            return;
        }
        request.setAttribute("student", student.get());
        request.getRequestDispatcher("/student/viewStudent.jsp").forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response, Long id)
            throws ServletException, IOException {
        if (!isAuthorized(request.getSession(false), "ADMIN", "REGISTRAR")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        Optional<Student> student = studentService.getStudentById(id);
        if (student.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Student not found");
            return;
        }
        request.setAttribute("student", student.get());
        request.getRequestDispatcher("/student/editStudent.jsp").forward(request, response);
    }

    private void updateStudent(HttpServletRequest request, HttpServletResponse response, Long id)
            throws IOException, ServletException {
        if (!isAuthorized(request.getSession(false), "ADMIN", "REGISTRAR")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        Optional<Student> existing = studentService.getStudentById(id);
        if (existing.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Student not found");
            return;
        }
        Student student = existing.get();
        try {
            populateStudentFromRequest(request, student);
            studentService.updateStudent(student);
            // TODO: audit log (update)
            response.sendRedirect(request.getContextPath() + "/student/view/" + id);
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid numeric input: " + e.getMessage());
            request.setAttribute("student", student);
            request.getRequestDispatcher("/student/editStudent.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("error", "Update failed: " + e.getMessage());
            request.setAttribute("student", student);
            request.getRequestDispatcher("/student/editStudent.jsp").forward(request, response);
        }
    }

    private void deleteStudent(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (!isAuthorized(request.getSession(false), "ADMIN", "REGISTRAR")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing student ID");
            return;
        }
        Long id;
        try {
            id = Long.parseLong(idParam);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid student ID format");
            return;
        }

        User user = (User) request.getSession().getAttribute("user");
        studentService.deleteStudent(id, user.getId());   // soft delete
        // TODO: audit log (delete)
        response.sendRedirect(request.getContextPath() + "/student/list");
    }

    // ---------- Request population ----------
    private void populateStudentFromRequest(HttpServletRequest request, Student student) {
        student.setRegistrationNumber(request.getParameter("registrationNumber"));
        student.setFullName(request.getParameter("fullName"));
        student.setGender(request.getParameter("gender"));

        String dobStr = request.getParameter("dob");
        if (dobStr != null && !dobStr.isBlank()) {
            student.setDob(java.time.LocalDate.parse(dobStr)); // let DateTimeParseException propagate
        }

        student.setEmail(request.getParameter("email"));
        student.setPhone(request.getParameter("phone"));

        String deptParam = request.getParameter("departmentId");
        if (deptParam != null && !deptParam.isBlank()) {
            student.setDepartmentId(Long.parseLong(deptParam));
        }
        String campusParam = request.getParameter("campusId");
        if (campusParam != null && !campusParam.isBlank()) {
            student.setCampusId(Long.parseLong(campusParam));
        }
        String yearParam = request.getParameter("year");
        if (yearParam != null && !yearParam.isBlank()) {
            student.setYear(Integer.parseInt(yearParam));
        }
        student.setProgram(request.getParameter("program"));
        // GPA and status are managed by the service
    }
}