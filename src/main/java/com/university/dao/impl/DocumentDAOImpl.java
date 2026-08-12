package com.university.dao.impl;

import com.university.dao.DocumentDAO;
import com.university.database.DBConnection;
import com.university.model.Document;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DocumentDAOImpl implements DocumentDAO {

    private static final Logger logger = LoggerFactory.getLogger(DocumentDAOImpl.class);

    private static final String DOCUMENT_COLUMNS =
        "id, file_name, description, file_size, file_path, mime_type, " +
        "student_id, uploaded_by, uploaded_date, created_at, updated_at, " +
        "deleted, deleted_at, deleted_by";

    private static final String INSERT =
        "INSERT INTO documents (file_name, description, file_size, file_path, mime_type, " +
        "student_id, uploaded_by, uploaded_date, created_at, updated_at) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

    private static final String SELECT_BY_ID =
        "SELECT " + DOCUMENT_COLUMNS + " FROM documents WHERE id = ? AND deleted = false";

    private static final String SELECT_ALL =
        "SELECT " + DOCUMENT_COLUMNS + " FROM documents WHERE deleted = false " +
        "ORDER BY uploaded_date DESC LIMIT ? OFFSET ?";

    private static final String COUNT_ALL = "SELECT COUNT(*) FROM documents WHERE deleted = false";

    private static final String SELECT_BY_STUDENT =
        "SELECT " + DOCUMENT_COLUMNS + " FROM documents WHERE student_id = ? AND deleted = false " +
        "ORDER BY uploaded_date DESC LIMIT ? OFFSET ?";

    private static final String SOFT_DELETE =
        "UPDATE documents SET deleted = true, deleted_at = NOW(), deleted_by = ? WHERE id = ? AND deleted = false";

    private static final String GET_FILE_PATH =
        "SELECT file_path FROM documents WHERE id = ? AND deleted = false";

    @Override
    public Long insert(Document document) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, document.getFileName());
            ps.setString(2, document.getDescription());
            ps.setLong(3, document.getFileSize());
            ps.setString(4, document.getFilePath());
            ps.setString(5, document.getMimeType());
            if (document.getStudentId() != null) ps.setLong(6, document.getStudentId());
            else ps.setNull(6, Types.BIGINT);
            ps.setString(7, document.getUploadedBy());
            ps.setTimestamp(8, Timestamp.valueOf(document.getUploadedDate()));

            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating document failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting document: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Document> findById(Long id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding document by id: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Document> findAll(int page, int pageSize) {
        List<Document> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding documents: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public long countAll() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_ALL);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getLong(1);
        } catch (SQLException e) {
            logger.error("Error counting documents: {}", e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public List<Document> findByStudentId(Long studentId, int page, int pageSize) {
        List<Document> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_STUDENT)) {
            ps.setLong(1, studentId);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding documents by student: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean softDelete(Long documentId, Long deletedBy) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SOFT_DELETE)) {
            ps.setLong(1, deletedBy);
            ps.setLong(2, documentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error soft deleting document: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public Optional<String> getFilePath(Long documentId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(GET_FILE_PATH)) {
            ps.setLong(1, documentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(rs.getString("file_path"));
            }
        } catch (SQLException e) {
            logger.error("Error getting file path: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    private Document mapRow(ResultSet rs) throws SQLException {
        Document doc = new Document();
        doc.setId(rs.getLong("id"));
        doc.setFileName(rs.getString("file_name"));
        doc.setDescription(rs.getString("description"));
        doc.setFileSize(rs.getLong("file_size"));
        doc.setFilePath(rs.getString("file_path"));
        doc.setMimeType(rs.getString("mime_type"));
        long studentId = rs.getLong("student_id");
        if (!rs.wasNull()) doc.setStudentId(studentId);
        doc.setUploadedBy(rs.getString("uploaded_by"));
        doc.setUploadedDate(rs.getTimestamp("uploaded_date").toLocalDateTime());
        doc.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        doc.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        doc.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) doc.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) doc.setDeletedBy(deletedBy);
        return doc;
    }
}