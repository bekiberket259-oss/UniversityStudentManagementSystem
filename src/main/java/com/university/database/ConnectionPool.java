package com.university.database;

import com.university.util.ConfigReader;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages the HikariCP connection pool.
 * This class wraps HikariCP and provides convenient access to
 * connections, pool metrics, and graceful shutdown.
 */
public class ConnectionPool {

    private static final Logger logger = LoggerFactory.getLogger(ConnectionPool.class);
    private static HikariDataSource dataSource;
    private static volatile boolean initialized = false;

    // Private constructor – use getInstance()
    private ConnectionPool() {}

    /**
     * Initialises the pool using settings from database.properties.
     * Safe to call multiple times – only the first call does the work.
     */
    public static synchronized void init() {
        if (initialized) {
            logger.debug("Connection pool already initialized.");
            return;
        }

        logger.info("Initializing HikariCP connection pool...");
        Properties props = ConfigReader.loadProperties("database.properties");

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(ConfigReader.getRequiredProperty(props, "db.url"));
        config.setUsername(ConfigReader.getRequiredProperty(props, "db.username"));
        config.setPassword(ConfigReader.getRequiredProperty(props, "db.password"));

        config.setDriverClassName(
                ConfigReader.getProperty(props, "db.driver", "org.postgresql.Driver"));

        config.setMaximumPoolSize(
                Integer.parseInt(ConfigReader.getProperty(props, "db.pool.maxSize", "20")));
        config.setMinimumIdle(
                Integer.parseInt(ConfigReader.getProperty(props, "db.pool.minIdle", "5")));
        config.setIdleTimeout(
                Long.parseLong(ConfigReader.getProperty(props, "db.pool.idleTimeout", "300000")));
        config.setConnectionTimeout(
                Long.parseLong(ConfigReader.getProperty(props, "db.pool.connectionTimeout", "30000")));
        config.setMaxLifetime(
                Long.parseLong(ConfigReader.getProperty(props, "db.pool.maxLifetime", "1800000")));
        config.setLeakDetectionThreshold(
                Long.parseLong(ConfigReader.getProperty(props, "db.pool.leakDetectionThreshold", "60000")));

        config.setPoolName("UniUSMS-Pool");

        // Performance tweaks for PostgreSQL
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        config.addDataSourceProperty("useServerPrepStmts", "true");

        dataSource = new HikariDataSource(config);
        initialized = true;
        logger.info("HikariCP pool '{}' started (max={}, minIdle={})",
                config.getPoolName(), config.getMaximumPoolSize(), config.getMinimumIdle());
    }

    /**
     * Returns a database connection from the pool.
     *
     * @return a valid JDBC connection
     * @throws SQLException if a connection cannot be obtained
     */
    public static Connection getConnection() throws SQLException {
        if (!initialized) {
            init();
        }
        return dataSource.getConnection();
    }

    /**
     * @return the number of active connections currently in use
     */
    public static int getActiveConnections() {
        return dataSource != null ? dataSource.getHikariPoolMXBean().getActiveConnections() : 0;
    }

    /**
     * @return the number of idle connections waiting in the pool
     */
    public static int getIdleConnections() {
        return dataSource != null ? dataSource.getHikariPoolMXBean().getIdleConnections() : 0;
    }

    /**
     * @return the total number of connections that have been created
     */
    public static long getTotalConnections() {
        return dataSource != null ? dataSource.getHikariPoolMXBean().getTotalConnections() : 0;
    }

    /**
     * @return the number of threads waiting for a connection
     */
    public static int getPendingThreads() {
        return dataSource != null ? dataSource.getHikariPoolMXBean().getThreadsAwaitingConnection() : 0;
    }

    /**
     * Shuts down the pool. Call this during application shutdown.
     */
    public static void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            logger.info("Shutting down connection pool...");
            dataSource.close();
            initialized = false;
            logger.info("Connection pool shut down.");
        }
    }

    /**
     * Returns true if the pool has been initialized and is running.
     */
    public static boolean isInitialized() {
        return initialized;
    }
}