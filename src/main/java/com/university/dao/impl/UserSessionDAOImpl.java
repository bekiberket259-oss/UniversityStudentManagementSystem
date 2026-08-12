package com.university.dao.impl;

import com.university.dao.UserSessionDAO;
import com.university.database.DBConnection;
import com.university.model.UserSession;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JDBC implementation of {@link UserSessionDAO}.
 */
public class UserSessionDAOImpl implements UserSessionDAO {

    private static final Logger logger = LoggerFactory.getLogger(UserSessionDAOImpl.class);

    private static final String INSERT =
        "INSERT INTO user_sessions (user_id, session_id, created_at, last_accessed_at, expired_at, active) " +
        "VALUES (?, ?, NOW(), NOW(), NULL, true)";

    private static final String SELECT_BY_ID =
        "SELECT id, user_id, session_id, created_at, last_accessed_at, expired_at, active, deleted, deleted_at, deleted_by " +
        "FROM user_sessions WHERE id = ? AND deleted = false";

    private static final String SELECT_ACTIVE_BY_USER =
        "SELECT ... FROM user_sessions WHERE user_id = ? AND active = true AND deleted = false";

    private static final String UPDATE_LAST_ACCESSED =
        "UPDATE user_sessions SET last_accessed_at = NOW() WHERE id = ? AND deleted = false";

    private static final String EXPIRE_SESSION =
        "UPDATE user_sessions SET active = false, expired_at = NOW() WHERE id = ? AND deleted = false";

    private static final String EXPIRE_ALL_FOR_USER =
        "UPDATE user_sessions SET active = false, expired_at = NOW() WHERE user_id = ? AND active = true AND deleted = false";

    private static final String SOFT_DELETE =
        "UPDATE user_sessions SET deleted = true, deleted_at = NOW(), deleted_by = ? WHERE id = ?";

    private static final String PURGE_EXPIRED =
        "DELETE FROM user_sessions WHERE active = false AND expired_at < NOW() - INTERVAL '1 hour'";

    private static final String SESSION_COLUMNS =
        "id, user_id, session_id, created_at, last_accessed_at, expired_at, active, deleted, deleted_at, deleted_by";

    @Override
    public Long insert(UserSession session) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, session.getUserId());
            ps.setString(2, session.getSessionId());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating user session failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting user session: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<UserSession> findById(Long id) {
        String sql = "SELECT " + SESSION_COLUMNS + " FROM user_sessions WHERE id = ? AND deleted = false";
        return findSingle(sql, ps -> ps.setLong(1, id));
    }

    @Override
    public List<UserSession> findActiveByUserId(Long userId) {
        List<UserSession> list = new ArrayList<>();
        String sql = "SELECT " + SESSION_COLUMNS + " FROM user_sessions WHERE user_id = ? AND active = true AND deleted = false";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding active sessions for user: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean updateLastAccessed(Long sessionId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_LAST_ACCESSED)) {
            ps.setLong(1, sessionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating last accessed: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean expireSession(Long sessionId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(EXPIRE_SESSION)) {
            ps.setLong(1, sessionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error expiring session: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public int expireAllForUser(Long userId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(EXPIRE_ALL_FOR_USER)) {
            ps.setLong(1, userId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error expiring all sessions for user: {}", e.getMessage(), e);
            return 0;
        }
    }

    @Override
    public boolean softDelete(Long sessionId, Long deletedBy) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SOFT_DELETE)) {
            ps.setLong(1, deletedBy);
            ps.setLong(2, sessionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error soft deleting user session: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public int purgeExpiredSessions() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(PURGE_EXPIRED)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error purging expired sessions: {}", e.getMessage(), e);
            return 0;
        }
    }

    private Optional<UserSession> findSingle(String sql, PreparedStatementSetter setter) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.setParameters(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding single user session: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    private UserSession mapRow(ResultSet rs) throws SQLException {
        UserSession s = new UserSession();
        s.setId(rs.getLong("id"));
        s.setUserId(rs.getLong("user_id"));
        s.setSessionId(rs.getString("session_id"));
        s.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        s.setLastAccessedAt(rs.getTimestamp("last_accessed_at").toLocalDateTime());
        Timestamp expired = rs.getTimestamp("expired_at");
        s.setExpiredAt(expired != null ? expired.toLocalDateTime() : null);
        s.setActive(rs.getBoolean("active"));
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