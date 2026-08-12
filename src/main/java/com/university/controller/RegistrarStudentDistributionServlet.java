package com.university.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/api/registrar/student-distribution")
public class RegistrarStudentDistributionServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        out.print("{\"labels\":[\"Engineering\",\"Science\",\"Business\"],\"data\":[50,30,20]}");
        out.flush();
    }
}