package com.university.dao.impl;

import com.university.dao.LoginHistoryDAO;
import com.university.database.DBConnection;
import com.university.model.LoginHistory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JDBC implementation of {@link LoginHistoryDAO}.
 */
public class LoginHistoryDAOImpl implements LoginHistoryDAO {

    private static final Logger logger = LoggerFactory.getLogger(LoginHistoryDAOImpl.class);

    private static final String INSERT =
        "INSERT INTO login_history (user_id, ip_address, device, browser, login_time, logout_time, successful, created_at) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, NOW())";

    private static final String SELECT_BY_USER =
        "SELECT id, user_id, ip_address, device, browser, login_time, logout_time, successful, created_at, deleted, deleted_at, deleted_by " +
        "FROM login_history WHERE user_id = ? AND deleted = false ORDER BY login_time DESC LIMIT ? OFFSET ?";

    private static final String SELECT_BY_TIME_RANGE =
        "SELECT ... FROM login_history WHERE login_time >= ? AND login_time <= ? AND deleted = false ORDER BY login_time DESC LIMIT ? OFFSET ?";

    private static final String SELECT_LAST_SUCCESSFUL =
        "SELECT ... FROM login_history WHERE user_id = ? AND successful = true AND deleted = false ORDER BY login_time DESC LIMIT 1";

    private static final String COUNT_FAILED_SINCE =
        "SELECT COUNT(*) FROM login_history WHERE user_id = ? AND successful = false AND login_time >= ? AND deleted = false";

    private static final String RECORD_LOGOUT =
        "UPDATE login_history SET logout_time = NOW() WHERE user_id = ? AND logout_time IS NULL AND deleted = false";

    private static final String SOFT_DELETE =
        "UPDATE login_history SET deleted = true, deleted_at = NOW(), deleted_by = ? WHERE id = ?";

    private static final String PURGE_OLD =
        "DELETE FROM login_history WHERE login_time < ?";

    private static final String HISTORY_COLUMNS =
        "id, user_id, ip_address, device, browser, login_time, logout_time, successful, created_at, deleted, deleted_at, deleted_by";

    @Override
    public Long insert(LoginHistory loginHistory) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            if (loginHistory.getUserId() != null) ps.setLong(1, loginHistory.getUserId());
            else ps.setNull(1, Types.BIGINT);
            ps.setString(2, loginHistory.getIpAddress());
            ps.setString(3, loginHistory.getDevice());
            ps.setString(4, loginHistory.getBrowser());
            ps.setTimestamp(5, loginHistory.getLoginTime() != null ? Timestamp.valueOf(loginHistory.getLoginTime()) : new Timestamp(System.currentTimeMillis()));
            if (loginHistory.getLogoutTime() != null) ps.setTimestamp(6, Timestamp.valueOf(loginHistory.getLogoutTime()));
            else ps.setNull(6, Types.TIMESTAMP);
            ps.setBoolean(7, loginHistory.isSuccessful());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating login history record failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting login history: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<LoginHistory> findByUserId(Long userId, int page, int pageSize) {
        List<LoginHistory> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT " + HISTORY_COLUMNS + " FROM login_history WHERE user_id = ? AND deleted = false ORDER BY login_time DESC LIMIT ? OFFSET ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding login history by user: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<LoginHistory> findByTimeRange(LocalDateTime start, LocalDateTime end, int page, int pageSize) {
        List<LoginHistory> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT " + HISTORY_COLUMNS + " FROM login_history WHERE login_time >= ? AND login_time <= ? AND deleted = false ORDER BY login_time DESC LIMIT ? OFFSET ?";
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
            logger.error("Error finding login history by time range: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public LoginHistory findLastSuccessfulLogin(Long userId) {
        String sql = "SELECT " + HISTORY_COLUMNS + " FROM login_history WHERE user_id = ? AND successful = true AND deleted = false ORDER BY login_time DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            logger.error("Error finding last successful login: {}", e.getMessage(), e);
        }
        return null;
    }

    @Override
    public int countFailedAttemptsSince(Long userId, LocalDateTime since) {
        String sql = "SELECT COUNT(*) FROM login_history WHERE user_id = ? AND successful = false AND login_time >= ? AND deleted = false";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setTimestamp(2, Timestamp.valueOf(since));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Error counting failed attempts: {}", e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public boolean recordLogout(Long userId, String sessionId) {
        // sessionId is ignored for simplicity; we update the latest active session for the user
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(RECORD_LOGOUT)) {
            ps.setLong(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error recording logout: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean softDelete(Long logId, Long deletedBy) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SOFT_DELETE)) {
            ps.setLong(1, deletedBy);
            ps.setLong(2, logId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error soft deleting login history: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public int purgeOldRecords(LocalDateTime olderThan) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(PURGE_OLD)) {
            ps.setTimestamp(1, Timestamp.valueOf(olderThan));
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error purging old login history: {}", e.getMessage(), e);
            return 0;
        }
    }

    private LoginHistory mapRow(ResultSet rs) throws SQLException {
        LoginHistory h = new LoginHistory();
        h.setId(rs.getLong("id"));
        long userId = rs.getLong("user_id");
        h.setUserId(rs.wasNull() ? null : userId);
        h.setIpAddress(rs.getString("ip_address"));
        h.setDevice(rs.getString("device"));
        h.setBrowser(rs.getString("browser"));
        h.setLoginTime(rs.getTimestamp("login_time").toLocalDateTime());
        Timestamp logout = rs.getTimestamp("logout_time");
        h.setLogoutTime(logout != null ? logout.toLocalDateTime() : null);
        h.setSuccessful(rs.getBoolean("successful"));
        h.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        h.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) h.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) h.setDeletedBy(deletedBy);
        return h;
    }
}