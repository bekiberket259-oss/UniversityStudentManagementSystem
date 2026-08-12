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

@WebServlet("/student/transcript")
public class TranscriptServlet extends HttpServlet {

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

        Optional<Student> studentOpt = studentService.getStudentByUserId(user.getId());
        if (studentOpt.isEmpty()) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Student record not found");
            return;
        }
        Student student = studentOpt.get();

        GradeReportDTO report = enrollmentService.getGradeReport(student.getId());

        request.setAttribute("studentFullName", student.getFullName());
        request.setAttribute("studentId", student.getRegistrationNumber());
        request.setAttribute("studentProgram", student.getProgram());
        request.setAttribute("studentDepartment", "Your Department");

        request.setAttribute("cumulativeGpa", report.getCumulativeGpa());
        request.setAttribute("totalCredits", report.getTotalCredits());
        request.setAttribute("completedCredits", report.getCompletedCredits());
        request.setAttribute("academicStanding", report.getAcademicStanding());
        request.setAttribute("semesters", report.getSemesters());

        request.setAttribute("admissionYear", report.getAdmissionYear());
        request.setAttribute("studyLevel", report.getStudyLevel());
        request.setAttribute("transcriptId", report.getTranscriptId());
        request.setAttribute("generatedDate", report.getGeneratedDate());
        request.setAttribute("validUntil", report.getValidUntil());
        request.setAttribute("verificationCode", report.getVerificationCode());

        request.getRequestDispatcher("/grade/transcript.jsp").forward(request, response);
    }
}