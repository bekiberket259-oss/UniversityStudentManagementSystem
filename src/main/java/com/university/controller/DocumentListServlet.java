package com.university.controller;

import com.university.model.Document;
import com.university.model.User;
import com.university.service.DocumentService;
import com.university.service.impl.DocumentServiceImpl;
import com.university.util.CsrfTokenStore;
import com.university.util.FlashMessageUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/document/list")
public class DocumentListServlet extends HttpServlet {

    private DocumentService documentService;

    @Override
    public void init() throws ServletException {
        documentService = new DocumentServiceImpl();   // correct implementation
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        User currentUser = (User) session.getAttribute("user");
        if (!"ADMIN".equalsIgnoreCase(currentUser.getRole()) &&
            !"REGISTRAR".equalsIgnoreCase(currentUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        String successMsg = FlashMessageUtil.consumeSuccessMessage(session);
        if (successMsg != null) request.setAttribute("successMessage", successMsg);
        String errorMsg = FlashMessageUtil.consumeErrorMessage(session);
        if (errorMsg != null) request.setAttribute("errorMessage", errorMsg);

        int page = 1;
        int pageSize = 10;
        try {
            String pageParam = request.getParameter("page");
            if (pageParam != null) page = Integer.parseInt(pageParam);
            if (page < 1) page = 1;
        } catch (NumberFormatException ignored) {}

        List<Document> documents = documentService.getAllDocuments(page, pageSize);
        long totalDocuments = documentService.countAllDocuments();
        int totalPages = (int) Math.ceil((double) totalDocuments / pageSize);
        if (page > totalPages && totalPages > 0) page = totalPages;

        int startItem = (page - 1) * pageSize + 1;
        int endItem = Math.min(page * pageSize, (int) totalDocuments);

        boolean canDeleteDocuments = "ADMIN".equalsIgnoreCase(currentUser.getRole());
        String csrfToken = CsrfTokenStore.generateToken(session);

        request.setAttribute("documents", documents);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalDocuments", totalDocuments);
        request.setAttribute("startItem", startItem);
        request.setAttribute("endItem", endItem);
        request.setAttribute("canDeleteDocuments", canDeleteDocuments);
        request.setAttribute("csrfToken", csrfToken);

        request.getRequestDispatcher("/document/documentList.jsp").forward(request, response);
    }
}