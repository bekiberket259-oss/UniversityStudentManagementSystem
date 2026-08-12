package com.university.dao.impl;

import com.university.dao.PermissionDAO;
import com.university.database.DBConnection;
import com.university.model.Permission;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JDBC implementation of {@link PermissionDAO}.
 */
public class PermissionDAOImpl implements PermissionDAO {

    private static final Logger logger = LoggerFactory.getLogger(PermissionDAOImpl.class);

    private static final String INSERT =
        "INSERT INTO permissions (name, description) VALUES (?, ?)";

    private static final String SELECT_BY_ID =
        "SELECT id, name, description FROM permissions WHERE id = ?";

    private static final String SELECT_BY_NAME =
        "SELECT id, name, description FROM permissions WHERE name = ?";

    private static final String SELECT_ALL =
        "SELECT id, name, description FROM permissions ORDER BY name";

    private static final String UPDATE =
        "UPDATE permissions SET name = ?, description = ? WHERE id = ?";

    private static final String DELETE =
        "DELETE FROM permissions WHERE id = ?";

    private static final String SELECT_BY_ROLE =
        "SELECT p.id, p.name, p.description FROM permissions p " +
        "JOIN role_permissions rp ON p.id = rp.permission_id " +
        "WHERE rp.role_id = ?";

    private static final String SELECT_PERMISSION_IDS_BY_ROLE =
        "SELECT permission_id FROM role_permissions WHERE role_id = ?";

    private static final String EXISTS_BY_NAME =
        "SELECT COUNT(*) FROM permissions WHERE name = ?";

    @Override
    public Long insert(Permission permission) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, permission.getName());
            ps.setString(2, permission.getDescription());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating permission failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting permission: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Permission> findById(Long id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding permission by id {}: {}", id, e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Permission> findByName(String name) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_NAME)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding permission by name {}: {}", name, e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Permission> findAll() {
        List<Permission> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding all permissions: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean update(Permission permission) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, permission.getName());
            ps.setString(2, permission.getDescription());
            ps.setLong(3, permission.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating permission: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean delete(Long permissionId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setLong(1, permissionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error deleting permission: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public List<Permission> findByRoleId(Long roleId) {
        List<Permission> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ROLE)) {
            ps.setLong(1, roleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding permissions by role {}: {}", roleId, e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean existsByName(String name) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(EXISTS_BY_NAME)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("Error checking permission existence: {}", e.getMessage(), e);
        }
        return false;
    }

    @Override
    public List<Long> findPermissionIdsByRoleId(Long roleId) {
        List<Long> ids = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_PERMISSION_IDS_BY_ROLE)) {
            ps.setLong(1, roleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getLong("permission_id"));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding permission IDs for role {}: {}", roleId, e.getMessage(), e);
        }
        return ids;
    }

    private Permission mapRow(ResultSet rs) throws SQLException {
        Permission p = new Permission();
        p.setId(rs.getLong("id"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        return p;
    }
}