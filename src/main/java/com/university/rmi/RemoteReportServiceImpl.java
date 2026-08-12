package com.university.rmi;

import com.university.service.ReportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.ConcurrentHashMap;

public class RemoteReportServiceImpl extends UnicastRemoteObject implements RemoteReportService {

    private static final Logger logger = LoggerFactory.getLogger(RemoteReportServiceImpl.class);
    private final transient ReportService reportService;
    private final transient SecurityTokenValidator tokenValidator;
    private final transient ConcurrentHashMap<String, String> jobStatusMap = new ConcurrentHashMap<>();
    private final transient ConcurrentHashMap<String, String> jobFileMap = new ConcurrentHashMap<>();

    public RemoteReportServiceImpl(ReportService reportService, SecurityTokenValidator tokenValidator)
            throws RemoteException {
        super();
        this.reportService = reportService;
        this.tokenValidator = tokenValidator;
    }

    private void validateToken(String token) throws RemoteException {
        if (token == null || !tokenValidator.isValid(token)) {
            logger.warn("Invalid report token");
            throw new RemoteException("Unauthorized");
        }
    }

    @Override
    public String generateReport(String authToken, String reportType, String format) throws RemoteException {
        validateToken(authToken);
        logger.info("Remote generateReport: type={}, format={}", reportType, format);
        try {
            // The real ReportService should return a file path
            return reportService.generateReport(reportType, format, null); // null user for system
        } catch (Exception e) {
            throw new RemoteException("Report generation failed", e);
        }
    }

    @Override
    public String exportReportAsync(String authToken, String reportType, String format) throws RemoteException {
        validateToken(authToken);
        String jobId = "JOB-" + System.currentTimeMillis();
        jobStatusMap.put(jobId, "QUEUED");
        new Thread(() -> {
            try {
                String filePath = reportService.generateReport(reportType, format, null);
                jobFileMap.put(jobId, filePath);
                jobStatusMap.put(jobId, "COMPLETED");
            } catch (Exception e) {
                logger.error("Async report failed", e);
                jobStatusMap.put(jobId, "FAILED");
            }
        }).start();
        logger.info("Queued async report, jobId={}", jobId);
        return jobId;
    }

    @Override
    public String getJobStatus(String authToken, String jobId) throws RemoteException {
        validateToken(authToken);
        return jobStatusMap.getOrDefault(jobId, "UNKNOWN");
    }

    @Override
    public String getReportLocation(String authToken, String jobId) throws RemoteException {
        validateToken(authToken);
        if ("COMPLETED".equals(jobStatusMap.get(jobId))) {
            return jobFileMap.get(jobId);
        }
        return null;
    }
}