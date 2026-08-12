package com.university.controller;

import com.university.model.User;
import com.university.service.DocumentService;
import com.university.service.impl.DocumentServiceImpl;
import com.university.util.CsrfTokenStore;
import com.university.util.FlashMessageUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/document/upload")
@MultipartConfig(
    maxFileSize = 10 * 1024 * 1024,       // 10 MB
    maxRequestSize = 10 * 1024 * 1024,
    fileSizeThreshold = 1024 * 1024        // 1 MB
)
public class DocumentUploadServlet extends HttpServlet {

    private DocumentService documentService;

    // Configuration – align with your application settings
    private static final String ALLOWED_EXTENSIONS = "pdf,jpg,jpeg,png,doc,docx";
    private static final long   MAX_FILE_SIZE_MB   = 10;

    @Override
    public void init() throws ServletException {
        documentService = new DocumentServiceImpl();
    }

    // ---------- GET: show the upload form ----------
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        // 1. Authentication
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        // 2. Authorization – only ADMIN or REGISTRAR
        User currentUser = (User) session.getAttribute("user");
        if (!"ADMIN".equalsIgnoreCase(currentUser.getRole()) &&
            !"REGISTRAR".equalsIgnoreCase(currentUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        // 3. Provide CSRF token and configurable limits to the JSP
        request.setAttribute("csrfToken", CsrfTokenStore.generateToken(session));
        request.setAttribute("allowedExtensions", ALLOWED_EXTENSIONS);
        request.setAttribute("maxFileSizeMb", MAX_FILE_SIZE_MB);

        request.getRequestDispatcher("/document/uploadDocument.jsp").forward(request, response);
    }

    // ---------- POST: handle the upload ----------
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        // 1. Authentication + Authorization
        if (session == null || session.getAttribute("user") == null) {
            sendJsonError(response, "Authentication required", null, 401);
            return;
        }
        User currentUser = (User) session.getAttribute("user");
        if (!"ADMIN".equalsIgnoreCase(currentUser.getRole()) &&
            !"REGISTRAR".equalsIgnoreCase(currentUser.getRole())) {
            sendJsonError(response, "Access denied", null, 403);
            return;
        }

        // 2. CSRF validation
        String token = request.getParameter("_csrf");
        if (!CsrfTokenStore.isValid(session, token)) {
            sendJsonError(response, "Invalid or expired form submission", null, 400);
            return;
        }
        session.removeAttribute(CsrfTokenStore.CSRF_TOKEN_SESSION_KEY);

        // 3. Extract and perform basic validation
        try {
            Part filePart = request.getPart("file");
            String description = request.getParameter("description");
            String studentIdStr = request.getParameter("studentId");

            Long studentId = null;
            if (studentIdStr != null && !studentIdStr.isBlank()) {
                studentId = Long.parseLong(studentIdStr);
            }

            // File presence
            if (filePart == null || filePart.getSize() == 0) {
                sendJsonError(response, "No file uploaded",
                    Map.of("file", "Please select a file"), 400);
                return;
            }

            String submittedFileName = getSubmittedFileName(filePart);
            String extension = getExtension(submittedFileName).toLowerCase();
            if (!ALLOWED_EXTENSIONS.contains(extension)) {
                sendJsonError(response, "Invalid file type",
                    Map.of("file", "Allowed types: " + ALLOWED_EXTENSIONS), 400);
                return;
            }
            if (filePart.getSize() > MAX_FILE_SIZE_MB * 1024 * 1024) {
                sendJsonError(response, "File too large",
                    Map.of("file", "Maximum size is " + MAX_FILE_SIZE_MB + " MB"), 400);
                return;
            }

            // 4. Delegate to service (service performs deep validation and storage)
            try (InputStream fileContent = filePart.getInputStream()) {
                Long docId = documentService.uploadDocument(
                    fileContent,
                    submittedFileName,
                    filePart.getContentType(),
                    filePart.getSize(),
                    studentId,
                    currentUser.getId(),
                    description != null ? description : ""
                );

                // 5. Success response
                if (isAjax(request)) {
                    String json = "{\"success\":true,\"redirectUrl\":\"" +
                                  request.getContextPath() + "/document/list\"}";
                    response.setContentType("application/json");
                    response.getWriter().write(json);
                } else {
                    FlashMessageUtil.setSuccessMessage(session, "Document uploaded successfully.");
                    response.sendRedirect(request.getContextPath() + "/document/list");
                }

            } catch (Exception e) {
                // Service layer exception (e.g., invalid MIME, storage failure)
                sendJsonError(response, e.getMessage(), null, 400);
            }

        } catch (Exception e) {
            sendJsonError(response, "Upload failed: " + e.getMessage(), null, 500);
        }
    }

    // ---------- Helper methods ----------

    private boolean isAjax(HttpServletRequest request) {
        return "XMLHttpRequest".equals(request.getHeader("X-Requested-With"));
    }

    private void sendJsonError(HttpServletResponse response, String message,
                               Map<String, String> errors, int status) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        StringBuilder json = new StringBuilder("{\"success\":false,\"message\":\"" + escapeJson(message) + "\"");
        if (errors != null && !errors.isEmpty()) {
            json.append(",\"errors\":{");
            boolean first = true;
            for (Map.Entry<String, String> entry : errors.entrySet()) {
                if (!first) json.append(",");
                json.append("\"").append(escapeJson(entry.getKey())).append("\":\"")
                    .append(escapeJson(entry.getValue())).append("\"");
                first = false;
            }
            json.append("}");
        }
        json.append("}");
        response.getWriter().write(json.toString());
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
    }

    private String getSubmittedFileName(Part part) {
        String header = part.getHeader("content-disposition");
        for (String token : header.split(";")) {
            if (token.trim().startsWith("filename")) {
                return token.substring(token.indexOf('=') + 1).trim().replace("\"", "");
            }
        }
        return "unknown";
    }

    private String getExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot == -1 ? "" : fileName.substring(dot + 1);
    }
}