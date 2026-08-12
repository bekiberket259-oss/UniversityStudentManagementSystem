package com.university.dao.impl;

import com.university.dao.RoleDAO;
import com.university.database.DBConnection;
import com.university.model.Role;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JDBC implementation of {@link RoleDAO}.
 */
public class RoleDAOImpl implements RoleDAO {

    private static final Logger logger = LoggerFactory.getLogger(RoleDAOImpl.class);

    private static final String INSERT =
        "INSERT INTO roles (name, description) VALUES (?, ?)";

    private static final String SELECT_BY_ID =
        "SELECT id, name, description FROM roles WHERE id = ?";

    private static final String SELECT_BY_NAME =
        "SELECT id, name, description FROM roles WHERE name = ?";

    private static final String SELECT_ALL =
        "SELECT id, name, description FROM roles ORDER BY name";

    private static final String UPDATE =
        "UPDATE roles SET name = ?, description = ? WHERE id = ?";

    private static final String DELETE =
        "DELETE FROM roles WHERE id = ?";

    private static final String EXISTS_BY_NAME =
        "SELECT COUNT(*) FROM roles WHERE name = ?";

    @Override
    public Long insert(Role role) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, role.getName());
            ps.setString(2, role.getDescription());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating role failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting role: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Role> findById(Long id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding role by id: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Role> findByName(String name) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_NAME)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding role by name: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Role> findAll() {
        List<Role> roles = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                roles.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding all roles: {}", e.getMessage(), e);
        }
        return roles;
    }

    @Override
    public boolean update(Role role) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, role.getName());
            ps.setString(2, role.getDescription());
            ps.setLong(3, role.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating role: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean delete(Long roleId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setLong(1, roleId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error deleting role: {}", e.getMessage(), e);
            return false;
        }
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
            logger.error("Error checking role existence: {}", e.getMessage(), e);
        }
        return false;
    }

    private Role mapRow(ResultSet rs) throws SQLException {
        Role r = new Role();
        r.setId(rs.getLong("id"));
        r.setName(rs.getString("name"));
        r.setDescription(rs.getString("description"));
        return r;
    }
}