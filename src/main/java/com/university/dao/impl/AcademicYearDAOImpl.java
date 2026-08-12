package com.university.dao.impl;

import com.university.dao.AcademicYearDAO;
import com.university.database.DBConnection;
import com.university.model.AcademicYear;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JDBC implementation of {@link AcademicYearDAO}.
 */
public class AcademicYearDAOImpl implements AcademicYearDAO {

    private static final Logger logger = LoggerFactory.getLogger(AcademicYearDAOImpl.class);

    private static final String INSERT =
        "INSERT INTO academic_years (name, start_date, end_date, is_current, created_at, updated_at) " +
        "VALUES (?, ?, ?, ?, NOW(), NOW())";

    private static final String SELECT_BY_ID =
        "SELECT id, name, start_date, end_date, is_current, created_at, updated_at, deleted, deleted_at, deleted_by " +
        "FROM academic_years WHERE id = ? AND deleted = false";

    private static final String SELECT_ALL =
        "SELECT ... FROM academic_years WHERE deleted = false ORDER BY start_date DESC LIMIT ? OFFSET ?";

    private static final String COUNT_ALL = "SELECT COUNT(*) FROM academic_years WHERE deleted = false";

    private static final String UPDATE =
        "UPDATE academic_years SET name = ?, start_date = ?, end_date = ?, is_current = ?, updated_at = NOW() WHERE id = ? AND deleted = false";

    private static final String SOFT_DELETE =
        "UPDATE academic_years SET deleted = true, deleted_at = NOW(), deleted_by = ? WHERE id = ?";

    private static final String HARD_DELETE = "DELETE FROM academic_years WHERE id = ?";

    private static final String SELECT_CURRENT =
        "SELECT ... FROM academic_years WHERE is_current = true AND deleted = false";

    private static final String UNSET_ALL_CURRENT =
        "UPDATE academic_years SET is_current = false, updated_at = NOW() WHERE deleted = false";

    private static final String SET_CURRENT =
        "UPDATE academic_years SET is_current = true, updated_at = NOW() WHERE id = ? AND deleted = false";

    private static final String SEARCH_BY_NAME =
        "SELECT ... FROM academic_years WHERE name ILIKE ? AND deleted = false ORDER BY name";

    private static final String YEAR_COLUMNS =
        "id, name, start_date, end_date, is_current, created_at, updated_at, deleted, deleted_at, deleted_by";

    @Override
    public Long insert(AcademicYear academicYear) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, academicYear.getName());
            ps.setDate(2, Date.valueOf(academicYear.getStartDate()));
            ps.setDate(3, Date.valueOf(academicYear.getEndDate()));
            ps.setBoolean(4, academicYear.isCurrent());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating academic year failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting academic year: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<AcademicYear> findById(Long id) {
        String sql = "SELECT " + YEAR_COLUMNS + " FROM academic_years WHERE id = ? AND deleted = false";
        return findSingle(sql, ps -> ps.setLong(1, id));
    }

    @Override
    public List<AcademicYear> findAll(int page, int pageSize) {
        List<AcademicYear> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT " + YEAR_COLUMNS + " FROM academic_years WHERE deleted = false ORDER BY start_date DESC LIMIT ? OFFSET ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding all academic years: {}", e.getMessage(), e);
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
            logger.error("Error counting academic years: {}", e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public boolean update(AcademicYear academicYear) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, academicYear.getName());
            ps.setDate(2, Date.valueOf(academicYear.getStartDate()));
            ps.setDate(3, Date.valueOf(academicYear.getEndDate()));
            ps.setBoolean(4, academicYear.isCurrent());
            ps.setLong(5, academicYear.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating academic year: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean softDelete(Long academicYearId, Long deletedBy) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SOFT_DELETE)) {
            ps.setLong(1, deletedBy);
            ps.setLong(2, academicYearId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error soft deleting academic year: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean hardDelete(Long academicYearId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(HARD_DELETE)) {
            ps.setLong(1, academicYearId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error hard deleting academic year: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public Optional<AcademicYear> findCurrent() {
        String sql = "SELECT " + YEAR_COLUMNS + " FROM academic_years WHERE is_current = true AND deleted = false";
        return findSingle(sql, ps -> {});
    }

    @Override
    public boolean setCurrent(Long academicYearId) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // first, unset all current
            try (PreparedStatement ps1 = conn.prepareStatement(UNSET_ALL_CURRENT)) {
                ps1.executeUpdate();
            }
            // then set the specified year as current
            try (PreparedStatement ps2 = conn.prepareStatement(SET_CURRENT)) {
                ps2.setLong(1, academicYearId);
                int affected = ps2.executeUpdate();
                if (affected == 0) {
                    conn.rollback();
                    return false;
                }
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            logger.error("Error setting current academic year: {}", e.getMessage(), e);
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException e) { /* ignore */ }
                try { conn.close(); } catch (SQLException e) { /* ignore */ }
            }
        }
    }

    @Override
    public List<AcademicYear> searchByName(String keyword) {
        List<AcademicYear> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        String sql = "SELECT " + YEAR_COLUMNS + " FROM academic_years WHERE name ILIKE ? AND deleted = false ORDER BY name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error searching academic years: {}", e.getMessage(), e);
        }
        return list;
    }

    private Optional<AcademicYear> findSingle(String sql, PreparedStatementSetter setter) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.setParameters(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding single academic year: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    private AcademicYear mapRow(ResultSet rs) throws SQLException {
        AcademicYear y = new AcademicYear();
        y.setId(rs.getLong("id"));
        y.setName(rs.getString("name"));
        y.setStartDate(rs.getDate("start_date").toLocalDate());
        y.setEndDate(rs.getDate("end_date").toLocalDate());
        y.setCurrent(rs.getBoolean("is_current"));
        y.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        y.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        y.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) y.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) y.setDeletedBy(deletedBy);
        return y;
    }

    @FunctionalInterface
    private interface PreparedStatementSetter {
        void setParameters(PreparedStatement ps) throws SQLException;
    }
}