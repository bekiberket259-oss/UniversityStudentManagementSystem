package com.university.dao.impl;

import com.university.dao.RateLimitLogDAO;
import com.university.database.DBConnection;
import com.university.model.RateLimitLog;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JDBC implementation of {@link RateLimitLogDAO}.
 */
public class RateLimitLogDAOImpl implements RateLimitLogDAO {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitLogDAOImpl.class);

    // Use INSERT ... ON CONFLICT (ip_address, endpoint) DO UPDATE
    private static final String UPSERT =
        "INSERT INTO rate_limit_logs (ip_address, endpoint, request_count, window_start, blocked_until, created_at) " +
        "VALUES (?, ?, 1, ?, ?, NOW()) " +
        "ON CONFLICT (ip_address, endpoint) DO UPDATE SET request_count = rate_limit_logs.request_count + 1, " +
        "window_start = CASE WHEN rate_limit_logs.window_start < excluded.window_start - INTERVAL '1 minute' THEN excluded.window_start ELSE rate_limit_logs.window_start END, " +
        "blocked_until = excluded.blocked_until, created_at = NOW() RETURNING id";

    private static final String SELECT_BY_IP_ENDPOINT =
        "SELECT id, ip_address, endpoint, request_count, window_start, blocked_until, created_at, deleted, deleted_at, deleted_by " +
        "FROM rate_limit_logs WHERE ip_address = ? AND endpoint = ? AND deleted = false";

    private static final String RESET_WINDOW =
        "UPDATE rate_limit_logs SET request_count = 0, window_start = NOW(), blocked_until = NULL WHERE id = ?";

    private static final String BLOCK_IP =
        "UPDATE rate_limit_logs SET blocked_until = ? WHERE id = ?";

    private static final String PURGE_OLD =
        "DELETE FROM rate_limit_logs WHERE created_at < ?";

    private static final String LOG_COLUMNS =
        "id, ip_address, endpoint, request_count, window_start, blocked_until, created_at, deleted, deleted_at, deleted_by";

    @Override
    public Long insertOrUpdate(RateLimitLog log) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, log.getIpAddress());
            ps.setString(2, log.getEndpoint());
            ps.setTimestamp(3, Timestamp.valueOf(log.getWindowStart()));
            if (log.getBlockedUntil() != null) ps.setTimestamp(4, Timestamp.valueOf(log.getBlockedUntil()));
            else ps.setNull(4, Types.TIMESTAMP);
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Upserting rate limit log failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error upserting rate limit log: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<RateLimitLog> findByIpAndEndpoint(String ipAddress, String endpoint) {
        String sql = "SELECT " + LOG_COLUMNS + " FROM rate_limit_logs WHERE ip_address = ? AND endpoint = ? AND deleted = false";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ipAddress);
            ps.setString(2, endpoint);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding rate limit log: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public boolean resetWindow(Long logId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(RESET_WINDOW)) {
            ps.setLong(1, logId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error resetting rate limit window: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean blockIp(Long logId, LocalDateTime blockedUntil) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BLOCK_IP)) {
            ps.setTimestamp(1, Timestamp.valueOf(blockedUntil));
            ps.setLong(2, logId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error blocking IP: {}", e.getMessage(), e);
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
            logger.error("Error purging old rate limit logs: {}", e.getMessage(), e);
            return 0;
        }
    }

    private RateLimitLog mapRow(ResultSet rs) throws SQLException {
        RateLimitLog log = new RateLimitLog();
        log.setId(rs.getLong("id"));
        log.setIpAddress(rs.getString("ip_address"));
        log.setEndpoint(rs.getString("endpoint"));
        log.setRequestCount(rs.getInt("request_count"));
        log.setWindowStart(rs.getTimestamp("window_start").toLocalDateTime());
        Timestamp blocked = rs.getTimestamp("blocked_until");
        log.setBlockedUntil(blocked != null ? blocked.toLocalDateTime() : null);
        log.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        log.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) log.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) log.setDeletedBy(deletedBy);
        return log;
    }
}
