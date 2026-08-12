package com.university.service;

import com.university.model.User;

/**
 * Generates and exports reports (PDF, Excel).
 */
public interface ReportService {

    /**
     * Generates a report synchronously and returns a file path.
     * @param reportType "students", "grades", "attendance", "enrollments"
     * @param format "pdf" or "excel"
     * @param user the requesting user (may be used for permission checks)
     * @return the absolute path of the generated file
     */
    String generateReport(String reportType, String format, User user);

    /**
     * Queues a report for asynchronous generation and returns a job ID.
     */
    String exportReportAsync(String reportType, String format, User user);

    /**
     * Returns the status of an async job (e.g., "QUEUED", "COMPLETED", "FAILED").
     */
    String getJobStatus(String jobId);

    /**
     * Returns the file path of a completed async job.
     */
    String getReportFilePath(String jobId);
}