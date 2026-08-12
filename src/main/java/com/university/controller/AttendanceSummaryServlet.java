package com.university.controller;

import com.university.dto.AttendanceSummaryDTO;
import com.university.model.CourseOffering;
import com.university.model.User;
import com.university.service.CourseOfferingService;   // or use CourseOfferingDAO directly
import com.university.service.EnrollmentService;
import com.university.service.impl.CourseOfferingServiceImpl;
import com.university.service.impl.EnrollmentServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/report/attendance-summary")
public class AttendanceSummaryServlet extends HttpServlet {

    private EnrollmentService enrollmentService;
    private CourseOfferingService courseOfferingService;   // to load offerings

    @Override
    public void init() throws ServletException {
        enrollmentService = new EnrollmentServiceImpl();
        courseOfferingService = new CourseOfferingServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        // 1. Authentication
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        User user = (User) session.getAttribute("user");

        // 2. Authorization – only instructors and admins can view attendance
        if (!"INSTRUCTOR".equalsIgnoreCase(user.getRole()) &&
            !"ADMIN".equalsIgnoreCase(user.getRole()) &&
            !"REGISTRAR".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // 3. Load the instructor's assigned offerings (for the dropdown)
        List<CourseOffering> offerings;
        if ("ADMIN".equalsIgnoreCase(user.getRole()) || "REGISTRAR".equalsIgnoreCase(user.getRole())) {
            // Admins can see all active offerings
            offerings = courseOfferingService.getAllActiveOfferings();  // you may need this method
        } else {
            // Instructor: only their own offerings
            offerings = courseOfferingService.getOfferingsByInstructor(user.getId());
        }
        request.setAttribute("offerings", offerings);

        // 4. Check if an offeringId is provided
        String offeringIdParam = request.getParameter("offeringId");
        if (offeringIdParam != null && !offeringIdParam.isBlank()) {
            Long offeringId;
            try {
                offeringId = Long.parseLong(offeringIdParam.trim());
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            // 5. Verify the user is authorised to view this offering
            boolean authorised = false;
            for (CourseOffering off : offerings) {
                if (off.getId().equals(offeringId)) {
                    authorised = true;
                    break;
                }
            }
            if (!authorised) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "You are not assigned to this offering.");
                return;
            }

            // 6. Load selected offering details
            Optional<CourseOffering> selectedOff = offerings.stream()
                    .filter(o -> o.getId().equals(offeringId))
                    .findFirst();
            if (selectedOff.isPresent()) {
                // You may want to enrich with course code / title / semester; set them as request attributes
                request.setAttribute("selectedOffering", selectedOff.get());
            }

            // 7. Load attendance summary
            List<AttendanceSummaryDTO> summary = enrollmentService.getAttendanceSummary(offeringId);
            request.setAttribute("attendanceSummary", summary);
        }

        // Prevent caching of attendance data
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        request.getRequestDispatcher("/report/attedancesummary.jsp").forward(request, response);
    }
}