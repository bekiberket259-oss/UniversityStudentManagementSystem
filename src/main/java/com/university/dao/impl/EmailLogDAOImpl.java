package com.university.dao.impl;

import com.university.dao.EmailLogDAO;
import com.university.database.DBConnection;
import com.university.model.EmailLog;
import com.university.model.EmailLog.EmailStatus;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JDBC implementation of {@link EmailLogDAO}.
 */
public class EmailLogDAOImpl implements EmailLogDAO {

    private static final Logger logger = LoggerFactory.getLogger(EmailLogDAOImpl.class);

    private static final String INSERT =
        "INSERT INTO email_logs (recipient, subject, template_used, sent_at, status, error_message) VALUES (?, ?, ?, ?, CAST(? AS email_status), ?)";

    private static final String SELECT_BY_RECIPIENT =
        "SELECT id, recipient, subject, template_used, sent_at, status, error_message, deleted, deleted_at, deleted_by FROM email_logs WHERE recipient = ? AND deleted = false ORDER BY sent_at DESC LIMIT ? OFFSET ?";

    private static final String SELECT_BY_TIME_RANGE =
        "SELECT ... FROM email_logs WHERE sent_at >= ? AND sent_at <= ? AND deleted = false ORDER BY sent_at DESC LIMIT ? OFFSET ?";

    private static final String SELECT_FAILED =
        "SELECT ... FROM email_logs WHERE status = 'FAILED' AND deleted = false ORDER BY sent_at DESC LIMIT ? OFFSET ?";

    private static final String UPDATE_STATUS =
        "UPDATE email_logs SET status = CAST(? AS email_status), error_message = ? WHERE id = ?";

    private static final String PURGE_OLD =
        "DELETE FROM email_logs WHERE sent_at < ?";

    private static final String LOG_COLUMNS =
        "id, recipient, subject, template_used, sent_at, status, error_message, deleted, deleted_at, deleted_by";

    @Override
    public Long insert(EmailLog emailLog) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, emailLog.getRecipient());
            ps.setString(2, emailLog.getSubject());
            ps.setString(3, emailLog.getTemplateUsed());
            ps.setTimestamp(4, Timestamp.valueOf(emailLog.getSentAt()));
            ps.setString(5, emailLog.getStatus().name());
            ps.setString(6, emailLog.getErrorMessage());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Inserting email log failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting email log: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<EmailLog> findByRecipient(String recipient, int page, int pageSize) {
        List<EmailLog> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT " + LOG_COLUMNS + " FROM email_logs WHERE recipient = ? AND deleted = false ORDER BY sent_at DESC LIMIT ? OFFSET ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, recipient);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding email logs by recipient: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<EmailLog> findByTimeRange(LocalDateTime start, LocalDateTime end, int page, int pageSize) {
        List<EmailLog> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT " + LOG_COLUMNS + " FROM email_logs WHERE sent_at >= ? AND sent_at <= ? AND deleted = false ORDER BY sent_at DESC LIMIT ? OFFSET ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(start));
            ps.setTimestamp(2, Timestamp.valueOf(end));
            ps.setInt(3, pageSize);
            ps.setInt(4, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding email logs by time range: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<EmailLog> findFailed(int page, int pageSize) {
        List<EmailLog> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT " + LOG_COLUMNS + " FROM email_logs WHERE status = 'FAILED' AND deleted = false ORDER BY sent_at DESC LIMIT ? OFFSET ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding failed email logs: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean updateStatus(EmailLog emailLog) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_STATUS)) {
            ps.setString(1, emailLog.getStatus().name());
            ps.setString(2, emailLog.getErrorMessage());
            ps.setLong(3, emailLog.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating email log status: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public int purgeOldLogs(LocalDateTime olderThan) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(PURGE_OLD)) {
            ps.setTimestamp(1, Timestamp.valueOf(olderThan));
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error purging old email logs: {}", e.getMessage(), e);
            return 0;
        }
    }

    private EmailLog mapRow(ResultSet rs) throws SQLException {
        EmailLog log = new EmailLog();
        log.setId(rs.getLong("id"));
        log.setRecipient(rs.getString("recipient"));
        log.setSubject(rs.getString("subject"));
        log.setTemplateUsed(rs.getString("template_used"));
        log.setSentAt(rs.getTimestamp("sent_at").toLocalDateTime());
        log.setStatus(EmailStatus.valueOf(rs.getString("status")));
        log.setErrorMessage(rs.getString("error_message"));
        log.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) log.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) log.setDeletedBy(deletedBy);
        return log;
    }
}