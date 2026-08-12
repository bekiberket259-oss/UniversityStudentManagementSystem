package com.university.importexport;

import com.university.dao.StudentDAO;
import com.university.database.DBConnection;
import com.university.model.Student;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Imports students from an Excel (.xlsx) file.
 * All dependencies are injected; the import runs in a single database transaction.
 */
public class ExcelImporter {

    private static final Logger logger = LoggerFactory.getLogger(ExcelImporter.class);
    private final StudentDAO studentDAO;
    private final DataValidator validator;
    private final DateTimeFormatter[] dateFormatters = {
            DateTimeFormatter.ISO_LOCAL_DATE,
            DateTimeFormatter.ofPattern("M/d/yyyy"),
            DateTimeFormatter.ofPattern("d/M/yyyy"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy")
    };

    public ExcelImporter(StudentDAO studentDAO, DataValidator validator) {
        this.studentDAO = studentDAO;
        this.validator = validator;
    }

    /**
     * Imports all rows from the Excel file. Returns a detailed ImportResult.
     * The entire import is wrapped in a transaction – all rows succeed or none are committed.
     */
    public ImportResult importFromExcel(InputStream inputStream) throws Exception {
        ImportResult result = new ImportResult();
        List<Student> batch = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter(); // modern POI way

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue;       // skip header
                if (isEmptyRow(row)) continue;            // skip empty rows

                try {
                    Student s = parseRow(row, formatter);
                    String error = validator.validate(s);
                    if (error != null) {
                        result.addFailure(new ImportError(row.getRowNum() + 1, error));
                        continue;
                    }
                    // Check duplicate registration
                    if (studentDAO.findByRegistrationNumber(s.getRegistrationNumber()).isPresent()) {
                        result.addFailure(new ImportError(row.getRowNum() + 1,
                                "Duplicate registration number: " + s.getRegistrationNumber()));
                        continue;
                    }
                    batch.add(s);
                } catch (Exception e) {
                    logger.error("Error parsing row {}", row.getRowNum(), e);
                    result.addFailure(new ImportError(row.getRowNum() + 1, "Parsing error: " + e.getMessage()));
                }
            }
        }

        // Insert valid records in a single transaction
        if (!batch.isEmpty()) {
            try (Connection conn = DBConnection.getConnection()) {
                conn.setAutoCommit(false);
                studentDAO.batchInsert(batch, conn);
                conn.commit();
                result.importedCount = batch.size();
            } catch (Exception e) {
                logger.error("Batch insert failed, rolling back", e);
                // Mark all as failed
                for (int i = 0; i < batch.size(); i++) {
                    result.addFailure(new ImportError(-1, "Transaction failed: " + e.getMessage()));
                }
                result.importedCount = 0;
                result.failedCount = batch.size();
            }
        }
        return result;
    }

    private Student parseRow(Row row, DataFormatter formatter) {
        Student s = new Student();
        s.setRegistrationNumber(getCellString(row, 0, formatter));
        s.setFullName(getCellString(row, 1, formatter));
        s.setGender(getCellString(row, 2, formatter));
        String dobStr = getCellString(row, 3, formatter);
        // Try to parse date using multiple formatters
        LocalDate dob = null;
        Cell dateCell = row.getCell(3);
        if (dateCell != null && DateUtil.isCellDateFormatted(dateCell)) {
            dob = dateCell.getLocalDateTimeCellValue().toLocalDate();
        } else if (dobStr != null && !dobStr.isEmpty()) {
            for (DateTimeFormatter fmt : dateFormatters) {
                try { dob = LocalDate.parse(dobStr, fmt); break; }
                catch (DateTimeParseException ignored) {}
            }
        }
        s.setDob(dob);
        s.setEmail(getCellString(row, 4, formatter));
        s.setPhone(getCellString(row, 5, formatter));
        String deptStr = getCellString(row, 6, formatter);
        s.setDepartmentId(deptStr.isEmpty() ? null : Long.parseLong(deptStr));
        String campusStr = getCellString(row, 7, formatter);
        s.setCampusId(campusStr.isEmpty() ? null : Long.parseLong(campusStr));
        s.setProgram(getCellString(row, 8, formatter));
        String yearStr = getCellString(row, 9, formatter);
        s.setYear(yearStr.isEmpty() ? 1 : Integer.parseInt(yearStr));
        s.setGpa(0.0);
        s.setStatus("ACTIVE");
        return s;
    }

    private String getCellString(Row row, int col, DataFormatter formatter) {
        Cell cell = row.getCell(col);
        return cell == null ? "" : formatter.formatCellValue(cell).trim();
    }

    private boolean isEmptyRow(Row row) {
        if (row == null) return true;
        for (int i = row.getFirstCellNum(); i < row.getLastCellNum(); i++) {
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() != CellType.BLANK
                    && !cell.toString().trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }
}