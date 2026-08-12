package com.university.dao.impl;

import com.university.dao.ProgramDAO;
import com.university.database.DBConnection;
import com.university.model.Program;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JDBC implementation of {@link ProgramDAO}.
 */
public class ProgramDAOImpl implements ProgramDAO {

    private static final Logger logger = LoggerFactory.getLogger(ProgramDAOImpl.class);

    private static final String INSERT =
        "INSERT INTO programs (name, department_id, total_credits, duration_years, degree_type, is_active, created_at, updated_at) " +
        "VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())";

    private static final String SELECT_BY_ID =
        "SELECT id, name, department_id, total_credits, duration_years, degree_type, is_active, created_at, updated_at, deleted, deleted_at, deleted_by " +
        "FROM programs WHERE id = ? AND deleted = false";

    private static final String SELECT_ALL =
        "SELECT ... FROM programs WHERE deleted = false ORDER BY name LIMIT ? OFFSET ?";

    private static final String COUNT_ALL = "SELECT COUNT(*) FROM programs WHERE deleted = false";

    private static final String UPDATE =
        "UPDATE programs SET name = ?, department_id = ?, total_credits = ?, duration_years = ?, degree_type = ?, is_active = ?, updated_at = NOW() WHERE id = ? AND deleted = false";

    private static final String SOFT_DELETE =
        "UPDATE programs SET deleted = true, deleted_at = NOW(), deleted_by = ? WHERE id = ?";

    private static final String HARD_DELETE = "DELETE FROM programs WHERE id = ?";

    private static final String SELECT_BY_DEPT =
        "SELECT ... FROM programs WHERE department_id = ? AND deleted = false ORDER BY name";

    private static final String SELECT_BY_DEGREE_TYPE =
        "SELECT ... FROM programs WHERE degree_type = ? AND deleted = false ORDER BY name LIMIT ? OFFSET ?";

    private static final String SEARCH =
        "SELECT ... FROM programs WHERE (name ILIKE ? OR degree_type ILIKE ?) AND deleted = false ORDER BY name LIMIT ? OFFSET ?";

    private static final String PROGRAM_COLUMNS =
        "id, name, department_id, total_credits, duration_years, degree_type, is_active, created_at, updated_at, deleted, deleted_at, deleted_by";

    @Override
    public Long insert(Program program) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, program.getName());
            ps.setLong(2, program.getDepartmentId());
            ps.setInt(3, program.getTotalCredits());
            ps.setInt(4, program.getDurationYears());
            ps.setString(5, program.getDegreeType());
            ps.setBoolean(6, program.isActive());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating program failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting program: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Program> findById(Long id) {
        String sql = "SELECT " + PROGRAM_COLUMNS + " FROM programs WHERE id = ? AND deleted = false";
        return findSingle(sql, ps -> ps.setLong(1, id));
    }

    @Override
    public List<Program> findAll(int page, int pageSize) {
        List<Program> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT " + PROGRAM_COLUMNS + " FROM programs WHERE deleted = false ORDER BY name LIMIT ? OFFSET ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding all programs: {}", e.getMessage(), e);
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
            logger.error("Error counting programs: {}", e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public boolean update(Program program) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, program.getName());
            ps.setLong(2, program.getDepartmentId());
            ps.setInt(3, program.getTotalCredits());
            ps.setInt(4, program.getDurationYears());
            ps.setString(5, program.getDegreeType());
            ps.setBoolean(6, program.isActive());
            ps.setLong(7, program.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating program: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean softDelete(Long programId, Long deletedBy) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SOFT_DELETE)) {
            ps.setLong(1, deletedBy);
            ps.setLong(2, programId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error soft deleting program: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean hardDelete(Long programId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(HARD_DELETE)) {
            ps.setLong(1, programId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error hard deleting program: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public List<Program> findByDepartment(Long departmentId) {
        List<Program> list = new ArrayList<>();
        String sql = "SELECT " + PROGRAM_COLUMNS + " FROM programs WHERE department_id = ? AND deleted = false ORDER BY name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding programs by department: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Program> findByDegreeType(String degreeType, int page, int pageSize) {
        List<Program> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT " + PROGRAM_COLUMNS + " FROM programs WHERE degree_type = ? AND deleted = false ORDER BY name LIMIT ? OFFSET ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, degreeType);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding programs by degree type: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Program> search(String keyword, int page, int pageSize) {
        List<Program> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        int offset = (page - 1) * pageSize;
        String sql = "SELECT " + PROGRAM_COLUMNS + " FROM programs WHERE (name ILIKE ? OR degree_type ILIKE ?) AND deleted = false ORDER BY name LIMIT ? OFFSET ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setInt(3, pageSize);
            ps.setInt(4, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error searching programs: {}", e.getMessage(), e);
        }
        return list;
    }

    private Optional<Program> findSingle(String sql, PreparedStatementSetter setter) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.setParameters(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding single program: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    private Program mapRow(ResultSet rs) throws SQLException {
        Program p = new Program();
        p.setId(rs.getLong("id"));
        p.setName(rs.getString("name"));
        p.setDepartmentId(rs.getLong("department_id"));
        p.setTotalCredits(rs.getInt("total_credits"));
        p.setDurationYears(rs.getInt("duration_years"));
        p.setDegreeType(rs.getString("degree_type"));
        p.setActive(rs.getBoolean("is_active"));
        p.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        p.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        p.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) p.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) p.setDeletedBy(deletedBy);
        return p;
    }

    @FunctionalInterface
    private interface PreparedStatementSetter {
        void setParameters(PreparedStatement ps) throws SQLException;
    }
}