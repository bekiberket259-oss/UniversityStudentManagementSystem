package com.university.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * Initialises the database schema by reading and executing an SQL script
 * from the classpath. The script file (university_management.sql) must be
 * placed in src/main/resources.
 *
 * <p>This class can be called once at application startup to guarantee
 * that all required tables, indexes, and constraints exist.</p>
 *
 * <p>Usage example:
 * <pre>
 *   DatabaseInitializer.initialize();
 * </pre>
 * or in AppStartupListener:
 * <pre>
 *   try { DatabaseInitializer.initialize(); } catch (Exception e) { ... }
 * </pre>
 */
public class DatabaseInitializer {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);
    private static final String SCRIPT_PATH = "university_management.sql";

    /**
     * Reads the SQL script from the classpath and executes it.
     * A failure during script execution will roll back all previously executed
     * statements (if the DB supports transactional DDL, which PostgreSQL does).
     */
    public static void initialize() throws Exception {
        logger.info("Starting database schema initialization...");

        // Load the SQL file from resources
        String sql;
        try (InputStream is = DatabaseInitializer.class.getClassLoader().getResourceAsStream(SCRIPT_PATH)) {
            if (is == null) {
                throw new IllegalStateException("Database script not found: " + SCRIPT_PATH);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                sql = reader.lines().collect(Collectors.joining("\n"));
            }
        }

        if (sql.isBlank()) {
            logger.warn("SQL script is empty – nothing to execute.");
            return;
        }

        // Execute the entire script inside a single transaction
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (Statement stmt = conn.createStatement()) {
                // PostgreSQL can execute multiple statements in one call;
                // we split on ';' just in case some drivers need separate executes.
                // For simplicity, we execute the whole script at once (PG JDBC supports this).
                stmt.execute(sql);
                conn.commit();
                logger.info("Database schema successfully initialised.");
            } catch (SQLException e) {
                conn.rollback();
                logger.error("Failed to execute database script – rolled back.", e);
                throw e;
            }
        }
    }
}