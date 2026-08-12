package com.university.async;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * A background task that generates a report (e.g., student list, enrollment stats)
 * and stores the file on disk.
 */
public class ReportTask implements Runnable {

    private static final Logger logger = LoggerFactory.getLogger(ReportTask.class);

    private final String reportType;    // e.g., "student_list", "enrollment_summary"
    private final String outputPath;    // directory where the file will be saved

    /**
     * @param reportType the type of report (used in the file name)
     * @param outputPath the folder where the generated file should be placed
     */
    public ReportTask(String reportType, String outputPath) {
        this.reportType = reportType;
        this.outputPath = outputPath;
    }

    @Override
    public void run() {
        try {
            logger.info("Starting report generation: {}", reportType);
            // Simulate a heavy process (in a real scenario, use DAOs to fetch data and export to PDF/Excel)
            Thread.sleep(5000); // placeholder for actual report generation logic

            // Generate a dummy file (or call ExportUtil / JasperReports)
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = reportType + "_" + timestamp + ".txt"; // or .pdf/.xlsx
            File file = new File(outputPath, fileName);
            Files.createDirectories(Paths.get(outputPath));
            Files.writeString(file.toPath(), "Report generated at " + LocalDateTime.now() + "\nPlaceholder content.");

            logger.info("Report {} generated successfully: {}", reportType, file.getAbsolutePath());
        } catch (Exception e) {
            logger.error("Error generating report {}", reportType, e);
        }
    }
}