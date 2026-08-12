package com.university.controller;

import com.university.model.Student;
import com.university.model.User;
import com.university.service.PhotoService;
import com.university.service.StudentService;
import com.university.service.impl.StudentServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@WebServlet("/student/profile-photo")
public class ProfilePhotoServlet extends HttpServlet {

    private StudentService studentService;
    private PhotoService photoService;

    @Override
    public void init() throws ServletException {
        studentService = new StudentServiceImpl();
        photoService = new PhotoService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        User user = (User) session.getAttribute("user");
        Long studentId = null;

        // Determine which student's photo to serve
        String idParam = request.getParameter("id");
        if (idParam != null && !idParam.isBlank()) {
            // Admin / registrar viewing another student's photo – must be authorized
            if (!"ADMIN".equalsIgnoreCase(user.getRole()) &&
                !"REGISTRAR".equalsIgnoreCase(user.getRole())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            try {
                studentId = Long.parseLong(idParam);
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
        } else {
            // Self‑service: student viewing their own photo
            if (!"STUDENT".equalsIgnoreCase(user.getRole())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            Student student = studentService.getStudentByUserId(user.getId()).orElse(null);
            if (student == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            studentId = student.getId();
        }

        // Load student to get photo path
        Student student = studentService.getStudentById(studentId).orElse(null);
        if (student == null || student.getPhotoPath() == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String storedName = student.getPhotoPath();
        try (InputStream photoStream = photoService.getPhotoInputStream(storedName)) {
            String contentType = Files.probeContentType(Paths.get(storedName));
            if (contentType == null) contentType = "image/jpeg";
            response.setContentType(contentType);
            response.setHeader("Cache-Control", "private, max-age=86400");
            response.setHeader("X-Content-Type-Options", "nosniff");
            try (OutputStream out = response.getOutputStream()) {
                photoStream.transferTo(out);
            }
        } catch (FileNotFoundException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}