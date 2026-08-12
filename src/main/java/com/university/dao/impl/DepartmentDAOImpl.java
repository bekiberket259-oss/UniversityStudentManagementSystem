package com.university.dao.impl;

import com.university.dao.DepartmentDAO;
import com.university.database.DBConnection;
import com.university.model.Department;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DepartmentDAOImpl implements DepartmentDAO {

    private static final Logger logger = LoggerFactory.getLogger(DepartmentDAOImpl.class);

    // ---------- column list ----------
    private static final String DEPARTMENT_COLUMNS =
        "id, code, name, campus_id, head_of_department_user_id, " +
        "created_at, updated_at, deleted, deleted_at, deleted_by";

    // ---------- SQL statements ----------
    private static final String INSERT =
        "INSERT INTO departments (code, name, campus_id, head_of_department_user_id, created_at, updated_at) " +
        "VALUES (?, ?, ?, ?, NOW(), NOW())";

    private static final String SELECT_BY_ID =
        "SELECT " + DEPARTMENT_COLUMNS + " FROM departments WHERE id = ? AND deleted = false";

    private static final String SELECT_BY_CODE =
        "SELECT " + DEPARTMENT_COLUMNS + " FROM departments WHERE code = ? AND deleted = false";

    private static final String SELECT_ALL =
        "SELECT " + DEPARTMENT_COLUMNS + " FROM departments WHERE deleted = false " +
        "ORDER BY code LIMIT ? OFFSET ?";

    private static final String COUNT_ALL =
        "SELECT COUNT(*) FROM departments WHERE deleted = false";

    private static final String UPDATE =
        "UPDATE departments SET code = ?, name = ?, campus_id = ?, head_of_department_user_id = ?, " +
        "updated_at = NOW() WHERE id = ? AND deleted = false";

    private static final String SOFT_DELETE =
        "UPDATE departments SET deleted = true, deleted_at = NOW(), deleted_by = ? WHERE id = ?";

    private static final String HARD_DELETE = "DELETE FROM departments WHERE id = ?";

    private static final String SELECT_BY_CAMPUS =
        "SELECT " + DEPARTMENT_COLUMNS + " FROM departments WHERE campus_id = ? AND deleted = false";

    private static final String SEARCH =
        "SELECT " + DEPARTMENT_COLUMNS + " FROM departments " +
        "WHERE (code ILIKE ? OR name ILIKE ?) AND deleted = false LIMIT ? OFFSET ?";

    private static final String UPDATE_HOD =
        "UPDATE departments SET head_of_department_user_id = ?, updated_at = NOW() " +
        "WHERE id = ? AND deleted = false";

    // Additional useful method (not yet in interface, but used by service)
    private static final String EXISTS_BY_CODE =
        "SELECT COUNT(*) FROM departments WHERE code = ? AND deleted = false";

    // ---------- interface methods ----------

    @Override
    public Long insert(Department department) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, department.getCode());
            ps.setString(2, department.getName());
            if (department.getCampusId() != null) ps.setLong(3, department.getCampusId());
            else ps.setNull(3, Types.BIGINT);
            if (department.getHeadOfDepartmentUserId() != null) ps.setLong(4, department.getHeadOfDepartmentUserId());
            else ps.setNull(4, Types.BIGINT);

            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating department failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting department: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Department> findById(Long id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding department by id: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Department> findByCode(String code) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_CODE)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding department by code: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Department> findAll(int page, int pageSize) {
        List<Department> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding all departments: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public int countAll() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_ALL);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Error counting departments: {}", e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public boolean update(Department department) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, department.getCode());
            ps.setString(2, department.getName());
            if (department.getCampusId() != null) ps.setLong(3, department.getCampusId());
            else ps.setNull(3, Types.BIGINT);
            if (department.getHeadOfDepartmentUserId() != null) ps.setLong(4, department.getHeadOfDepartmentUserId());
            else ps.setNull(4, Types.BIGINT);
            ps.setLong(5, department.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating department: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean softDelete(Long departmentId, Long deletedBy) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SOFT_DELETE)) {
            ps.setLong(1, deletedBy);
            ps.setLong(2, departmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error soft deleting department: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean hardDelete(Long departmentId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(HARD_DELETE)) {
            ps.setLong(1, departmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error hard deleting department: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public List<Department> findByCampus(Long campusId) {
        List<Department> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_CAMPUS)) {
            ps.setLong(1, campusId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding departments by campus: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Department> search(String keyword, int page, int pageSize) {
        List<Department> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SEARCH)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setInt(3, pageSize);
            ps.setInt(4, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error searching departments: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean updateHeadOfDepartment(Long departmentId, Long newHodUserId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_HOD)) {
            if (newHodUserId != null) ps.setLong(1, newHodUserId);
            else ps.setNull(1, Types.BIGINT);
            ps.setLong(2, departmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating HoD: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Checks if a department with the given code exists (non‑deleted).
     * Add this method to the DepartmentDAO interface to keep it consistent.
     */
    public boolean existsByCode(String code) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(EXISTS_BY_CODE)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("Error checking department existence: {}", e.getMessage(), e);
        }
        return false;
    }

    // ---------- mapping ----------

    private Department mapRow(ResultSet rs) throws SQLException {
        Department d = new Department();
        d.setId(rs.getLong("id"));
        d.setCode(rs.getString("code"));
        d.setName(rs.getString("name"));
        long campusId = rs.getLong("campus_id");
        if (!rs.wasNull()) d.setCampusId(campusId);
        long hodId = rs.getLong("head_of_department_user_id");
        if (!rs.wasNull()) d.setHeadOfDepartmentUserId(hodId);
        d.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        d.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        d.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) d.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) d.setDeletedBy(deletedBy);
        return d;
    }
}