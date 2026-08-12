package com.university.backup;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Properties;

/**
 * Parses a PostgreSQL JDBC URL into host, port, database name.
 */
public class JdbcUrlParser {

    private static final Logger logger = LoggerFactory.getLogger(JdbcUrlParser.class);

    public static class DbInfo {
        public final String host;
        public final int port;
        public final String dbName;

        DbInfo(String host, int port, String dbName) {
            this.host = host;
            this.port = port;
            this.dbName = dbName;
        }
    }

    public static DbInfo parse(String jdbcUrl) {
        // Expected format: jdbc:postgresql://host:port/database?params
        String uriStr = jdbcUrl.replace("jdbc:postgresql://", "");
        // If no "//", then it's a simple jdbc:postgresql:database (rare)
        if (!jdbcUrl.contains("//")) {
            // format: jdbc:postgresql:database
            String dbName = jdbcUrl.substring(jdbcUrl.lastIndexOf(':') + 1);
            return new DbInfo("localhost", 5432, dbName);
        }
        // Now we have host:port/dbname?params
        // Prepend // to make it a valid URI: //host:port/dbname?params
        try {
            URI uri = new URI("//" + uriStr);
            String host = uri.getHost();
            int port = uri.getPort();
            if (port == -1) port = 5432;
            String path = uri.getPath();
            if (path != null && path.startsWith("/")) {
                path = path.substring(1);
            }
            String dbName = path;
            if (dbName == null || dbName.isEmpty()) {
                dbName = "postgres";
            }
            return new DbInfo(host, port, dbName);
        } catch (URISyntaxException e) {
            logger.error("Invalid JDBC URL: {}", jdbcUrl, e);
            throw new RuntimeException("Cannot parse JDBC URL", e);
        }
    }
}