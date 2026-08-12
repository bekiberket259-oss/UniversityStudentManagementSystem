package com.university.controller;

import com.university.model.User;
import com.university.service.EnrollmentService;
import com.university.service.impl.EnrollmentServiceImpl;
import com.university.util.CsrfTokenStore;
import com.university.util.FlashMessageUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/student/withdraw")
public class StudentWithdrawServlet extends HttpServlet {

    private EnrollmentService enrollmentService;

    @Override
    public void init() throws ServletException {
        enrollmentService = new EnrollmentServiceImpl();   // adjust if you use DI
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // 1. Authentication
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        User currentUser = (User) session.getAttribute("user");
        if (!"STUDENT".equalsIgnoreCase(currentUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Only students can withdraw");
            return;
        }

        // 2. CSRF validation
        String token = request.getParameter("_csrf");
        if (!CsrfTokenStore.isValid(session, token)) {
            FlashMessageUtil.setErrorMessage(session, "Invalid form submission");
            response.sendRedirect(request.getContextPath() + "/student/withdraw");
            return;
        }
        // consume token
        session.removeAttribute(CsrfTokenStore.CSRF_TOKEN_SESSION_KEY);

        // 3. Extract and validate enrollment ID
        String enrollmentIdParam = request.getParameter("enrollmentId");
        Long enrollmentId;
        try {
            enrollmentId = Long.parseLong(enrollmentIdParam);
        } catch (NumberFormatException e) {
            FlashMessageUtil.setErrorMessage(session, "Invalid enrollment ID");
            response.sendRedirect(request.getContextPath() + "/student/withdraw");
            return;
        }

        // 4. Call service (all business rules enforced inside)
        try {
            enrollmentService.withdrawEnrollment(enrollmentId, currentUser.getId());
            FlashMessageUtil.setSuccessMessage(session, "You have successfully withdrawn from the course.");
        } catch (Exception e) {
            FlashMessageUtil.setErrorMessage(session, e.getMessage());
        }

        // 5. Redirect back to withdrawal page (GET)
        response.sendRedirect(request.getContextPath() + "/student/withdraw");
    }
}