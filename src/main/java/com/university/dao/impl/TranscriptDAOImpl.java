package com.university.dao.impl;

import com.university.dao.TranscriptDAO;
import com.university.database.DBConnection;
import com.university.model.Transcript;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TranscriptDAOImpl implements TranscriptDAO {

    private static final Logger logger = LoggerFactory.getLogger(TranscriptDAOImpl.class);

    private static final String INSERT =
        "INSERT INTO transcripts (student_id, generated_date, content_path, version, generated_by, description, created_at, updated_at) " +
        "VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())";

    private static final String SELECT_BY_ID =
        "SELECT id, student_id, generated_date, content_path, version, generated_by, description, created_at, updated_at, deleted, deleted_at, deleted_by " +
        "FROM transcripts WHERE id = ? AND deleted = false";

    private static final String SELECT_BY_STUDENT =
        "SELECT ... FROM transcripts WHERE student_id = ? AND deleted = false ORDER BY version DESC";  // abbreviated, same columns

    private static final String SELECT_LATEST_BY_STUDENT =
        "SELECT ... FROM transcripts WHERE student_id = ? AND deleted = false ORDER BY version DESC LIMIT 1";

    private static final String UPDATE =
        "UPDATE transcripts SET content_path = ?, version = ?, description = ?, updated_at = NOW() WHERE id = ? AND deleted = false";

    private static final String SOFT_DELETE =
        "UPDATE transcripts SET deleted = true, deleted_at = NOW(), deleted_by = ? WHERE id = ?";

    private static final String HARD_DELETE = "DELETE FROM transcripts WHERE id = ?";

    private static final String COUNT_BY_STUDENT =
        "SELECT COUNT(*) FROM transcripts WHERE student_id = ? AND deleted = false";

    private static final String COUNT_ALL =
        "SELECT COUNT(*) FROM transcripts WHERE deleted = false";

    private static final String TRANSCRIPT_COLUMNS =
        "id, student_id, generated_date, content_path, version, generated_by, description, created_at, updated_at, deleted, deleted_at, deleted_by";

    @Override
    public Long insert(Transcript transcript) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, transcript.getStudentId());
            ps.setTimestamp(2, Timestamp.valueOf(transcript.getGeneratedDate()));
            ps.setString(3, transcript.getContentPath());
            ps.setInt(4, transcript.getVersion());
            if (transcript.getGeneratedBy() != null) ps.setLong(5, transcript.getGeneratedBy());
            else ps.setNull(5, Types.BIGINT);
            ps.setString(6, transcript.getDescription());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating transcript failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting transcript: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Transcript> findById(Long id) {
        String sql = "SELECT " + TRANSCRIPT_COLUMNS + " FROM transcripts WHERE id = ? AND deleted = false";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding transcript by id: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Transcript> findByStudentId(Long studentId) {
        List<Transcript> list = new ArrayList<>();
        String sql = "SELECT " + TRANSCRIPT_COLUMNS + " FROM transcripts WHERE student_id = ? AND deleted = false ORDER BY version DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding transcripts by student: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Optional<Transcript> findLatestByStudentId(Long studentId) {
        String sql = "SELECT " + TRANSCRIPT_COLUMNS + " FROM transcripts WHERE student_id = ? AND deleted = false ORDER BY version DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding latest transcript: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public boolean update(Transcript transcript) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, transcript.getContentPath());
            ps.setInt(2, transcript.getVersion());
            ps.setString(3, transcript.getDescription());
            ps.setLong(4, transcript.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating transcript: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean softDelete(Long transcriptId, Long deletedBy) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SOFT_DELETE)) {
            ps.setLong(1, deletedBy);
            ps.setLong(2, transcriptId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error soft deleting transcript: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean hardDelete(Long transcriptId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(HARD_DELETE)) {
            ps.setLong(1, transcriptId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error hard deleting transcript: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public int countByStudentId(Long studentId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_BY_STUDENT)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Error counting transcripts by student: {}", e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public long countAll() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_ALL);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getLong(1);
        } catch (SQLException e) {
            logger.error("Error counting all transcripts: {}", e.getMessage(), e);
        }
        return 0;
    }

    private Transcript mapRow(ResultSet rs) throws SQLException {
        Transcript t = new Transcript();
        t.setId(rs.getLong("id"));
        t.setStudentId(rs.getLong("student_id"));
        t.setGeneratedDate(rs.getTimestamp("generated_date").toLocalDateTime());
        t.setContentPath(rs.getString("content_path"));
        t.setVersion(rs.getInt("version"));
        long generatedBy = rs.getLong("generated_by");
        t.setGeneratedBy(rs.wasNull() ? null : generatedBy);
        t.setDescription(rs.getString("description"));
        t.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        t.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        t.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) t.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) t.setDeletedBy(deletedBy);
        return t;
    }
}