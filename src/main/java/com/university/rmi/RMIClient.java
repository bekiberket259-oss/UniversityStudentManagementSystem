package com.university.rmi;

import com.university.util.ConfigReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Properties;

public class RMIClient {

    private static final Logger logger = LoggerFactory.getLogger(RMIClient.class);
    private static RMIClient instance;

    private String host;
    private int port;
    private RemoteStudentService studentService;
    private RemoteEnrollmentService enrollmentService;
    private RemoteReportService reportService;

    private RMIClient() {
        loadConfig();
        connect();
    }

    public static synchronized RMIClient getInstance() {
        if (instance == null) {
            instance = new RMIClient();
        }
        return instance;
    }

    private void loadConfig() {
        try {
            Properties props = ConfigReader.loadProperties("rmi.properties");
            host = props.getProperty("rmi.host", "localhost");
            port = Integer.parseInt(props.getProperty("rmi.port", "1099"));
        } catch (Exception e) {
            logger.warn("Could not load rmi.properties, using defaults");
            host = "localhost";
            port = 1099;
        }
    }

    private void connect() {
        try {
            Registry registry = LocateRegistry.getRegistry(host, port);
            studentService = (RemoteStudentService) registry.lookup("StudentService");
            enrollmentService = (RemoteEnrollmentService) registry.lookup("EnrollmentService");
            reportService = (RemoteReportService) registry.lookup("ReportService");
            logger.info("RMI client connected to {}:{}", host, port);
        } catch (Exception e) {
            logger.error("Failed to connect to RMI server", e);
        }
    }

    public RemoteStudentService getStudentService() { return studentService; }
    public RemoteEnrollmentService getEnrollmentService() { return enrollmentService; }
    public RemoteReportService getReportService() { return reportService; }
}