package com.university.database;

import com.university.util.ConfigReader;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Manages the HikariCP connection pool for PostgreSQL.
 * Configuration is loaded from {@code database.properties} on the classpath.
 */
public class DBConnection {

    private static final Logger logger = LoggerFactory.getLogger(DBConnection.class);
    private static HikariDataSource dataSource;
    private static volatile boolean initialized = false;

    // Private constructor to prevent instantiation
    private DBConnection() {
    }

    /**
     * Initializes the connection pool if not already done.
     * This method is idempotent and thread-safe.
     */
    public static synchronized void init() {
        if (initialized) {
            return;
        }
        try {
            Properties props = ConfigReader.loadProperties("database.properties");
            // Optional placeholder resolution (e.g., if using ${env} variables)
            ConfigReader.resolvePlaceholders(props);

            HikariConfig config = new HikariConfig();

            // Required properties
            config.setJdbcUrl(ConfigReader.getRequiredProperty(props, "db.url"));
            config.setUsername(ConfigReader.getRequiredProperty(props, "db.username"));
            config.setPassword(ConfigReader.getRequiredProperty(props, "db.password"));

            // Optional tuning parameters with sensible defaults
            config.setDriverClassName(
                ConfigReader.getProperty(props, "db.driver", "org.postgresql.Driver")
            );
            config.setMaximumPoolSize(
                Integer.parseInt(ConfigReader.getProperty(props, "db.pool.maxSize", "20"))
            );
            config.setMinimumIdle(
                Integer.parseInt(ConfigReader.getProperty(props, "db.pool.minIdle", "5"))
            );
            config.setIdleTimeout(
                Long.parseLong(ConfigReader.getProperty(props, "db.pool.idleTimeout", "300000")) // 5 min
            );
            config.setConnectionTimeout(
                Long.parseLong(ConfigReader.getProperty(props, "db.pool.connectionTimeout", "30000")) // 30 sec
            );
            config.setMaxLifetime(
                Long.parseLong(ConfigReader.getProperty(props, "db.pool.maxLifetime", "1800000")) // 30 min
            );
            config.setLeakDetectionThreshold(
                Long.parseLong(ConfigReader.getProperty(props, "db.pool.leakDetectionThreshold", "60000")) // 1 min
            );
            config.setPoolName("UniversityUSMS-HikariPool");

            // PostgreSQL performance optimizations
            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            config.addDataSourceProperty("useServerPrepStmts", "true");
            config.addDataSourceProperty("ApplicationName", "UniversityUSMS");

            dataSource = new HikariDataSource(config);
            initialized = true;
            logger.info("HikariCP connection pool initialized successfully");
        } catch (Exception e) {
            logger.error("Failed to initialize database connection pool", e);
            throw new RuntimeException("Database initialization failed", e);
        }
    }

    /**
     * Obtains a database connection from the pool.
     *
     * @return a JDBC connection
     * @throws SQLException if a connection cannot be obtained
     */
    public static Connection getConnection() throws SQLException {
        if (!initialized) {
            init();
        }
        return dataSource.getConnection();
    }

    /**
     * Returns the underlying HikariDataSource (for monitoring).
     */
    public static HikariDataSource getDataSource() {
        if (!initialized) {
            init();
        }
        return dataSource;
    }

    /**
     * Shuts down the connection pool gracefully. Should be called at application shutdown.
     */
    public static void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("HikariCP connection pool shut down");
        }
    }
}