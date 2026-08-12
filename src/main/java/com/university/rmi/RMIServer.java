package com.university.rmi;

import com.university.service.StudentService;
import com.university.service.EnrollmentService;
import com.university.service.ReportService;
import com.university.service.impl.StudentServiceImpl;
import com.university.service.impl.EnrollmentServiceImpl;
import com.university.service.impl.ReportServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RMIServer {

    private static final Logger logger = LoggerFactory.getLogger(RMIServer.class);
    private static final int DEFAULT_PORT = 1099;

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        }

        try {
            Registry registry = LocateRegistry.createRegistry(port);
            logger.info("RMI registry started on port {}", port);

            StudentService studentService = new StudentServiceImpl();
            EnrollmentService enrollmentService = new EnrollmentServiceImpl();
            ReportService reportService = new ReportServiceImpl();
            SecurityTokenValidator tokenValidator = new SecurityTokenValidatorImpl();

            RemoteStudentServiceImpl studentRemote = new RemoteStudentServiceImpl(studentService, tokenValidator);
            registry.rebind("StudentService", studentRemote);

            RemoteEnrollmentServiceImpl enrollmentRemote = new RemoteEnrollmentServiceImpl(enrollmentService, tokenValidator);
            registry.rebind("EnrollmentService", enrollmentRemote);

            RemoteReportServiceImpl reportRemote = new RemoteReportServiceImpl(reportService, tokenValidator);
            registry.rebind("ReportService", reportRemote);

            logger.info("Secure RMI services bound. Server ready.");

            synchronized (RMIServer.class) {
                RMIServer.class.wait();
            }
        } catch (Exception e) {
            logger.error("RMI server failed", e);
        }
    }
}