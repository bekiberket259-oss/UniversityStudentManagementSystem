package com.university.dao.impl;

import com.university.dao.SystemSettingsDAO;
import com.university.database.DBConnection;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SystemSettingsDAOImpl implements SystemSettingsDAO {

    private static final Logger logger = LoggerFactory.getLogger(SystemSettingsDAOImpl.class);

    @Override
    public Map<String, String> getAllSettings() {
        Map<String, String> settings = new HashMap<>();
        String sql = "SELECT setting_key, setting_value FROM system_settings";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                settings.put(rs.getString("setting_key"), rs.getString("setting_value"));
            }
        } catch (SQLException e) {
            logger.error("Error loading system settings", e);
        }
        return settings;
    }

    @Override
    public void setSetting(String key, String value) {
        String sql = "INSERT INTO system_settings (setting_key, setting_value) VALUES (?, ?) " +
                     "ON CONFLICT (setting_key) DO UPDATE SET setting_value = EXCLUDED.setting_value, updated_at = NOW()";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.setString(2, value);
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error saving setting '{}'", key, e);
        }
    }

    @Override
    public void replaceAllSettings(Map<String, String> newSettings) {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("DELETE FROM system_settings");
            }
            String insert = "INSERT INTO system_settings (setting_key, setting_value) VALUES (?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insert)) {
                for (Map.Entry<String, String> entry : newSettings.entrySet()) {
                    ps.setString(1, entry.getKey());
                    ps.setString(2, entry.getValue());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            conn.commit();
        } catch (SQLException e) {
            logger.error("Error replacing all settings", e);
        }
    }
}