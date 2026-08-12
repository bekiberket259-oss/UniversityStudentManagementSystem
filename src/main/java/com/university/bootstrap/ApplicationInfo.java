package com.university.bootstrap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Prints banner and application version information on startup.
 */
public class ApplicationInfo {

    private static final Logger logger = LoggerFactory.getLogger(ApplicationInfo.class);

    public static void printBanner() {
        logger.info("============================================");
        logger.info(" University Student Management System");
        logger.info(" Version : 1.0.0");
        logger.info(" Java    : {}", System.getProperty("java.version"));
        logger.info(" Tomcat  : {}", System.getProperty("catalina.base"));
        logger.info(" DB      : PostgreSQL (via HikariCP)");
        logger.info("============================================");
    }
}