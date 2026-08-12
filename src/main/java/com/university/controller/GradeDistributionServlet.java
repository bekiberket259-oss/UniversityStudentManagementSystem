package com.university.controller;

import com.university.dto.GradeDistributionDTO;
import com.university.model.CourseOffering;
import com.university.model.User;
import com.university.service.CourseOfferingService;
import com.university.service.EnrollmentService;
import com.university.service.impl.CourseOfferingServiceImpl;
import com.university.service.impl.EnrollmentServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/report/grade-distribution")
public class GradeDistributionServlet extends HttpServlet {

    private EnrollmentService enrollmentService;
    private CourseOfferingService courseOfferingService;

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
        // 2. Authorization – allow admin, registrar, instructor
        if (!"ADMIN".equalsIgnoreCase(user.getRole()) &&
            !"REGISTRAR".equalsIgnoreCase(user.getRole()) &&
            !"INSTRUCTOR".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // 3. Load offerings for the dropdown (same as other reports)
        List<CourseOffering> offerings;
        if ("ADMIN".equalsIgnoreCase(user.getRole()) || "REGISTRAR".equalsIgnoreCase(user.getRole())) {
            offerings = courseOfferingService.getAllActiveOfferings();
        } else {
            offerings = courseOfferingService.getOfferingsByInstructor(user.getId());
        }
        request.setAttribute("offerings", offerings);

        // 4. Handle offeringId parameter
        String offeringIdParam = request.getParameter("offeringId");
        if (offeringIdParam != null && !offeringIdParam.isBlank()) {
            Long offeringId;
            try {
                offeringId = Long.parseLong(offeringIdParam.trim());
                if (offeringId <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid offering ID");
                return;
            }

            // 5. Verify user is authorized to see this offering
            boolean authorised = offerings.stream().anyMatch(o -> o.getId().equals(offeringId));
            if (!authorised) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "You are not assigned to this offering.");
                return;
            }

            // 6. Load selected offering details
            CourseOffering selected = offerings.stream()
                    .filter(o -> o.getId().equals(offeringId))
                    .findFirst().orElse(null);
            request.setAttribute("selectedOffering", selected);

            // 7. Load grade distribution
            try {
                GradeDistributionDTO distribution = enrollmentService.getGradeDistribution(offeringId);
                request.setAttribute("gradeDistribution", distribution);
            } catch (Exception e) {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                return;
            }
        }

        // 8. Prevent caching of sensitive data
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, private");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        request.getRequestDispatcher("/report/gradedistrubution.jsp").forward(request, response);
    }
}