package com.university.dao.impl;

import com.university.dao.InstructorDAO;
import com.university.database.DBConnection;
import com.university.model.Instructor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JDBC implementation of {@link InstructorDAO}.
 */
public class InstructorDAOImpl implements InstructorDAO {

    private static final Logger logger = LoggerFactory.getLogger(InstructorDAOImpl.class);

    private static final String INSERT =
        "INSERT INTO instructors (user_id, department_id, designation, joining_date, specialization, created_at, updated_at) " +
        "VALUES (?, ?, ?, ?, ?, NOW(), NOW())";

    private static final String SELECT_BY_ID =
        "SELECT id, user_id, department_id, designation, joining_date, specialization, created_at, updated_at, deleted, deleted_at, deleted_by " +
        "FROM instructors WHERE id = ? AND deleted = false";

    private static final String SELECT_BY_USER_ID =
        "SELECT ... FROM instructors WHERE user_id = ? AND deleted = false";

    private static final String SELECT_ALL =
        "SELECT ... FROM instructors WHERE deleted = false ORDER BY id LIMIT ? OFFSET ?";

    private static final String COUNT_ALL = "SELECT COUNT(*) FROM instructors WHERE deleted = false";

    private static final String UPDATE =
        "UPDATE instructors SET department_id = ?, designation = ?, joining_date = ?, specialization = ?, updated_at = NOW() WHERE id = ? AND deleted = false";

    private static final String SOFT_DELETE =
        "UPDATE instructors SET deleted = true, deleted_at = NOW(), deleted_by = ? WHERE id = ?";

    private static final String HARD_DELETE = "DELETE FROM instructors WHERE id = ?";

    private static final String SELECT_BY_DEPT =
        "SELECT ... FROM instructors WHERE department_id = ? AND deleted = false ORDER BY id LIMIT ? OFFSET ?";

    private static final String SEARCH =
        "SELECT i.id, i.user_id, i.department_id, i.designation, i.joining_date, i.specialization, i.created_at, i.updated_at, i.deleted, i.deleted_at, i.deleted_by " +
        "FROM instructors i JOIN users u ON i.user_id = u.id " +
        "WHERE (u.username ILIKE ? OR u.email ILIKE ? OR i.specialization ILIKE ?) AND i.deleted = false ORDER BY i.id LIMIT ? OFFSET ?";

    private static final String INSTRUCTOR_COLUMNS =
        "id, user_id, department_id, designation, joining_date, specialization, created_at, updated_at, deleted, deleted_at, deleted_by";

    @Override
    public Long insert(Instructor instructor) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, instructor.getUserId());
            ps.setLong(2, instructor.getDepartmentId());
            ps.setString(3, instructor.getDesignation());
            ps.setDate(4, Date.valueOf(instructor.getJoiningDate()));
            ps.setString(5, instructor.getSpecialization());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating instructor failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting instructor: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Instructor> findById(Long id) {
        String sql = "SELECT " + INSTRUCTOR_COLUMNS + " FROM instructors WHERE id = ? AND deleted = false";
        return findSingle(sql, ps -> ps.setLong(1, id));
    }

    @Override
    public Optional<Instructor> findByUserId(Long userId) {
        String sql = "SELECT " + INSTRUCTOR_COLUMNS + " FROM instructors WHERE user_id = ? AND deleted = false";
        return findSingle(sql, ps -> ps.setLong(1, userId));
    }

    @Override
    public List<Instructor> findAll(int page, int pageSize) {
        List<Instructor> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT " + INSTRUCTOR_COLUMNS + " FROM instructors WHERE deleted = false ORDER BY id LIMIT ? OFFSET ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding all instructors: {}", e.getMessage(), e);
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
            logger.error("Error counting instructors: {}", e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public boolean update(Instructor instructor) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setLong(1, instructor.getDepartmentId());
            ps.setString(2, instructor.getDesignation());
            ps.setDate(3, Date.valueOf(instructor.getJoiningDate()));
            ps.setString(4, instructor.getSpecialization());
            ps.setLong(5, instructor.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating instructor: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean softDelete(Long instructorId, Long deletedBy) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SOFT_DELETE)) {
            ps.setLong(1, deletedBy);
            ps.setLong(2, instructorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error soft deleting instructor: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean hardDelete(Long instructorId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(HARD_DELETE)) {
            ps.setLong(1, instructorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error hard deleting instructor: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public List<Instructor> findByDepartment(Long departmentId, int page, int pageSize) {
        List<Instructor> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT " + INSTRUCTOR_COLUMNS + " FROM instructors WHERE department_id = ? AND deleted = false ORDER BY id LIMIT ? OFFSET ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, departmentId);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding instructors by department: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Instructor> search(String keyword, int page, int pageSize) {
        List<Instructor> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        int offset = (page - 1) * pageSize;
        String sql = SEARCH; // already defined as static constant with JOIN
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setInt(4, pageSize);
            ps.setInt(5, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error searching instructors: {}", e.getMessage(), e);
        }
        return list;
    }

    private Optional<Instructor> findSingle(String sql, PreparedStatementSetter setter) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.setParameters(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding single instructor: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    private Instructor mapRow(ResultSet rs) throws SQLException {
        Instructor i = new Instructor();
        i.setId(rs.getLong("id"));
        i.setUserId(rs.getLong("user_id"));
        i.setDepartmentId(rs.getLong("department_id"));
        i.setDesignation(rs.getString("designation"));
        i.setJoiningDate(rs.getDate("joining_date").toLocalDate());
        i.setSpecialization(rs.getString("specialization"));
        i.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        i.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        i.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) i.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) i.setDeletedBy(deletedBy);
        return i;
    }

    @FunctionalInterface
    private interface PreparedStatementSetter {
        void setParameters(PreparedStatement ps) throws SQLException;
    }
}