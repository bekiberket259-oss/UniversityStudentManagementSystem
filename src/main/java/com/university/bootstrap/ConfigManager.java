package com.university.bootstrap;

import com.university.util.ConfigReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Properties;

/**
 * Singleton that loads environment‑specific properties.
 * Exposes only non‑secret configuration to the rest of the application.
 */
public class ConfigManager {

    private static final Logger logger = LoggerFactory.getLogger(ConfigManager.class);
    private static final ConfigManager INSTANCE = new ConfigManager();

    private String environment;
    private Properties emailProps;
    private Properties securityProps;

    private ConfigManager() {}

    public static ConfigManager getInstance() { return INSTANCE; }

    public void load() {
        environment = System.getenv("APP_ENV");
        if (environment == null || environment.isBlank()) {
            environment = "development";          // default
            logger.info("APP_ENV not set, using 'development'");
        }
        logger.info("Active environment: {}", environment);

        // Load properties from classpath – files named application-<env>.properties
        // For simplicity, we still load separate email.properties & security.properties,
        // but you could merge them into application-<env>.properties later.
        emailProps = ConfigReader.loadProperties("email.properties");
        securityProps = ConfigReader.loadProperties("security.properties");

        // DO NOT store secrets in ServletContext – they stay inside this object.
    }

    public String getEnvironment() { return environment; }

    public Properties getEmailProperties() { return new Properties(emailProps); }  // defensive copy
    public Properties getSecurityProperties() { return new Properties(securityProps); }
}