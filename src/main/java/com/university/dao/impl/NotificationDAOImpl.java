package com.university.dao.impl;

import com.university.dao.NotificationDAO;
import com.university.database.DBConnection;
import com.university.model.Notification;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NotificationDAOImpl implements NotificationDAO {

    private static final Logger logger = LoggerFactory.getLogger(NotificationDAOImpl.class);

    @Override
    public List<Notification> findByUser(Long userId, String filter, int page, int pageSize) {
        List<Notification> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id, recipient_id, sender_name, message_preview, full_message, " +
                "is_read, created_at, read_at, deleted FROM notifications " +
                "WHERE recipient_id = ? AND deleted = false"
        );
        if ("unread".equals(filter)) {
            sql.append(" AND is_read = false");
        } else if ("read".equals(filter)) {
            sql.append(" AND is_read = true");
        }
        sql.append(" ORDER BY created_at DESC LIMIT ? OFFSET ?");

        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setLong(1, userId);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error loading notifications for user {}", userId, e);
        }
        return list;
    }

    @Override
    public long countByUser(Long userId, String filter) {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM notifications WHERE recipient_id = ? AND deleted = false"
        );
        if ("unread".equals(filter)) {
            sql.append(" AND is_read = false");
        } else if ("read".equals(filter)) {
            sql.append(" AND is_read = true");
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setLong(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getLong(1);
        } catch (SQLException e) {
            logger.error("Error counting notifications", e);
        }
        return 0;
    }

    @Override
    public Notification findById(Long id) {
        String sql = "SELECT * FROM notifications WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            logger.error("Error finding notification {}", id, e);
        }
        return null;
    }

    @Override
    public boolean markAsRead(Long notificationId, Long userId) {
        String sql = "UPDATE notifications SET is_read = true, read_at = NOW() WHERE id = ? AND recipient_id = ?";
        return update(sql, notificationId, userId);
    }

    @Override
    public boolean markAllAsRead(Long userId) {
        String sql = "UPDATE notifications SET is_read = true, read_at = NOW() WHERE recipient_id = ? AND is_read = false";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error marking all read for user {}", userId, e);
            return false;
        }
    }

    @Override
    public boolean softDelete(Long notificationId, Long userId) {
        String sql = "UPDATE notifications SET deleted = true WHERE id = ? AND recipient_id = ?";
        return update(sql, notificationId, userId);
    }

    @Override
    public long countUnread(Long userId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE recipient_id = ? AND is_read = false AND deleted = false";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getLong(1);
        } catch (SQLException e) {
            logger.error("Error counting unread", e);
        }
        return 0;
    }

    // ---------- helper ----------
    private boolean update(String sql, Long notificationId, Long userId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, notificationId);
            ps.setLong(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Notification update failed", e);
            return false;
        }
    }

    private Notification mapRow(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setId(rs.getLong("id"));
        n.setRecipientId(rs.getLong("recipient_id"));
        n.setSenderName(rs.getString("sender_name"));
        n.setMessagePreview(rs.getString("message_preview"));
        n.setFullMessage(rs.getString("full_message"));
        n.setRead(rs.getBoolean("is_read"));
        n.setCreatedAt(rs.getTimestamp("created_at"));
        n.setReadAt(rs.getTimestamp("read_at"));
        n.setDeleted(rs.getBoolean("deleted"));
        return n;
    }
    @Override
public void bulkInsert(List<Notification> notifications) {
    String sql = "INSERT INTO notifications (recipient_id, sender_name, message_preview, full_message, is_read, created_at) " +
                 "VALUES (?, ?, ?, ?, false, NOW())";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        for (Notification n : notifications) {
            ps.setLong(1, n.getRecipientId());
            ps.setString(2, n.getSenderName());
            ps.setString(3, n.getMessagePreview());
            ps.setString(4, n.getFullMessage());
            ps.addBatch();
        }
        ps.executeBatch();
    } catch (SQLException e) {
        logger.error("Bulk insert of notifications failed", e);
        throw new RuntimeException("Failed to send notifications", e);
    }
}
}