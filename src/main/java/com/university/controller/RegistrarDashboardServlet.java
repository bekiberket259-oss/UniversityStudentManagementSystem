package com.university.controller;

import com.university.model.User;
import com.university.service.*;
import com.university.service.impl.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.Year;
import java.util.*;

@WebServlet("/registrar/dashboard")
public class RegistrarDashboardServlet extends HttpServlet {

    private StudentService studentService;
    private EnrollmentService enrollmentService;
    private CourseService courseService;
    private TranscriptService transcriptService;

    @Override
    public void init() {
        // Use the same services registered in AppStartupListener
        studentService = (StudentService) getServletContext().getAttribute("studentService");
        enrollmentService = (EnrollmentService) getServletContext().getAttribute("enrollmentService");
        courseService = (CourseService) getServletContext().getAttribute("courseService");
        transcriptService = (TranscriptService) getServletContext().getAttribute("transcriptService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        // Authorization check – the filter handles this, but double‑check
        if (user == null || !"REGISTRAR".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // ---- Load dashboard statistics ----
        try {
            long totalStudents = studentService != null ? studentService.countAll() : 0;
            long activeCourses = courseService != null ? courseService.countAll() : 0;
            long totalEnrollments = enrollmentService != null ? enrollmentService.countAll() : 0;

            // Transcripts generated this academic year (simplified)
            long transcriptsGenerated = transcriptService != null ? transcriptService.countAll() : 0;

            // Additional KPIs (set to 0 if service missing)
            long pendingEnrollments = 0;          // you can query for enrollments with status 'PENDING'
            long pendingTranscriptRequests = 0;
            long graduatingStudents = 0;
            double registrationCompletionRate = 0.0;
            long studentsWithHolds = 0;

            request.setAttribute("totalStudents", totalStudents);
            request.setAttribute("activeCourses", activeCourses);
            request.setAttribute("totalEnrollments", totalEnrollments);
            request.setAttribute("transcriptsGenerated", transcriptsGenerated);
            request.setAttribute("pendingEnrollments", pendingEnrollments);
            request.setAttribute("pendingTranscriptRequests", pendingTranscriptRequests);
            request.setAttribute("graduatingStudents", graduatingStudents);
            request.setAttribute("registrationCompletionRate", registrationCompletionRate);
            request.setAttribute("studentsWithHolds", studentsWithHolds);

            // Student growth (example – replace with real calculation)
            request.setAttribute("studentGrowth", 5);   // 5% growth

        } catch (Exception e) {
            getServletContext().log("Error loading registrar dashboard", e);
        }

        // ---- Recent Enrollments (latest 10) ----
        List<Map<String, Object>> recentEnrollments = new ArrayList<>();
        try {
            if (enrollmentService != null) {
                var enrollments = enrollmentService.getAllEnrollments(1, 10);
                for (var enr : enrollments) {
                    Map<String, Object> item = new LinkedHashMap<>();
                    // In a real system you'd join with Student and CourseOffering to get names
                    item.put("studentName", "Student #" + enr.getStudentId());
                    item.put("courseCode", "Course #" + enr.getCourseOfferingId());
                    item.put("enrollmentDate", enr.getEnrollmentDate().toString());
                    recentEnrollments.add(item);
                }
            }
        } catch (Exception e) {
            getServletContext().log("Error loading recent enrollments", e);
        }
        request.setAttribute("recentEnrollments", recentEnrollments);

        // ---- Recent Transcript Requests (placeholder) ----
        List<Map<String, Object>> recentTranscriptRequests = new ArrayList<>();
        // You can populate similar to enrollments, using transcriptService
        request.setAttribute("recentTranscriptRequests", recentTranscriptRequests);

        // ---- Current year for footer ----
        request.setAttribute("currentYear", Year.now().getValue());

        // ---- Breadcrumb ----
        request.setAttribute("breadcrumb",
                List.of(Map.of("label", "Dashboard", "url", "")));

        request.getRequestDispatcher("/registrardashboard.jsp").forward(request, response);
    }
}