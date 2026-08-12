package com.university.dao.impl;

import com.university.dao.UserDAO;
import com.university.database.DBConnection;
import com.university.model.User;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JDBC implementation of {@link UserDAO}.
 * Uses HikariCP connection pool via {@link DBConnection}.
 */
public class UserDAOImpl implements UserDAO {

    private static final Logger logger = LoggerFactory.getLogger(UserDAOImpl.class);

    private static final String INSERT_SQL =
        "INSERT INTO users (username, password_hash, email, role, failed_attempts, account_locked, last_login, totp_secret, created_at, updated_at) " +
        "VALUES (?, ?, ?, ?, 0, false, NULL, ?, NOW(), NOW())";

    private static final String SELECT_BY_ID =
        "SELECT id, username, password_hash, email, role, failed_attempts, account_locked, last_login, totp_secret, created_at, updated_at, deleted, deleted_at, deleted_by " +
        "FROM users WHERE id = ? AND deleted = false";

    private static final String SELECT_BY_USERNAME =
        "SELECT id, username, password_hash, email, role, failed_attempts, account_locked, last_login, totp_secret, created_at, updated_at, deleted, deleted_at, deleted_by " +
        "FROM users WHERE username = ? AND deleted = false";

    private static final String SELECT_BY_EMAIL =
        "SELECT id, username, password_hash, email, role, failed_attempts, account_locked, last_login, totp_secret, created_at, updated_at, deleted, deleted_at, deleted_by " +
        "FROM users WHERE email = ? AND deleted = false";

    private static final String SELECT_ALL =
        "SELECT id, username, password_hash, email, role, failed_attempts, account_locked, last_login, totp_secret, created_at, updated_at, deleted, deleted_at, deleted_by " +
        "FROM users WHERE deleted = false ORDER BY username LIMIT ? OFFSET ?";

    private static final String COUNT_ALL =
        "SELECT COUNT(*) FROM users WHERE deleted = false";

    private static final String UPDATE =
        "UPDATE users SET username = ?, email = ?, role = ?, updated_at = NOW() WHERE id = ? AND deleted = false";

    private static final String UPDATE_PASSWORD =
        "UPDATE users SET password_hash = ?, updated_at = NOW() WHERE id = ?";

    private static final String RECORD_FAILED_LOGIN =
        "UPDATE users SET failed_attempts = failed_attempts + 1, " +
        "account_locked = CASE WHEN failed_attempts + 1 >= ? THEN true ELSE false END, " +
        "updated_at = NOW() WHERE id = ?";

    private static final String RESET_FAILED_LOGINS =
        "UPDATE users SET failed_attempts = 0, account_locked = false, updated_at = NOW() WHERE id = ?";

    private static final String UPDATE_LAST_LOGIN =
        "UPDATE users SET last_login = NOW() WHERE id = ?";

    private static final String SOFT_DELETE =
        "UPDATE users SET deleted = true, deleted_at = NOW(), deleted_by = ? WHERE id = ?";

    private static final String HARD_DELETE = "DELETE FROM users WHERE id = ?";

    private static final String SELECT_BY_ROLE =
        "SELECT id, username, password_hash, email, role, failed_attempts, account_locked, last_login, totp_secret, created_at, updated_at, deleted, deleted_at, deleted_by " +
        "FROM users WHERE role = ? AND deleted = false ORDER BY username";

    private static final String SEARCH =
        "SELECT id, username, password_hash, email, role, failed_attempts, account_locked, last_login, totp_secret, created_at, updated_at, deleted, deleted_at, deleted_by " +
        "FROM users WHERE (username ILIKE ? OR email ILIKE ?) AND deleted = false ORDER BY username LIMIT ? OFFSET ?";

