package com.university.service.impl;

import com.university.dao.DepartmentDAO;
import com.university.dao.impl.DepartmentDAOImpl;
import com.university.model.Department;
import com.university.service.DepartmentService;

import java.util.List;
import java.util.Optional;

public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentDAO departmentDAO;

    // Manual instantiation (no DI)
    public DepartmentServiceImpl() {
        this.departmentDAO = new DepartmentDAOImpl();
    }

    // Constructor for future injection
    public DepartmentServiceImpl(DepartmentDAO departmentDAO) {
        this.departmentDAO = departmentDAO;
    }

    @Override
    public Long createDepartment(Department department) {
        // Duplicate code check
        if (departmentDAO.existsByCode(department.getCode())) {
            throw new RuntimeException("Department code '" + department.getCode() + "' already exists.");
        }
        return departmentDAO.insert(department);
    }

    @Override
    public void updateDepartment(Department department) {
        boolean updated = departmentDAO.update(department);
        if (!updated) {
            throw new RuntimeException("Department update failed.");
        }
    }

    @Override
    public void deleteDepartment(Long departmentId, Long deletedBy) {
        boolean deleted = departmentDAO.softDelete(departmentId, deletedBy);
        if (!deleted) {
            throw new RuntimeException("Department deletion failed.");
        }
    }

    @Override
    public Optional<Department> getDepartmentById(Long departmentId) {
        return departmentDAO.findById(departmentId);
    }

    @Override
    public Optional<Department> getDepartmentByCode(String code) {
        return departmentDAO.findByCode(code);
    }

    @Override
    public List<Department> getAllDepartments(int page, int pageSize) {
        return departmentDAO.findAll(page, pageSize);
    }

    /**
     * Returns all departments without pagination.
     * Used by AddCourseServlet to populate the dropdown.
     */
    @Override
    public List<Department> getAllDepartments() {
        // Use a large page size to fetch everything
        return departmentDAO.findAll(1, Integer.MAX_VALUE);
    }

    @Override
    public long countAll() {
        return departmentDAO.countAll();
    }

    @Override
    public List<Department> getDepartmentsByCampus(Long campusId) {
        return departmentDAO.findByCampus(campusId);
    }

    @Override
    public List<Department> searchDepartments(String keyword, int page, int pageSize) {
        return departmentDAO.search(keyword, page, pageSize);
    }

    @Override
    public void updateHeadOfDepartment(Long departmentId, Long newHodUserId) {
        boolean updated = departmentDAO.updateHeadOfDepartment(departmentId, newHodUserId);
        if (!updated) {
            throw new RuntimeException("Failed to update head of department.");
        }
    }

    /**
     * Checks if a department with the given ID exists (non‑deleted).
     * Used by AddCourseServlet for validation.
     */
    @Override
    public boolean existsById(Long id) {
        return departmentDAO.findById(id).isPresent();
    }
}