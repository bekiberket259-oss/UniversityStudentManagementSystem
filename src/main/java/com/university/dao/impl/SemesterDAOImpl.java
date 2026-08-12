package com.university.dao.impl;

import com.university.dao.SemesterDAO;
import com.university.database.DBConnection;
import com.university.model.Semester;
import com.university.model.Semester.TermType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JDBC implementation of {@link SemesterDAO}.
 */
public class SemesterDAOImpl implements SemesterDAO {

    private static final Logger logger = LoggerFactory.getLogger(SemesterDAOImpl.class);

    private static final String INSERT =
        "INSERT INTO semesters (term_type, academic_year_id, start_date, end_date, registration_deadline, is_current, created_at, updated_at) " +
        "VALUES (CAST(? AS term_type), ?, ?, ?, ?, ?, NOW(), NOW())";

    private static final String SELECT_BY_ID =
        "SELECT id, term_type, academic_year_id, start_date, end_date, registration_deadline, is_current, created_at, updated_at, deleted, deleted_at, deleted_by " +
        "FROM semesters WHERE id = ? AND deleted = false";

    private static final String SELECT_BY_YEAR =
        "SELECT ... FROM semesters WHERE academic_year_id = ? AND deleted = false ORDER BY start_date";

    private static final String SELECT_ALL =
        "SELECT ... FROM semesters WHERE deleted = false ORDER BY start_date DESC LIMIT ? OFFSET ?";

    private static final String COUNT_ALL = "SELECT COUNT(*) FROM semesters WHERE deleted = false";

    private static final String UPDATE =
        "UPDATE semesters SET term_type = CAST(? AS term_type), academic_year_id = ?, start_date = ?, end_date = ?, registration_deadline = ?, is_current = ?, updated_at = NOW() WHERE id = ? AND deleted = false";

    private static final String SOFT_DELETE =
        "UPDATE semesters SET deleted = true, deleted_at = NOW(), deleted_by = ? WHERE id = ?";

    private static final String HARD_DELETE = "DELETE FROM semesters WHERE id = ?";

    private static final String SELECT_CURRENT =
        "SELECT ... FROM semesters WHERE is_current = true AND deleted = false";

    private static final String UNSET_ALL_CURRENT =
        "UPDATE semesters SET is_current = false, updated_at = NOW() WHERE deleted = false";

    private static final String SET_CURRENT =
        "UPDATE semesters SET is_current = true, updated_at = NOW() WHERE id = ? AND deleted = false";

    private static final String SELECT_BY_TERM_TYPE =
        "SELECT ... FROM semesters WHERE academic_year_id = ? AND term_type = CAST(? AS term_type) AND deleted = false ORDER BY start_date";

    private static final String SEMESTER_COLUMNS =
        "id, term_type, academic_year_id, start_date, end_date, registration_deadline, is_current, created_at, updated_at, deleted, deleted_at, deleted_by";

    @Override
    public Long insert(Semester semester) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, semester.getTermType().name());
            ps.setLong(2, semester.getAcademicYearId());
            ps.setDate(3, Date.valueOf(semester.getStartDate()));
            ps.setDate(4, Date.valueOf(semester.getEndDate()));
            ps.setDate(5, Date.valueOf(semester.getRegistrationDeadline()));
            ps.setBoolean(6, semester.isCurrent());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating semester failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting semester: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Semester> findById(Long id) {
        String sql = "SELECT " + SEMESTER_COLUMNS + " FROM semesters WHERE id = ? AND deleted = false";
        return findSingle(sql, ps -> ps.setLong(1, id));
    }

    @Override
    public List<Semester> findByAcademicYear(Long academicYearId) {
        List<Semester> list = new ArrayList<>();
        String sql = "SELECT " + SEMESTER_COLUMNS + " FROM semesters WHERE academic_year_id = ? AND deleted = false ORDER BY start_date";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, academicYearId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding semesters by academic year: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Semester> findAll(int page, int pageSize) {
        List<Semester> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT " + SEMESTER_COLUMNS + " FROM semesters WHERE deleted = false ORDER BY start_date DESC LIMIT ? OFFSET ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding all semesters: {}", e.getMessage(), e);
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
            logger.error("Error counting semesters: {}", e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public boolean update(Semester semester) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, semester.getTermType().name());
            ps.setLong(2, semester.getAcademicYearId());
            ps.setDate(3, Date.valueOf(semester.getStartDate()));
            ps.setDate(4, Date.valueOf(semester.getEndDate()));
            ps.setDate(5, Date.valueOf(semester.getRegistrationDeadline()));
            ps.setBoolean(6, semester.isCurrent());
            ps.setLong(7, semester.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating semester: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean softDelete(Long semesterId, Long deletedBy) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SOFT_DELETE)) {
            ps.setLong(1, deletedBy);
            ps.setLong(2, semesterId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error soft deleting semester: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean hardDelete(Long semesterId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(HARD_DELETE)) {
            ps.setLong(1, semesterId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error hard deleting semester: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public Optional<Semester> findCurrent() {
        String sql = "SELECT " + SEMESTER_COLUMNS + " FROM semesters WHERE is_current = true AND deleted = false";
        return findSingle(sql, ps -> {});
    }

    @Override
    public boolean setCurrent(Long semesterId) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(UNSET_ALL_CURRENT)) {
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = conn.prepareStatement(SET_CURRENT)) {
                ps2.setLong(1, semesterId);
                int affected = ps2.executeUpdate();
                if (affected == 0) {
                    conn.rollback();
                    return false;
                }
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            logger.error("Error setting current semester: {}", e.getMessage(), e);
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
    public List<Semester> findByTermType(Long academicYearId, TermType termType) {
        List<Semester> list = new ArrayList<>();
        String sql = "SELECT " + SEMESTER_COLUMNS + " FROM semesters WHERE academic_year_id = ? AND term_type = CAST(? AS term_type) AND deleted = false ORDER BY start_date";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, academicYearId);
            ps.setString(2, termType.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding semesters by term type: {}", e.getMessage(), e);
        }
        return list;
    }

    private Optional<Semester> findSingle(String sql, PreparedStatementSetter setter) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.setParameters(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding single semester: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    private Semester mapRow(ResultSet rs) throws SQLException {
        Semester s = new Semester();
        s.setId(rs.getLong("id"));
        s.setTermType(TermType.valueOf(rs.getString("term_type")));
        s.setAcademicYearId(rs.getLong("academic_year_id"));
        s.setStartDate(rs.getDate("start_date").toLocalDate());
        s.setEndDate(rs.getDate("end_date").toLocalDate());
        s.setRegistrationDeadline(rs.getDate("registration_deadline").toLocalDate());
        s.setCurrent(rs.getBoolean("is_current"));
        s.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        s.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        s.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) s.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) s.setDeletedBy(deletedBy);
        return s;
    }

    @FunctionalInterface
    private interface PreparedStatementSetter {
        void setParameters(PreparedStatement ps) throws SQLException;
    }
}