    @Override
    public Long insert(User user) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getTotpSecret());   // can be null

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating user failed, no rows affected.");
            }

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getLong(1);
                } else {
                    throw new SQLException("Creating user failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            logger.error("Error inserting user: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<User> findById(Long id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding user by id {}: {}", id, e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_USERNAME)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding user by username {}: {}", username, e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_EMAIL)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding user by email {}: {}", email, e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<User> findAll(int page, int pageSize) {
        List<User> users = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding all users: {}", e.getMessage(), e);
        }
        return users;
    }

    @Override
    public int countAll() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_ALL);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Error counting users: {}", e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public boolean update(User user) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getRole());
            ps.setLong(4, user.getId());
            int affected = ps.executeUpdate();
            return affected > 0;
        } catch (SQLException e) {
            logger.error("Error updating user: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean updatePassword(Long userId, String newPasswordHash) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_PASSWORD)) {
            ps.setString(1, newPasswordHash);
            ps.setLong(2, userId);
            int affected = ps.executeUpdate();
            return affected > 0;
        } catch (SQLException e) {
            logger.error("Error updating password for user {}: {}", userId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean recordFailedLogin(Long userId, int maxAttempts) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(RECORD_FAILED_LOGIN)) {
            ps.setInt(1, maxAttempts);
            ps.setLong(2, userId);
            int affected = ps.executeUpdate();
            if (affected == 0) return false;

            // Check if account is now locked
            User user = findById(userId).orElse(null);
            return user != null && user.isAccountLocked();
        } catch (SQLException e) {
            logger.error("Error recording failed login for user {}: {}", userId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public void resetFailedLogins(Long userId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(RESET_FAILED_LOGINS)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error resetting failed logins for user {}: {}", userId, e.getMessage(), e);
        }
    }

    @Override
    public void updateLastLogin(Long userId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_LAST_LOGIN)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error updating last login for user {}: {}", userId, e.getMessage(), e);
        }
    }

    @Override
    public boolean softDelete(Long userId, Long deletedBy) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SOFT_DELETE)) {
            ps.setLong(1, deletedBy);
            ps.setLong(2, userId);
            int affected = ps.executeUpdate();
            return affected > 0;
        } catch (SQLException e) {
            logger.error("Error soft deleting user {}: {}", userId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean hardDelete(Long userId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(HARD_DELETE)) {
            ps.setLong(1, userId);
            int affected = ps.executeUpdate();
            return affected > 0;
        } catch (SQLException e) {
            logger.error("Error hard deleting user {}: {}", userId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public List<User> findByRole(String role) {
        List<User> users = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ROLE)) {
            ps.setString(1, role);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding users by role {}: {}", role, e.getMessage(), e);
        }
        return users;
    }

    @Override
    public List<User> search(String keyword, int page, int pageSize) {
        List<User> users = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SEARCH)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setInt(3, pageSize);
            ps.setInt(4, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error searching users with '{}': {}", keyword, e.getMessage(), e);
        }
        return users;
    }

    // ---------- Helper: map ResultSet row to User object ----------
    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setEmail(rs.getString("email"));
        user.setRole(rs.getString("role"));
        user.setFailedAttempts(rs.getInt("failed_attempts"));
        user.setAccountLocked(rs.getBoolean("account_locked"));
        Timestamp lastLogin = rs.getTimestamp("last_login");
        if (lastLogin != null) user.setLastLogin(lastLogin.toLocalDateTime());
        user.setTotpSecret(rs.getString("totp_secret"));
        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        user.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        user.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) user.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) user.setDeletedBy(deletedBy);
        return user;
    }
    @Override
public boolean existsById(Long id) {
    String sql = "SELECT COUNT(*) FROM users WHERE id = ? AND deleted = false";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setLong(1, id);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) return rs.getInt(1) > 0;
    } catch (SQLException e) { /* log */ }
    return false;
}
private static final String DISABLE_TWO_FACTOR =
    "UPDATE users SET totp_secret = NULL, totp_enabled = false, updated_at = NOW() WHERE id = ?";

@Override
public void disableTwoFactor(Long userId) {
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(DISABLE_TWO_FACTOR)) {
        ps.setLong(1, userId);
        ps.executeUpdate();
    } catch (SQLException e) {
        logger.error("Error disabling 2FA for user {}", userId, e);
    }
}
}