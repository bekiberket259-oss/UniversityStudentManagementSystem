package com.university.dao.impl;

import com.university.dao.AuditLogDAO;
import com.university.database.DBConnection;
import com.university.model.AuditLog;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JDBC implementation of {@link AuditLogDAO}.
 */
public class AuditLogDAOImpl implements AuditLogDAO {

    private static final Logger logger = LoggerFactory.getLogger(AuditLogDAOImpl.class);

    private static final String INSERT =
        "INSERT INTO audit_logs (user_id, action, table_name, record_id, old_value, new_value, ip_address, timestamp) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_BY_USER =
        "SELECT id, user_id, action, table_name, record_id, old_value, new_value, ip_address, timestamp, deleted, deleted_at, deleted_by " +
        "FROM audit_logs WHERE user_id = ? AND deleted = false ORDER BY timestamp DESC LIMIT ? OFFSET ?";

    private static final String SELECT_BY_TIME_RANGE =
        "SELECT ... FROM audit_logs WHERE timestamp BETWEEN ? AND ? AND deleted = false ORDER BY timestamp DESC LIMIT ? OFFSET ?";

    private static final String SELECT_BY_ACTION =
        "SELECT ... FROM audit_logs WHERE action = ? AND deleted = false ORDER BY timestamp DESC LIMIT ? OFFSET ?";

    private static final String SELECT_ALL =
        "SELECT ... FROM audit_logs WHERE deleted = false ORDER BY timestamp DESC LIMIT ? OFFSET ?";

    private static final String COUNT_ALL = "SELECT COUNT(*) FROM audit_logs WHERE deleted = false";

    private static final String SOFT_DELETE =
        "UPDATE audit_logs SET deleted = true, deleted_at = NOW(), deleted_by = ? WHERE id = ?";

    private static final String PURGE_OLD_LOGS =
        "DELETE FROM audit_logs WHERE timestamp < ?";

    private static final String AUDIT_COLUMNS =
        "id, user_id, action, table_name, record_id, old_value, new_value, ip_address, timestamp, deleted, deleted_at, deleted_by";

    @Override
    public Long insert(AuditLog auditLog) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            if (auditLog.getUserId() != null) ps.setLong(1, auditLog.getUserId());
            else ps.setNull(1, Types.BIGINT);
            ps.setString(2, auditLog.getAction());
            ps.setString(3, auditLog.getTableName());
            if (auditLog.getRecordId() != null) ps.setLong(4, auditLog.getRecordId());
            else ps.setNull(4, Types.BIGINT);
            ps.setString(5, auditLog.getOldValue());
            ps.setString(6, auditLog.getNewValue());
            ps.setString(7, auditLog.getIpAddress());
            ps.setTimestamp(8, auditLog.getTimestamp() != null ? Timestamp.valueOf(auditLog.getTimestamp()) : new Timestamp(System.currentTimeMillis()));
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Inserting audit log failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting audit log: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<AuditLog> findByUserId(Long userId, int page, int pageSize) {
        List<AuditLog> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT " + AUDIT_COLUMNS + " FROM audit_logs WHERE user_id = ? AND deleted = false ORDER BY timestamp DESC LIMIT ? OFFSET ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding audit logs by user: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<AuditLog> findByTimeRange(LocalDateTime start, LocalDateTime end, int page, int pageSize) {
        List<AuditLog> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT " + AUDIT_COLUMNS + " FROM audit_logs WHERE timestamp >= ? AND timestamp <= ? AND deleted = false ORDER BY timestamp DESC LIMIT ? OFFSET ?";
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
            logger.error("Error finding audit logs by time range: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<AuditLog> findByAction(String action, int page, int pageSize) {
        List<AuditLog> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT " + AUDIT_COLUMNS + " FROM audit_logs WHERE action = ? AND deleted = false ORDER BY timestamp DESC LIMIT ? OFFSET ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, action);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding audit logs by action: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<AuditLog> findAll(int page, int pageSize) {
        List<AuditLog> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT " + AUDIT_COLUMNS + " FROM audit_logs WHERE deleted = false ORDER BY timestamp DESC LIMIT ? OFFSET ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding all audit logs: {}", e.getMessage(), e);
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
            logger.error("Error counting audit logs: {}", e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public boolean softDelete(Long logId, Long deletedBy) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SOFT_DELETE)) {
            ps.setLong(1, deletedBy);
            ps.setLong(2, logId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error soft deleting audit log: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public int purgeOldLogs(LocalDateTime olderThan) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(PURGE_OLD_LOGS)) {
            ps.setTimestamp(1, Timestamp.valueOf(olderThan));
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error purging old audit logs: {}", e.getMessage(), e);
            return 0;
        }
    }

    private AuditLog mapRow(ResultSet rs) throws SQLException {
        AuditLog a = new AuditLog();
        a.setId(rs.getLong("id"));
        long userId = rs.getLong("user_id");
        a.setUserId(rs.wasNull() ? null : userId);
        a.setAction(rs.getString("action"));
        a.setTableName(rs.getString("table_name"));
        long recordId = rs.getLong("record_id");
        a.setRecordId(rs.wasNull() ? null : recordId);
        a.setOldValue(rs.getString("old_value"));
        a.setNewValue(rs.getString("new_value"));
        a.setIpAddress(rs.getString("ip_address"));
        a.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
        a.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) a.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) a.setDeletedBy(deletedBy);
        return a;
    }
}