package com.university.dao.impl;

import com.university.dao.EnrollmentDAO;
import com.university.database.DBConnection;
import com.university.model.Enrollment;
import com.university.model.Enrollment.Status;
import java.util.Map;
import java.util.HashMap;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EnrollmentDAOImpl implements EnrollmentDAO {

    private static final Logger logger = LoggerFactory.getLogger(EnrollmentDAOImpl.class);

    // Column list for enrollment only (original)
    private static final String ENROLLMENT_COLUMNS =
        "id, student_id, course_offering_id, enrollment_date, status, grade_id, " +
        "created_at, updated_at, deleted, deleted_at, deleted_by";

    // INSERT
    private static final String INSERT =
        "INSERT INTO enrollments (student_id, course_offering_id, enrollment_date, status, grade_id, created_at, updated_at) " +
        "VALUES (?, ?, NOW(), CAST(? AS enrollment_status), NULL, NOW(), NOW())";

    // SELECT queries
    private static final String SELECT_BY_ID =
        "SELECT " + ENROLLMENT_COLUMNS + " FROM enrollments WHERE id = ? AND deleted = false";

    private static final String SELECT_BY_STUDENT =
        "SELECT " + ENROLLMENT_COLUMNS + " FROM enrollments WHERE student_id = ? AND deleted = false";

    private static final String SELECT_BY_OFFERING =
        "SELECT " + ENROLLMENT_COLUMNS + " FROM enrollments WHERE course_offering_id = ? AND deleted = false";

    private static final String SELECT_BY_STUDENT_OFFERING =
        "SELECT " + ENROLLMENT_COLUMNS + " FROM enrollments WHERE student_id = ? AND course_offering_id = ? AND deleted = false";

    private static final String SELECT_ALL =
        "SELECT " + ENROLLMENT_COLUMNS + " FROM enrollments WHERE deleted = false ORDER BY enrollment_date DESC LIMIT ? OFFSET ?";

    // Status update (generic)
    private static final String UPDATE_STATUS =
        "UPDATE enrollments SET status = CAST(? AS enrollment_status), updated_at = NOW() WHERE id = ? AND deleted = false";

    // Atomic withdrawal (only if currently ENROLLED)
    private static final String WITHDRAW_ENROLLMENT =
        "UPDATE enrollments SET status = CAST('WITHDRAWN' AS enrollment_status), updated_at = NOW() " +
        "WHERE id = ? AND status = 'ENROLLED' AND deleted = false";

    // Soft delete
    private static final String SOFT_DELETE =
        "UPDATE enrollments SET deleted = true, deleted_at = NOW(), deleted_by = ? WHERE id = ?";

    // Hard delete
    private static final String HARD_DELETE = "DELETE FROM enrollments WHERE id = ?";

    // Counting
    private static final String COUNT_BY_OFFERING =
        "SELECT COUNT(*) FROM enrollments WHERE course_offering_id = ? AND deleted = false AND status != 'DROPPED'";

    private static final String CHECK_EXISTS =
        "SELECT COUNT(*) FROM enrollments WHERE student_id = ? AND course_offering_id = ? AND deleted = false AND status = 'ENROLLED'";

    private static final String COUNT_ALL =
        "SELECT COUNT(*) FROM enrollments WHERE deleted = false";

    // ---------- NEW: History base queries ----------
    private static final String HISTORY_SELECT =
        "SELECT e.id, c.code, c.title, c.credits, " +
        "       u.full_name AS instructor_name, " +
        "       sem.academic_year, sem.name AS semester_name, " +
        "       e.enrollment_date, e.status, " +
        "       g.letter_grade, g.grade_point, g.is_published " +
        "FROM enrollments e " +
        "JOIN course_offerings co ON e.course_offering_id = co.id " +
        "JOIN courses c ON co.course_id = c.id " +
        "LEFT JOIN users u ON co.instructor_id = u.id " +
        "LEFT JOIN semesters sem ON co.semester_id = sem.id " +
        "LEFT JOIN grades g ON e.grade_id = g.id " +
        "WHERE e.student_id = ? AND e.deleted = false";

    private static final String HISTORY_COUNT =
        "SELECT COUNT(*) FROM (" + HISTORY_SELECT + ") AS sub";

    // ---------- Interface methods implementation ----------

    @Override
    public Long insert(Enrollment enrollment) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, enrollment.getStudentId());
            ps.setLong(2, enrollment.getCourseOfferingId());
            ps.setString(3, enrollment.getStatus().name());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating enrollment failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting enrollment: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Enrollment> findById(Long id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding enrollment by id {}: {}", id, e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Enrollment> findByStudentId(Long studentId) {
        List<Enrollment> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_STUDENT)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding enrollments by student: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Enrollment> findByCourseOfferingId(Long courseOfferingId) {
        List<Enrollment> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_OFFERING)) {
            ps.setLong(1, courseOfferingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding enrollments by offering: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Optional<Enrollment> findByStudentAndOffering(Long studentId, Long courseOfferingId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_STUDENT_OFFERING)) {
            ps.setLong(1, studentId);
            ps.setLong(2, courseOfferingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding enrollment by student & offering: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Enrollment> findAll(int page, int pageSize) {
        List<Enrollment> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding all enrollments: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean updateStatus(Enrollment enrollment) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_STATUS)) {
            ps.setString(1, enrollment.getStatus().name());
            ps.setLong(2, enrollment.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating enrollment status: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean withdrawEnrollment(Long enrollmentId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(WITHDRAW_ENROLLMENT)) {
            ps.setLong(1, enrollmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error withdrawing enrollment: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean softDelete(Long enrollmentId, Long deletedBy) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SOFT_DELETE)) {
            ps.setLong(1, deletedBy);
            ps.setLong(2, enrollmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error soft deleting enrollment: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean hardDelete(Long enrollmentId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(HARD_DELETE)) {
            ps.setLong(1, enrollmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error hard deleting enrollment: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public int countByOffering(Long courseOfferingId, boolean excludeDropped) {
        String sql = excludeDropped ? COUNT_BY_OFFERING :
                "SELECT COUNT(*) FROM enrollments WHERE course_offering_id = ? AND deleted = false";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseOfferingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Error counting enrollments by offering: {}", e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public boolean isAlreadyEnrolled(Long studentId, Long courseOfferingId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(CHECK_EXISTS)) {
            ps.setLong(1, studentId);
            ps.setLong(2, courseOfferingId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("Error checking enrollment existence: {}", e.getMessage(), e);
        }
        return false;
    }

    @Override
    public long countAll() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_ALL);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getLong(1);
        } catch (SQLException e) {
            logger.error("Error counting all enrollments: {}", e.getMessage(), e);
        }
        return 0;
    }

    // ---------- New history methods ----------
    @Override
    public List<Object[]> findHistoryByStudentId(Long studentId, int page, int pageSize,
                                                  String search, String status, String sort) {
        List<Object[]> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(HISTORY_SELECT);

        // Apply search filter
        if (search != null && !search.isBlank()) {
            sql.append(" AND (c.code ILIKE ? OR c.title ILIKE ?)");
        }
        // Apply status filter
        if (status != null && !status.isBlank()) {
            sql.append(" AND e.status = CAST(? AS enrollment_status)");
        }

        // Apply sort (already validated by service, but we map safely)
        sql.append(" ORDER BY ");
        switch (sort) {
            case "courseCode":
                sql.append("c.code");
                break;
            case "credits":
                sql.append("c.credits");
                break;
            case "status":
                sql.append("e.status");
                break;
            case "enrollmentDate":
            default:
                sql.append("e.enrollment_date DESC");
                break;
        }

        sql.append(" LIMIT ? OFFSET ?");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int paramIndex = 1;
            ps.setLong(paramIndex++, studentId);

            if (search != null && !search.isBlank()) {
                String pattern = "%" + search + "%";
                ps.setString(paramIndex++, pattern);
                ps.setString(paramIndex++, pattern);
            }
            if (status != null && !status.isBlank()) {
                ps.setString(paramIndex++, status);
            }
            ps.setInt(paramIndex++, pageSize);
            ps.setInt(paramIndex++, (page - 1) * pageSize);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object[] row = new Object[12];
                    row[0] = rs.getLong("id");
                    row[1] = rs.getString("code");
                    row[2] = rs.getString("title");
                    row[3] = rs.getBigDecimal("credits");   // keep as BigDecimal; service can handle
                    row[4] = rs.getString("instructor_name");
                    row[5] = rs.getString("academic_year");
                    row[6] = rs.getString("semester_name");
                    row[7] = rs.getTimestamp("enrollment_date");
                    row[8] = rs.getString("status");
                    row[9] = rs.getString("letter_grade");
                    double gp = rs.getDouble("grade_point");
                    if (!rs.wasNull()) {
                        row[10] = gp;
                    } else {
                        row[10] = null;
                    }
                    row[11] = rs.getObject("is_published");   // Boolean or null
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            logger.error("Error fetching enrollment history", e);
        }
        return list;
    }

    @Override
    public long countHistoryByStudentId(Long studentId, String search, String status) {
        StringBuilder sql = new StringBuilder(
            "SELECT COUNT(*) FROM (" + HISTORY_SELECT);
        if (search != null && !search.isBlank()) {
            sql.append(" AND (c.code ILIKE ? OR c.title ILIKE ?)");
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND e.status = CAST(? AS enrollment_status)");
        }
        sql.append(") AS sub");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int paramIndex = 1;
            ps.setLong(paramIndex++, studentId);
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search + "%";
                ps.setString(paramIndex++, pattern);
                ps.setString(paramIndex++, pattern);
            }
            if (status != null && !status.isBlank()) {
                ps.setString(paramIndex++, status);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong(1);
            }
        } catch (SQLException e) {
            logger.error("Error counting enrollment history", e);
        }
        return 0;
    }

    // ---------- Row mapping ----------
    private Enrollment mapRow(ResultSet rs) throws SQLException {
        Enrollment e = new Enrollment();
        e.setId(rs.getLong("id"));
        e.setStudentId(rs.getLong("student_id"));
        e.setCourseOfferingId(rs.getLong("course_offering_id"));
        e.setEnrollmentDate(rs.getTimestamp("enrollment_date").toLocalDateTime());
        e.setStatus(Status.valueOf(rs.getString("status")));
        long gradeId = rs.getLong("grade_id");
        if (!rs.wasNull()) e.setGradeId(gradeId);
        e.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        e.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        e.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) e.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) e.setDeletedBy(deletedBy);
        return e;
    }
    private static final String COUNT_BY_STATUS_FOR_OFFERING =
    "SELECT status, COUNT(*) FROM enrollments " +
    "WHERE course_offering_id = ? AND deleted = false " +
    "GROUP BY status";

@Override
public Map<String, Long> countByStatusForOffering(Long offeringId) {
    Map<String, Long> result = new HashMap<>();
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(COUNT_BY_STATUS_FOR_OFFERING)) {
        ps.setLong(1, offeringId);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.put(rs.getString(1), rs.getLong(2));
            }
        }
    } catch (SQLException e) {
        logger.error("Error counting by status for offering {}", offeringId, e);
    }
    return result;
}
    
}