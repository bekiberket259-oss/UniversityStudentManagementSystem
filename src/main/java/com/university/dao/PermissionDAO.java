package com.university.dao;

import com.university.model.Permission;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for {@link Permission} entities.
 * Manages granular permissions (e.g., STUDENT_CREATE, GRADE_UPDATE).
 */
public interface PermissionDAO {

    /** Inserts a new permission. */
    Long insert(Permission permission);

    /** Finds a permission by primary key. */
    Optional<Permission> findById(Long id);

    /** Finds a permission by its unique name. */
    Optional<Permission> findByName(String name);

    /** Retrieves all permissions defined in the system. */
    List<Permission> findAll();

    /** Updates an existing permission. */
    boolean update(Permission permission);

    /** Deletes a permission permanently. */
    boolean delete(Long permissionId);

    /** Retrieves all permissions assigned to a specific role. */
    List<Permission> findByRoleId(Long roleId);

    /** Checks if a permission name already exists. */
    boolean existsByName(String name);

    /**
     * Returns the primary key IDs of all permissions assigned to the given role.
     * @param roleId the role ID
     * @return a list of permission IDs, never null
     */
    List<Long> findPermissionIdsByRoleId(Long roleId);
}