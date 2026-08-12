package com.university.rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Report generation with security token and async job tracking.
 */
public interface RemoteReportService extends Remote {

    String generateReport(String authToken, String reportType, String format) throws RemoteException;

    String exportReportAsync(String authToken, String reportType, String format) throws RemoteException;

    String getJobStatus(String authToken, String jobId) throws RemoteException;

    String getReportLocation(String authToken, String jobId) throws RemoteException;

    // Constants to avoid typos
    class ReportType {
        public static final String STUDENTS = "STUDENTS";
        public static final String GRADES = "GRADES";
        public static final String ATTENDANCE = "ATTENDANCE";
        public static final String ENROLLMENTS = "ENROLLMENTS";
    }

    class ReportFormat {
        public static final String PDF = "PDF";
        public static final String EXCEL = "EXCEL";
    }
}