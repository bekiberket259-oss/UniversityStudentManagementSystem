package com.university.dao.impl;

import com.university.dao.EmailTokenDAO;
import com.university.database.DBConnection;
import com.university.model.EmailToken;
import com.university.model.EmailToken.TokenType;

import java.sql.*;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JDBC implementation of {@link EmailTokenDAO}.
 */
public class EmailTokenDAOImpl implements EmailTokenDAO {

    private static final Logger logger = LoggerFactory.getLogger(EmailTokenDAOImpl.class);

    private static final String INSERT =
        "INSERT INTO email_tokens (user_id, token_hash, type, expires_at, used, created_at) VALUES (?, ?, CAST(? AS token_type), ?, false, NOW())";

    private static final String SELECT_BY_ID =
        "SELECT id, user_id, token_hash, type, expires_at, used, created_at, deleted, deleted_at, deleted_by FROM email_tokens WHERE id = ? AND deleted = false";

    private static final String SELECT_VALID_TOKEN =
        "SELECT ... FROM email_tokens WHERE user_id = ? AND type = CAST(? AS token_type) AND used = false AND expires_at > NOW() AND deleted = false ORDER BY created_at DESC LIMIT 1";

    private static final String MARK_AS_USED =
        "UPDATE email_tokens SET used = true WHERE id = ?";

    private static final String INVALIDATE_TOKENS =
        "UPDATE email_tokens SET used = true WHERE user_id = ? AND type = CAST(? AS token_type) AND used = false";

    private static final String DELETE_EXPIRED =
        "DELETE FROM email_tokens WHERE expires_at < NOW()";

    private static final String TOKEN_COLUMNS =
        "id, user_id, token_hash, type, expires_at, used, created_at, deleted, deleted_at, deleted_by";

    @Override
    public Long insert(EmailToken token) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, token.getUserId());
            ps.setString(2, token.getTokenHash());
            ps.setString(3, token.getType().name());
            ps.setTimestamp(4, Timestamp.valueOf(token.getExpiresAt()));
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating email token failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting email token: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<EmailToken> findById(Long id) {
        String sql = "SELECT " + TOKEN_COLUMNS + " FROM email_tokens WHERE id = ? AND deleted = false";
        return findSingle(sql, ps -> ps.setLong(1, id));
    }

    @Override
    public Optional<EmailToken> findValidToken(Long userId, TokenType type) {
        String sql = "SELECT " + TOKEN_COLUMNS + " FROM email_tokens WHERE user_id = ? AND type = CAST(? AS token_type) AND used = false AND expires_at > NOW() AND deleted = false ORDER BY created_at DESC LIMIT 1";
        return findSingle(sql, ps -> {
            ps.setLong(1, userId);
            ps.setString(2, type.name());
        });
    }

    @Override
    public boolean markAsUsed(Long tokenId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(MARK_AS_USED)) {
            ps.setLong(1, tokenId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error marking email token as used: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public int invalidateTokens(Long userId, TokenType type) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INVALIDATE_TOKENS)) {
            ps.setLong(1, userId);
            ps.setString(2, type.name());
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error invalidating email tokens: {}", e.getMessage(), e);
            return 0;
        }
    }

    @Override
    public int deleteExpiredTokens() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_EXPIRED)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error deleting expired email tokens: {}", e.getMessage(), e);
            return 0;
        }
    }

    private Optional<EmailToken> findSingle(String sql, PreparedStatementSetter setter) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.setParameters(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding single email token: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    private EmailToken mapRow(ResultSet rs) throws SQLException {
        EmailToken t = new EmailToken();
        t.setId(rs.getLong("id"));
        t.setUserId(rs.getLong("user_id"));
        t.setTokenHash(rs.getString("token_hash"));
        t.setType(TokenType.valueOf(rs.getString("type")));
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