package com.university.monitoring;

import com.university.rmi.RMIClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Checks whether the RMI client can reach the server.
 */
public class RMIHealthCheck {

    private static final Logger logger = LoggerFactory.getLogger(RMIHealthCheck.class);

    private RMIHealthCheck() {}

    public static boolean isUp() {
        try {
            RMIClient client = RMIClient.getInstance();
            return client.getStudentService() != null;   // any stub will do
        } catch (Exception e) {
            logger.warn("RMI health check failed", e);
            return false;
        }
    }
}