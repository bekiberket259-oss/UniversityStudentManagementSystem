package com.university.controller;

import com.university.dto.GradeReportDTO;
import com.university.model.User;
import com.university.model.Student;
import com.university.service.EnrollmentService;
import com.university.service.StudentService;
import com.university.service.impl.EnrollmentServiceImpl;
import com.university.service.impl.StudentServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Optional;

@WebServlet("/student/grades")
public class GradeReportServlet extends HttpServlet {

    private EnrollmentService enrollmentService;
    private StudentService studentService;

    @Override
    public void init() throws ServletException {
        enrollmentService = new EnrollmentServiceImpl();
        studentService = new StudentServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Authentication & authorization
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        User user = (User) session.getAttribute("user");
        if (!"STUDENT".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        // 2. Get the student’s internal ID
        Optional<Student> studentOpt = studentService.getStudentByUserId(user.getId());
        if (studentOpt.isEmpty()) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Student record not found");
            return;
        }
        Student student = studentOpt.get();

        // 3. Fetch grade report data (includes transcript metadata)
        GradeReportDTO report = enrollmentService.getGradeReport(student.getId());

        // 4. Populate request attributes for the JSP
        request.setAttribute("studentFullName", student.getFullName());
        request.setAttribute("studentId", student.getRegistrationNumber());
        request.setAttribute("studentProgram", student.getProgram());
        request.setAttribute("studentDepartment", "Your Department"); // replace with actual data if available

        request.setAttribute("cumulativeGpa", report.getCumulativeGpa());
        request.setAttribute("totalCredits", report.getTotalCredits());
        request.setAttribute("completedCredits", report.getCompletedCredits());
        request.setAttribute("academicStanding", report.getAcademicStanding());
        request.setAttribute("semesters", report.getSemesters());

        // Transcript metadata
        request.setAttribute("admissionYear", report.getAdmissionYear());
        request.setAttribute("studyLevel", report.getStudyLevel());
        request.setAttribute("transcriptId", report.getTranscriptId());
        request.setAttribute("generatedDate", report.getGeneratedDate());
        request.setAttribute("validUntil", report.getValidUntil());
        request.setAttribute("verificationCode", report.getVerificationCode());

        // Forward to the JSP
        request.getRequestDispatcher("/grade/gradeReport.jsp").forward(request, response);
    }
}