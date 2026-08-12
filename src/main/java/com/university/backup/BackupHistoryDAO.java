package com.university.backup;

import com.university.database.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;

/**
 * Persists backup history records to the database.
 */
public class BackupHistoryDAO {

    private static final Logger logger = LoggerFactory.getLogger(BackupHistoryDAO.class);

    private static final String INSERT =
        "INSERT INTO backup_history (backup_type, file_name, file_size, checksum, status, error_msg, created_at) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?)";

    public void save(BackupRecord record) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT)) {
            ps.setString(1, record.getBackupType());
            ps.setString(2, record.getFileName());
            ps.setLong(3, record.getFileSize());
            ps.setString(4, record.getChecksum());
            ps.setString(5, record.getStatus());
            ps.setString(6, record.getErrorMsg());
            ps.setTimestamp(7, Timestamp.valueOf(record.getTimestamp()));
            ps.executeUpdate();
        } catch (SQLException e) {
            // Logging failure shouldn't break the main flow
            logger.error("Failed to save backup history", e);
        }
    }
}