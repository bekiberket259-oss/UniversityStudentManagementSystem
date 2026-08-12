package com.university.service.impl;

import com.university.importexport.ExcelExporter;
import com.university.model.Student;
import com.university.model.User;
import com.university.service.ReportService;
import com.university.service.StudentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ReportServiceImpl implements ReportService {

    private static final Logger logger = LoggerFactory.getLogger(ReportServiceImpl.class);
    private static final String REPORT_DIR = System.getProperty("java.io.tmpdir") + "/usms_reports";

    private final StudentService studentService;
    private final ExcelExporter excelExporter;

    // In‑memory job tracking (for async)
    private final ConcurrentHashMap<String, String> jobStatusMap = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, String> jobFileMap = new ConcurrentHashMap<>();

    /** No‑arg constructor – uses default services. */
    public ReportServiceImpl() {
        this(new StudentServiceImpl());   // StudentServiceImpl has no‑arg constructor now
    }

    /** Full constructor for dependency injection. */
    public ReportServiceImpl(StudentService studentService) {
        this.studentService = studentService;
        this.excelExporter = new ExcelExporter();
        new File(REPORT_DIR).mkdirs();
    }

    @Override
    public String generateReport(String reportType, String format, User user) {
        if (reportType == null || format == null) {
            throw new IllegalArgumentException("reportType and format are required");
        }
        // Normalise inputs
        reportType = reportType.toUpperCase();
        format = format.toLowerCase();

        // For now, we only handle STUDENTS in EXCEL format thoroughly.
        // Extend with other services as they become available.
        switch (reportType) {
            case "STUDENTS":
                return generateStudentReport(format);
            case "GRADES":
            case "ATTENDANCE":
            case "ENROLLMENTS":
                // Placeholder – in a real system you'd call the respective service
                String filePath = REPORT_DIR + "/" + reportType.toLowerCase() + "_" + UUID.randomUUID() + "." + format;
                logger.info("Report type {} not yet fully implemented – returning placeholder path", reportType);
                return filePath;
            default:
                throw new IllegalArgumentException("Unknown report type: " + reportType);
        }
    }

    private String generateStudentReport(String format) {
        List<Student> students = studentService.getAllStudents(1, Integer.MAX_VALUE);
        String filePath = REPORT_DIR + "/students_" + UUID.randomUUID() + "." + format;
        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            if ("excel".equalsIgnoreCase(format)) {
                excelExporter.export(students, fos);
            } else if ("pdf".equalsIgnoreCase(format)) {
                // PDF generation would use JasperReports (not implemented in this example)
                throw new UnsupportedOperationException("PDF export not yet implemented");
            } else {
                throw new IllegalArgumentException("Unsupported format: " + format);
            }
        } catch (Exception e) {
            logger.error("Failed to generate student report", e);
            throw new RuntimeException("Report generation failed", e);
        }
        return Paths.get(filePath).toAbsolutePath().toString();
    }

    @Override
    public String exportReportAsync(String reportType, String format, User user) {
        String jobId = "REPORT-" + UUID.randomUUID();
        jobStatusMap.put(jobId, "QUEUED");
        new Thread(() -> {
            try {
                String path = generateReport(reportType, format, user);
                jobFileMap.put(jobId, path);
                jobStatusMap.put(jobId, "COMPLETED");
                logger.info("Async report job {} completed: {}", jobId, path);
            } catch (Exception e) {
                logger.error("Async report job {} failed", jobId, e);
                jobStatusMap.put(jobId, "FAILED");
            }
        }).start();
        return jobId;
    }

    @Override
    public String getJobStatus(String jobId) {
        return jobStatusMap.getOrDefault(jobId, "UNKNOWN");
    }

    @Override
    public String getReportFilePath(String jobId) {
        if ("COMPLETED".equals(jobStatusMap.get(jobId))) {
            return jobFileMap.get(jobId);
        }
        return null;
    }
}