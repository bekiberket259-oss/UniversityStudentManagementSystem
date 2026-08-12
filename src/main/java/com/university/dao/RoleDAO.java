package com.university.dao;

import com.university.model.Role;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for {@link Role} entities.
 * Manages role definitions (Administrator, Registrar, Instructor, Student, etc.).
 */
public interface RoleDAO {

    /**
     * Inserts a new role.
     * @param role the role to insert
     * @return the generated role ID
     */
    Long insert(Role role);

    /**
     * Finds a role by primary key.
     * @param id the role ID
     * @return an {@link Optional} containing the role
     */
    Optional<Role> findById(Long id);

    /**
     * Finds a role by its unique name.
     * @param name the role name (e.g., "ADMIN")
     * @return an {@link Optional} containing the role
     */
    Optional<Role> findByName(String name);

    /**
     * Retrieves all roles.
     * @return list of roles (usually a small dataset, no pagination needed)
     */
    List<Role> findAll();

    /**
     * Updates an existing role (e.g., description).
     * @param role the updated role
     * @return true if successful
     */
    boolean update(Role role);

    /**
     * Deletes a role permanently (use with care; may affect foreign keys).
     * @param roleId the role ID
     * @return true if deleted
     */
    boolean delete(Long roleId);

    /**
     * Checks if a role name already exists (for uniqueness).
     * @param name the role name
     * @return true if exists
     */
    boolean existsByName(String name);
}
