package com.university.controller;

import com.university.dao.RoleDAO;
import com.university.dao.impl.RoleDAOImpl;
import com.university.model.User;
import com.university.model.Role;
import com.university.service.AuditService;
import com.university.service.UserService;
import com.university.service.impl.AuditServiceImpl;
import com.university.service.impl.UserServiceImpl;
import com.university.util.PaginationHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@WebServlet("/admin/users")
public class AdminUserServlet extends HttpServlet {

    private UserService userService;
    private RoleDAO roleDAO;
    private AuditService auditService;

    @Override
    public void init() {
        userService = (UserService) getServletContext().getAttribute("userService");
        // fallback – uses the no‑arg constructor that you already have in UserServiceImpl
        if (userService == null) {
            userService = new UserServiceImpl();
        }
        roleDAO = new RoleDAOImpl();
        auditService = (AuditService) getServletContext().getAttribute("auditService");
        if (auditService == null) {
            auditService = new AuditServiceImpl();
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;

        // Only ADMIN can access this page
        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String action = request.getParameter("action");
        if ("add".equals(action) || "edit".equals(action)) {
            if ("edit".equals(action)) {
                Long userId = parseLong(request.getParameter("id"));
                if (userId != null) {
                    User user = userService.getUserById(userId);
                    request.setAttribute("editUser", user);
                }
            }
            request.getRequestDispatcher("/admin/editUser.jsp").forward(request, response);
            return;
        }

        // --- List users with filtering and pagination ---
        int page = PaginationHelper.getPageParam(request);
        if (page < 1) page = 1;
        int pageSize = 20;
        String search = request.getParameter("search");
        String roleFilter = request.getParameter("role");
        String statusFilter = request.getParameter("status");

        List<User> allUsers = userService.getAllUsers(1, Integer.MAX_VALUE);
        List<User> filteredUsers = allUsers;

        if (search != null && !search.isBlank()) {
            filteredUsers = filteredUsers.stream()
                    .filter(u -> u.getUsername().contains(search) || u.getEmail().contains(search))
                    .collect(Collectors.toList());
        }
        if (roleFilter != null && !roleFilter.isBlank()) {
            filteredUsers = filteredUsers.stream()
                    .filter(u -> roleFilter.equalsIgnoreCase(u.getRole()))
                    .collect(Collectors.toList());
        }
        if (statusFilter != null && !statusFilter.isBlank()) {
            filteredUsers = filteredUsers.stream()
                    .filter(u -> {
                        if ("active".equals(statusFilter)) return !u.isAccountLocked() && u.isEnabled();
                        else if ("locked".equals(statusFilter)) return u.isAccountLocked();
                        else if ("disabled".equals(statusFilter)) return !u.isEnabled();
                        return true;
                    })
                    .collect(Collectors.toList());
        }

        // Pagination
        long totalUsers = filteredUsers.size();
        int totalPages = (int) Math.ceil((double) totalUsers / pageSize);
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, (int) totalUsers);
        List<User> pageUsers = filteredUsers.subList(Math.min(start, (int) totalUsers), end);

        // Statistics
        long activeCount = allUsers.stream().filter(u -> !u.isAccountLocked() && u.isEnabled()).count();
        long lockedCount = allUsers.stream().filter(u -> u.isAccountLocked()).count();
        long disabledCount = allUsers.stream().filter(u -> !u.isEnabled()).count();

        // Available roles for filter dropdown
        List<Role> roles = roleDAO.findAll();

        request.setAttribute("users", pageUsers);
        request.setAttribute("totalUsers", totalUsers);
        request.setAttribute("activeCount", activeCount);
        request.setAttribute("lockedCount", lockedCount);
        request.setAttribute("disabledCount", disabledCount);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("availableRoles", roles);

        request.getRequestDispatcher("/manageUsers.jsp").forward(request, response);
    }

    /** Safe string-to-Long conversion */
    private Long parseLong(String value) {
        try {
            return Long.parseLong(value.trim());
        } catch (Exception e) {
            return null;
        }
    }
}