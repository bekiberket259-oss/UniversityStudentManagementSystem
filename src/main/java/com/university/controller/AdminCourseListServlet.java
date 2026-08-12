package com.university.controller;

import com.university.model.Course;
import com.university.service.CourseService;
import com.university.service.impl.CourseServiceImpl;
import com.university.util.FlashMessageUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin/courses")
public class AdminCourseListServlet extends HttpServlet {

    private CourseService courseService;

    @Override
    public void init() throws ServletException {
        courseService = new CourseServiceImpl();   // use the implementation, not the interface
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Flash messages from AddCourseServlet
        String successMsg = FlashMessageUtil.consumeSuccessMessage(request.getSession());
        if (successMsg != null) {
            request.setAttribute("successMessage", successMsg);
        }
        String errorMsg = FlashMessageUtil.consumeErrorMessage(request.getSession());
        if (errorMsg != null) {
            request.setAttribute("errorMessage", errorMsg);
        }

        // Pagination defaults
        int page = 1;
        int pageSize = 10;
        try {
            String pageParam = request.getParameter("page");
            if (pageParam != null) {
                page = Integer.parseInt(pageParam);
            }
        } catch (NumberFormatException ignored) {}

        // Fetch courses
        List<Course> courses = courseService.getAllCourses(page, pageSize);
        int totalCourses = (int) courseService.countAll();   // method is countAll(), not countAllCourses()

        request.setAttribute("courses", courses);
        request.setAttribute("currentPage", page);
        request.setAttribute("pageSize", pageSize);
        request.setAttribute("totalCourses", totalCourses);
        request.setAttribute("totalPages", (int) Math.ceil((double) totalCourses / pageSize));

        request.getRequestDispatcher("/WEB-INF/views/admin/courses.jsp").forward(request, response);
    }
}