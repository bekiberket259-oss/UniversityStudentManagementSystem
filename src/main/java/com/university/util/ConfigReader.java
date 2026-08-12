package com.university.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Loads and caches property files. Supports environment variable substitution
 * and simple placeholder resolution (${key} within the same file).
 */
public final class ConfigReader {

    private static final Logger logger = LoggerFactory.getLogger(ConfigReader.class);
    private static final ConcurrentMap<String, Properties> CACHE = new ConcurrentHashMap<>();

    private ConfigReader() {}

    /**
     * Returns the properties for the given file name, loading them once.
     * Placeholders are resolved after loading.
     */
    public static Properties loadProperties(String fileName) {
        return CACHE.computeIfAbsent(fileName, ConfigReader::doLoad);
    }

    /**
     * Forces a reload of the properties for the given file.
     */
    public static Properties reload(String fileName) {
        CACHE.remove(fileName);
        return loadProperties(fileName);
    }

    private static Properties doLoad(String fileName) {
        Properties props = new Properties();
        try (InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream(fileName)) {
            if (input == null) {
                throw new IOException("Property file '" + fileName + "' not found on classpath");
            }
            props.load(input);
            resolvePlaceholders(props);
            logger.info("Loaded {} properties from {} ({} entries)", props.size(), fileName, props.size());
        } catch (IOException e) {
            logger.error("Failed to load {}", fileName, e);
            throw new RuntimeException("Could not load configuration file: " + fileName, e);
        }
        return props;
    }

    /**
     * Resolves ${key} placeholders using values from the same Properties
     * and from environment variables (System.getenv). If a variable is not
     * found, the placeholder is left unchanged.
     */
    public static void resolvePlaceholders(Properties props) {
        for (String key : props.stringPropertyNames()) {
            String value = props.getProperty(key);
            if (value == null) continue;

            StringBuilder sb = new StringBuilder();
            int idx = 0;
            while (idx < value.length()) {
                int start = value.indexOf("${", idx);
                if (start == -1) {
                    sb.append(value.substring(idx));
                    break;
                }
                sb.append(value, idx, start);
                int end = value.indexOf('}', start + 2);
                if (end == -1) {
                    sb.append(value.substring(start));
                    break;
                }
                String placeholderKey = value.substring(start + 2, end);
                String replacement = props.getProperty(placeholderKey);
                if (replacement == null) {
                    // try environment variable
                    replacement = System.getenv(placeholderKey);
                }
                sb.append(replacement != null ? replacement : "${" + placeholderKey + "}");
                idx = end + 1;
            }
            props.setProperty(key, sb.toString());
        }
    }

    // ---------- convenient property accessors ----------

    public static String getRequiredProperty(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Required property '" + key + "' is missing");
        }
        return value.trim();
    }

    public static String getProperty(Properties props, String key, String defaultValue) {
        String value = props.getProperty(key);
        return (value != null) ? value.trim() : defaultValue.trim();
    }
}