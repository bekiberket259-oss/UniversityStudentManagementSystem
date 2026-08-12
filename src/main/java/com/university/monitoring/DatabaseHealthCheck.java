package com.university.monitoring;

import com.university.database.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;

/**
 * Checks database connectivity by obtaining and closing a connection.
 */
public class DatabaseHealthCheck {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseHealthCheck.class);

    private DatabaseHealthCheck() {}

    public static boolean isUp() {
        try (Connection conn = DBConnection.getConnection()) {
            // If we can get a connection, DB is reachable
            return !conn.isClosed();
        } catch (Exception e) {
            logger.error("Database health check failed", e);
            return false;
        }
    }
}