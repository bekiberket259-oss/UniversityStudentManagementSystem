package com.university.dao.impl;

import com.university.dao.PasswordResetTokenDAO;
import com.university.database.DBConnection;
import com.university.model.PasswordResetToken;

import java.sql.*;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JDBC implementation of {@link PasswordResetTokenDAO}.
 */
public class PasswordResetTokenDAOImpl implements PasswordResetTokenDAO {

    private static final Logger logger = LoggerFactory.getLogger(PasswordResetTokenDAOImpl.class);

    private static final String INSERT =
        "INSERT INTO password_reset_tokens (user_id, token_hash, expires_at, used, created_at) VALUES (?, ?, ?, false, NOW())";

    private static final String SELECT_BY_ID =
        "SELECT id, user_id, token_hash, expires_at, used, created_at, deleted, deleted_at, deleted_by FROM password_reset_tokens WHERE id = ? AND deleted = false";

    private static final String SELECT_VALID_BY_USER =
        "SELECT ... FROM password_reset_tokens WHERE user_id = ? AND used = false AND expires_at > NOW() AND deleted = false ORDER BY created_at DESC LIMIT 1";

    private static final String MARK_AS_USED =
        "UPDATE password_reset_tokens SET used = true WHERE id = ?";

    private static final String INVALIDATE_ALL =
        "UPDATE password_reset_tokens SET used = true WHERE user_id = ? AND used = false";

    private static final String DELETE_EXPIRED =
        "DELETE FROM password_reset_tokens WHERE expires_at < NOW()";

    private static final String TOKEN_COLUMNS =
        "id, user_id, token_hash, expires_at, used, created_at, deleted, deleted_at, deleted_by";

    @Override
    public Long insert(PasswordResetToken token) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, token.getUserId());
            ps.setString(2, token.getTokenHash());
            ps.setTimestamp(3, Timestamp.valueOf(token.getExpiresAt()));
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating password reset token failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting password reset token: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<PasswordResetToken> findById(Long id) {
        String sql = "SELECT " + TOKEN_COLUMNS + " FROM password_reset_tokens WHERE id = ? AND deleted = false";
        return findSingle(sql, ps -> ps.setLong(1, id));
    }

    @Override
    public Optional<PasswordResetToken> findValidTokenByUserId(Long userId) {
        String sql = "SELECT " + TOKEN_COLUMNS + " FROM password_reset_tokens WHERE user_id = ? AND used = false AND expires_at > NOW() AND deleted = false ORDER BY created_at DESC LIMIT 1";
        return findSingle(sql, ps -> ps.setLong(1, userId));
    }

    @Override
    public boolean markAsUsed(Long tokenId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(MARK_AS_USED)) {
            ps.setLong(1, tokenId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error marking token as used: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public int invalidateAllForUser(Long userId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INVALIDATE_ALL)) {
            ps.setLong(1, userId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error invalidating tokens for user: {}", e.getMessage(), e);
            return 0;
        }
    }

    @Override
    public int deleteExpiredTokens() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_EXPIRED)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error deleting expired tokens: {}", e.getMessage(), e);
            return 0;
        }
    }

    private Optional<PasswordResetToken> findSingle(String sql, PreparedStatementSetter setter) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.setParameters(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding single token: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    private PasswordResetToken mapRow(ResultSet rs) throws SQLException {
        PasswordResetToken t = new PasswordResetToken();
        t.setId(rs.getLong("id"));
        t.setUserId(rs.getLong("user_id"));
        t.setTokenHash(rs.getString("token_hash"));
        t.setExpiresAt(rs.getTimestamp("expires_at").toLocalDateTime());
        t.setUsed(rs.getBoolean("used"));
        t.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        t.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) t.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) t.setDeletedBy(deletedBy);
        return t;
    }

    @FunctionalInterface
    private interface PreparedStatementSetter {
        void setParameters(PreparedStatement ps) throws SQLException;
    }
}