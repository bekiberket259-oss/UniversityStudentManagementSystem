package com.university.controller;

import com.university.model.Student;
import com.university.model.User;
import com.university.service.PhotoService;
import com.university.service.StudentService;
import com.university.service.impl.StudentServiceImpl;
import com.university.util.CsrfTokenStore;
import com.university.util.FlashMessageUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.InputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@WebServlet("/student/upload-photo")
@MultipartConfig(
    maxFileSize = 2 * 1024 * 1024,     // 2 MB
    maxRequestSize = 2 * 1024 * 1024,
    fileSizeThreshold = 0
)
public class UploadPhotoServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(UploadPhotoServlet.class);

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
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        User user = (User) session.getAttribute("user");
        if (!"STUDENT".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // Generate CSRF token
        request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
        request.getRequestDispatcher("/student/uploadPhoto.jsp").forward(request, response);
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
        if (!"STUDENT".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // 2. CSRF validation
        String token = request.getParameter("_csrf");
        if (!CsrfTokenStore.isValid(session, token)) {
            FlashMessageUtil.setErrorMessage(session, "Invalid form submission.");
            response.sendRedirect(request.getContextPath() + "/student/upload-photo");
            return;
        }
        session.removeAttribute(CsrfTokenStore.CSRF_TOKEN_SESSION_KEY);

        // 3. Get student (from session user, never trust request parameter)
        Long studentId = null;
        try {
            Student student = studentService.getStudentByUserId(user.getId()).orElseThrow();
            studentId = student.getId();
        } catch (Exception e) {
            FlashMessageUtil.setErrorMessage(session, "Student record not found.");
            response.sendRedirect(request.getContextPath() + "/student/upload-photo");
            return;
        }

        // 4. Process the uploaded file
        Part photoPart;
        try {
            photoPart = request.getPart("photo");
            if (photoPart == null || photoPart.getSize() == 0) {
                throw new IllegalArgumentException("No file uploaded.");
            }
        } catch (Exception e) {
            FlashMessageUtil.setErrorMessage(session, "Please select a valid photo.");
            response.sendRedirect(request.getContextPath() + "/student/upload-photo");
            return;
        }

        try (InputStream fileContent = photoPart.getInputStream()) {
            // Delegate to PhotoService for validation, resizing, and storage
            String storedRelativePath = photoService.validateAndStorePhoto(fileContent);
            // Update the student's photo path in database
            studentService.updatePhoto(studentId, storedRelativePath);
            FlashMessageUtil.setSuccessMessage(session, "Profile photo updated successfully.");
        } catch (IllegalArgumentException e) {
            FlashMessageUtil.setErrorMessage(session, e.getMessage());
        } catch (IOException e) {
            logger.error("Photo upload error", e);
            FlashMessageUtil.setErrorMessage(session, "An error occurred while processing the photo. Please try again.");
        }

        response.sendRedirect(request.getContextPath() + "/student/upload-photo");
    }
}