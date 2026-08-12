package com.university.dao.impl;

import com.university.dao.GradeDAO;
import com.university.database.DBConnection;
import com.university.model.Grade;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GradeDAOImpl implements GradeDAO {

    private static final Logger logger = LoggerFactory.getLogger(GradeDAOImpl.class);

    // Full column list – includes grade_point and published
    private static final String GRADE_COLUMNS =
        "id, enrollment_id, letter_grade, numeric_score, grade_point, " +
        "submitted_by, submitted_at, approved, published, remarks, " +
        "created_at, updated_at, deleted, deleted_at, deleted_by";

    private static final String INSERT =
        "INSERT INTO grades (enrollment_id, letter_grade, numeric_score, grade_point, " +
        "submitted_by, submitted_at, approved, published, remarks, created_at, updated_at) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

    private static final String SELECT_BY_ID =
        "SELECT " + GRADE_COLUMNS + " FROM grades WHERE id = ? AND deleted = false";

    private static final String SELECT_BY_ENROLLMENT =
        "SELECT " + GRADE_COLUMNS + " FROM grades WHERE enrollment_id = ? AND deleted = false";

    private static final String SELECT_BY_STUDENT =
        "SELECT g." + GRADE_COLUMNS.replace(", ", ", g.") +
        " FROM grades g JOIN enrollments e ON g.enrollment_id = e.id " +
        "WHERE e.student_id = ? AND g.deleted = false ORDER BY g.submitted_at DESC";

    private static final String SELECT_BY_INSTRUCTOR =
        "SELECT " + GRADE_COLUMNS + " FROM grades WHERE submitted_by = ? AND deleted = false " +
        "ORDER BY submitted_at DESC LIMIT ? OFFSET ?";

    private static final String SELECT_BY_COURSE_OFFERING =
        "SELECT g." + GRADE_COLUMNS.replace(", ", ", g.") +
        " FROM grades g JOIN enrollments e ON g.enrollment_id = e.id " +
        "WHERE e.course_offering_id = ? AND g.deleted = false";

    private static final String UPDATE =
        "UPDATE grades SET letter_grade = ?, numeric_score = ?, grade_point = ?, " +
        "approved = ?, published = ?, remarks = ?, updated_at = NOW() " +
        "WHERE id = ? AND deleted = false";

    private static final String SOFT_DELETE =
        "UPDATE grades SET deleted = true, deleted_at = NOW(), deleted_by = ? WHERE id = ?";

    private static final String HARD_DELETE = "DELETE FROM grades WHERE id = ?";

    private static final String SELECT_ALL =
        "SELECT " + GRADE_COLUMNS + " FROM grades WHERE deleted = false ORDER BY id DESC LIMIT ? OFFSET ?";

    private static final String COUNT_APPROVED_BY_STUDENT =
        "SELECT COUNT(*) FROM grades g JOIN enrollments e ON g.enrollment_id = e.id " +
        "WHERE e.student_id = ? AND g.approved = true AND g.deleted = false";

    // ------------------------------------------------------------------------

    @Override
    public Long insert(Grade grade) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, grade.getEnrollmentId());
            ps.setString(2, grade.getLetterGrade());

            if (grade.getNumericScore() != null) ps.setDouble(3, grade.getNumericScore());
            else ps.setNull(3, Types.DOUBLE);

            if (grade.getGradePoint() != null) ps.setDouble(4, grade.getGradePoint());
            else ps.setNull(4, Types.DOUBLE);

            if (grade.getSubmittedBy() != null) ps.setLong(5, grade.getSubmittedBy());
            else ps.setNull(5, Types.BIGINT);

            ps.setTimestamp(6, grade.getSubmittedAt() != null ?
                    Timestamp.valueOf(grade.getSubmittedAt()) : new Timestamp(System.currentTimeMillis()));

            ps.setBoolean(7, grade.isApproved());
            ps.setBoolean(8, grade.isPublished());
            ps.setString(9, grade.getRemarks());

            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating grade failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting grade: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Grade> findById(Long id) {
        return findSingle(SELECT_BY_ID, ps -> ps.setLong(1, id));
    }

    @Override
    public Optional<Grade> findByEnrollmentId(Long enrollmentId) {
        return findSingle(SELECT_BY_ENROLLMENT, ps -> ps.setLong(1, enrollmentId));
    }

    @Override
    public List<Grade> findByStudentId(Long studentId) {
        List<Grade> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_STUDENT)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding grades by student: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Grade> findByInstructor(Long instructorUserId, int page, int pageSize) {
        List<Grade> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_INSTRUCTOR)) {
            ps.setLong(1, instructorUserId);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding grades by instructor: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Grade> findByCourseOfferingId(Long courseOfferingId) {
        List<Grade> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_COURSE_OFFERING)) {
            ps.setLong(1, courseOfferingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding grades by offering: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean update(Grade grade) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, grade.getLetterGrade());

            if (grade.getNumericScore() != null) ps.setDouble(2, grade.getNumericScore());
            else ps.setNull(2, Types.DOUBLE);

            if (grade.getGradePoint() != null) ps.setDouble(3, grade.getGradePoint());
            else ps.setNull(3, Types.DOUBLE);

            ps.setBoolean(4, grade.isApproved());
            ps.setBoolean(5, grade.isPublished());
            ps.setString(6, grade.getRemarks());
            ps.setLong(7, grade.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating grade: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean softDelete(Long gradeId, Long deletedBy) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SOFT_DELETE)) {
            ps.setLong(1, deletedBy);
            ps.setLong(2, gradeId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error soft deleting grade: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean hardDelete(Long gradeId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(HARD_DELETE)) {
            ps.setLong(1, gradeId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error hard deleting grade: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public int countApprovedByStudent(Long studentId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_APPROVED_BY_STUDENT)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Error counting approved grades: {}", e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public List<Grade> findAll(int page, int pageSize) {
        List<Grade> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding all grades: {}", e.getMessage(), e);
        }
        return list;
    }

    // ----- helpers -----
    private Optional<Grade> findSingle(String sql, PreparedStatementSetter setter) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.setParameters(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding single grade: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    private Grade mapRow(ResultSet rs) throws SQLException {
        Grade g = new Grade();
        g.setId(rs.getLong("id"));
        g.setEnrollmentId(rs.getLong("enrollment_id"));
        g.setLetterGrade(rs.getString("letter_grade"));

        double numericScore = rs.getDouble("numeric_score");
        if (!rs.wasNull()) g.setNumericScore(numericScore);

        double gradePoint = rs.getDouble("grade_point");
        if (!rs.wasNull()) g.setGradePoint(gradePoint);

        long submittedBy = rs.getLong("submitted_by");
        if (!rs.wasNull()) g.setSubmittedBy(submittedBy);

        Timestamp submittedAt = rs.getTimestamp("submitted_at");
        if (submittedAt != null) g.setSubmittedAt(submittedAt.toLocalDateTime());

        g.setApproved(rs.getBoolean("approved"));
        g.setPublished(rs.getBoolean("published"));
        g.setRemarks(rs.getString("remarks"));

        g.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        g.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());

        g.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) g.setDeletedAt(deletedAt.toLocalDateTime());

        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) g.setDeletedBy(deletedBy);

        return g;
    }

    @FunctionalInterface
    private interface PreparedStatementSetter {
        void setParameters(PreparedStatement ps) throws SQLException;
    }
}