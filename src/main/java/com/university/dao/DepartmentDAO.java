package com.university.dao;

import com.university.model.Department;
import java.util.List;
import java.util.Optional;

public interface DepartmentDAO {

    Long insert(Department department);
    Optional<Department> findById(Long id);
    Optional<Department> findByCode(String code);
    List<Department> findAll(int page, int pageSize);
    int countAll();
    boolean update(Department department);
    boolean softDelete(Long departmentId, Long deletedBy);
    boolean hardDelete(Long departmentId);
    List<Department> findByCampus(Long campusId);
    List<Department> search(String keyword, int page, int pageSize);
    boolean updateHeadOfDepartment(Long departmentId, Long newHodUserId);

    /**
     * Checks if a department with the given code exists (non‑deleted).
     * @param code the department code
     * @return true if a matching department exists
     */
    boolean existsByCode(String code);
}