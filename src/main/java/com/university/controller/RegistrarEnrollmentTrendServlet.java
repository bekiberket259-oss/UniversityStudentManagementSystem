package com.university.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/api/registrar/enrollment-trend")
public class RegistrarEnrollmentTrendServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        // Return mock data – labels and data arrays
        out.print("{\"labels\":[\"Term1\",\"Term2\",\"Term3\"],\"data\":[100,200,300]}");
        out.flush();
    }
}