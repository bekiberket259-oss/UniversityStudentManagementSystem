package com.university.service;

import com.university.model.Department;
import java.util.List;
import java.util.Optional;

/**
 * Business operations for academic departments.
 */
public interface DepartmentService {

    Long createDepartment(Department department);
    void updateDepartment(Department department);
    void deleteDepartment(Long departmentId, Long deletedBy);
    Optional<Department> getDepartmentById(Long departmentId);
    Optional<Department> getDepartmentByCode(String code);

    /** Paginated list of all non‑deleted departments. */
    List<Department> getAllDepartments(int page, int pageSize);

    /** Convenience: returns all departments (no pagination). */
    List<Department> getAllDepartments();

    long countAll();
    List<Department> getDepartmentsByCampus(Long campusId);
    List<Department> searchDepartments(String keyword, int page, int pageSize);
    void updateHeadOfDepartment(Long departmentId, Long newHodUserId);

    /** Checks if a department with the given ID exists (non‑deleted). */
    boolean existsById(Long id);
}