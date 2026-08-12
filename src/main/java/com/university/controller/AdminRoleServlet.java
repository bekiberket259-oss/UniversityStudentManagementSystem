package com.university.controller;

import com.university.dao.RoleDAO;
import com.university.dao.PermissionDAO;
import com.university.dao.impl.RoleDAOImpl;
import com.university.dao.impl.PermissionDAOImpl;
import com.university.model.Role;
import com.university.model.Permission;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@WebServlet("/admin/roles")
public class AdminRoleServlet extends HttpServlet {

    private RoleDAO roleDAO;
    private PermissionDAO permissionDAO;

    @Override
    public void init() {
        roleDAO = new RoleDAOImpl();
        permissionDAO = new PermissionDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Load all roles and permissions
        List<Role> roles = roleDAO.findAll();
        List<Permission> allPermissions = permissionDAO.findAll();

        // Build JSON arrays manually
        StringBuilder rolesJson = new StringBuilder("[");
        for (int i = 0; i < roles.size(); i++) {
            Role r = roles.get(i);
            rolesJson.append("{")
                .append("\"id\":").append(r.getId()).append(",")
                .append("\"name\":\"").append(escapeJson(r.getName())).append("\",")
                .append("\"description\":\"").append(escapeJson(r.getDescription())).append("\",")
                .append("\"active\":").append(r.isActive()).append(",")
                .append("\"systemRole\":").append(isSystemRole(r.getName())).append(",")
                .append("\"permissionIds\":").append(getPermissionIdsForRole(r.getId()));
            rolesJson.append("}");
            if (i < roles.size() - 1) rolesJson.append(",");
        }
        rolesJson.append("]");

        StringBuilder permsJson = new StringBuilder("[");
        for (int i = 0; i < allPermissions.size(); i++) {
            Permission p = allPermissions.get(i);
            permsJson.append("{")
                .append("\"id\":").append(p.getId()).append(",")
                .append("\"name\":\"").append(escapeJson(p.getName())).append("\",")
                .append("\"category\":\"").append(getCategory(p.getName())).append("\"");
            permsJson.append("}");
            if (i < allPermissions.size() - 1) permsJson.append(",");
        }
        permsJson.append("]");

        request.setAttribute("roles", roles);   // for the JSP table
        request.setAttribute("rolesJson", rolesJson.toString());
        request.setAttribute("allPermissionsJson", permsJson.toString());
        request.setAttribute("currentPage", "adminRoles");

        request.getRequestDispatcher("/manageRoles.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        // CSRF check
        HttpSession session = request.getSession(false);
        if (session == null || !Objects.equals(
                session.getAttribute("csrfToken"),
                request.getParameter("_csrf"))) {
            response.sendError(403);
            return;
        }

        String action = request.getParameter("action");
        if ("add".equals(action)) {
            String name = request.getParameter("name");
            String description = request.getParameter("description");
            String[] permIds = request.getParameterValues("permissions");
            // TODO: Implement role creation logic here
        } else if ("update".equals(action)) {
            Long id = Long.parseLong(request.getParameter("id"));
            // TODO: Implement role update logic here
        }
        // After processing, redirect to GET
        response.sendRedirect(request.getContextPath() + "/admin/roles?success=true");
    }

    // ================= Helper methods =================

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private boolean isSystemRole(String name) {
        return "ADMIN".equalsIgnoreCase(name) || "SUPER_ADMIN".equalsIgnoreCase(name);
    }

    private String getCategory(String permName) {
        if (permName.startsWith("STUDENT")) return "Students";
        if (permName.startsWith("COURSE")) return "Courses";
        if (permName.startsWith("GRADE")) return "Grades";
        if (permName.startsWith("ENROLL")) return "Enrollments";
        return "General";
    }

    private String getPermissionIdsForRole(Long roleId) {
        List<Long> ids = permissionDAO.findPermissionIdsByRoleId(roleId);
        if (ids == null || ids.isEmpty()) return "[]";
        return ids.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(",", "[", "]"));
    }
}