package com.university.service;

import com.university.model.Role;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Manages role definitions and role‑permission assignments.
 */
public interface RoleService {

    Long createRole(Role role);
    void updateRole(Role role);
    void deleteRole(Long roleId);
    Optional<Role> getRoleById(Long roleId);
    Optional<Role> getRoleByName(String name);
    List<Role> getAllRoles();
    boolean existsByName(String name);

    /** Adds a permission to a role. */
    void addPermission(Long roleId, Long permissionId);
    /** Removes a permission from a role. */
    void removePermission(Long roleId, Long permissionId);
    /** Returns the set of permission names assigned to the role. */
    Set<String> getRolePermissions(Long roleId);
}