package com.university.dao.impl;

import com.university.dao.CurriculumDAO;
import com.university.database.DBConnection;
import com.university.model.Curriculum;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JDBC implementation of {@link CurriculumDAO}.
 */
public class CurriculumDAOImpl implements CurriculumDAO {

    private static final Logger logger = LoggerFactory.getLogger(CurriculumDAOImpl.class);

    private static final String INSERT =
        "INSERT INTO curriculum (program_id, course_id, semester_sequence, is_mandatory, created_at, updated_at) " +
        "VALUES (?, ?, ?, ?, NOW(), NOW())";

    private static final String SELECT_BY_ID =
        "SELECT id, program_id, course_id, semester_sequence, is_mandatory, created_at, updated_at, deleted, deleted_at, deleted_by " +
        "FROM curriculum WHERE id = ? AND deleted = false";

    private static final String SELECT_BY_PROGRAM =
        "SELECT ... FROM curriculum WHERE program_id = ? AND deleted = false ORDER BY semester_sequence";

    private static final String SELECT_BY_COURSE =
        "SELECT ... FROM curriculum WHERE course_id = ? AND deleted = false";

    private static final String UPDATE =
        "UPDATE curriculum SET semester_sequence = ?, is_mandatory = ?, updated_at = NOW() WHERE id = ? AND deleted = false";

    private static final String SOFT_DELETE =
        "UPDATE curriculum SET deleted = true, deleted_at = NOW(), deleted_by = ? WHERE id = ?";

    private static final String HARD_DELETE = "DELETE FROM curriculum WHERE id = ?";

    private static final String EXISTS_MAPPING =
        "SELECT COUNT(*) FROM curriculum WHERE program_id = ? AND course_id = ? AND deleted = false";

    private static final String CURRICULUM_COLUMNS =
        "id, program_id, course_id, semester_sequence, is_mandatory, created_at, updated_at, deleted, deleted_at, deleted_by";

    @Override
    public Long insert(Curriculum curriculum) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, curriculum.getProgramId());
            ps.setLong(2, curriculum.getCourseId());
            ps.setInt(3, curriculum.getSemesterSequence());
            ps.setBoolean(4, curriculum.isMandatory());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating curriculum entry failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting curriculum: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Curriculum> findById(Long id) {
        String sql = "SELECT " + CURRICULUM_COLUMNS + " FROM curriculum WHERE id = ? AND deleted = false";
        return findSingle(sql, ps -> ps.setLong(1, id));
    }

    @Override
    public List<Curriculum> findByProgramId(Long programId) {
        List<Curriculum> list = new ArrayList<>();
        String sql = "SELECT " + CURRICULUM_COLUMNS + " FROM curriculum WHERE program_id = ? AND deleted = false ORDER BY semester_sequence";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, programId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding curriculum by program: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Curriculum> findByCourseId(Long courseId) {
        List<Curriculum> list = new ArrayList<>();
        String sql = "SELECT " + CURRICULUM_COLUMNS + " FROM curriculum WHERE course_id = ? AND deleted = false";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding curriculum by course: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean update(Curriculum curriculum) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setInt(1, curriculum.getSemesterSequence());
            ps.setBoolean(2, curriculum.isMandatory());
            ps.setLong(3, curriculum.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating curriculum: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean softDelete(Long curriculumId, Long deletedBy) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SOFT_DELETE)) {
            ps.setLong(1, deletedBy);
            ps.setLong(2, curriculumId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error soft deleting curriculum: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean hardDelete(Long curriculumId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(HARD_DELETE)) {
            ps.setLong(1, curriculumId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error hard deleting curriculum: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean existsMapping(Long programId, Long courseId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(EXISTS_MAPPING)) {
            ps.setLong(1, programId);
            ps.setLong(2, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("Error checking curriculum mapping: {}", e.getMessage(), e);
            return false;
        }
    }

    private Optional<Curriculum> findSingle(String sql, PreparedStatementSetter setter) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.setParameters(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding single curriculum: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    private Curriculum mapRow(ResultSet rs) throws SQLException {
        Curriculum c = new Curriculum();
        c.setId(rs.getLong("id"));
        c.setProgramId(rs.getLong("program_id"));
        c.setCourseId(rs.getLong("course_id"));
        c.setSemesterSequence(rs.getInt("semester_sequence"));
        c.setMandatory(rs.getBoolean("is_mandatory"));
        c.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        c.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        c.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) c.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) c.setDeletedBy(deletedBy);
        return c;
    }

    @FunctionalInterface
    private interface PreparedStatementSetter {
        void setParameters(PreparedStatement ps) throws SQLException;
    }
}