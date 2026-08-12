package com.university.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/roles/delete")
public class AdminRoleDeleteServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        // CSRF, authorization, and soft delete logic
        // ...
        response.sendRedirect(request.getContextPath() + "/admin/roles?success=true");
    }
}