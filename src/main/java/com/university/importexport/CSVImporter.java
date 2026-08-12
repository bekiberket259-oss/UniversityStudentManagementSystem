package com.university.importexport;

import com.university.dao.StudentDAO;
import com.university.database.DBConnection;
import com.university.model.Student;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Imports students from a CSV file using Apache Commons CSV.
 * Relies on the same DataValidator and batch insert logic.
 */
public class CSVImporter {

    private static final Logger logger = LoggerFactory.getLogger(CSVImporter.class);
    private final StudentDAO studentDAO;
    private final DataValidator validator;
    private final DateTimeFormatter[] dateFormatters = {
            DateTimeFormatter.ISO_LOCAL_DATE,
            DateTimeFormatter.ofPattern("M/d/yyyy"),
            DateTimeFormatter.ofPattern("d/M/yyyy")
    };

    public CSVImporter(StudentDAO studentDAO, DataValidator validator) {
        this.studentDAO = studentDAO;
        this.validator = validator;
    }

    /**
     * Imports from a CSV input stream. The CSV must have a header row.
     * Expected columns: RegistrationNumber,FullName,Gender,DOB,Email,Phone,DepartmentId,CampusId,Program,Year
     */
    public ImportResult importFromCsv(InputStream inputStream) throws Exception {
        ImportResult result = new ImportResult();
        List<Student> batch = new ArrayList<>();

        try (Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT
                     .withFirstRecordAsHeader()
                     .withIgnoreHeaderCase()
                     .withTrim()
                     .parse(reader)) {

            for (CSVRecord record : parser) {
                int rowNum = (int) record.getRecordNumber(); // 1-based
                try {
                    Student s = mapRecord(record);
                    String error = validator.validate(s);
                    if (error != null) {
                        result.addFailure(new ImportError(rowNum, error));
                        continue;
                    }
                    if (studentDAO.findByRegistrationNumber(s.getRegistrationNumber()).isPresent()) {
                        result.addFailure(new ImportError(rowNum,
                                "Duplicate registration number: " + s.getRegistrationNumber()));
                        continue;
                    }
                    batch.add(s);
                } catch (Exception e) {
                    logger.error("Error at record {}", rowNum, e);
                    result.addFailure(new ImportError(rowNum, "Parse error: " + e.getMessage()));
                }
            }
        }

        if (!batch.isEmpty()) {
            try (Connection conn = DBConnection.getConnection()) {
                conn.setAutoCommit(false);
                studentDAO.batchInsert(batch, conn);
                conn.commit();
                result.importedCount = batch.size();
            } catch (Exception e) {
                logger.error("Batch insert failed, rolling back", e);
                for (int i = 0; i < batch.size(); i++) {
                    result.addFailure(new ImportError(-1, "Transaction failed: " + e.getMessage()));
                }
                result.importedCount = 0;
                result.failedCount = batch.size();
            }
        }
        return result;
    }

    private Student mapRecord(CSVRecord record) {
        Student s = new Student();
        s.setRegistrationNumber(record.get("RegistrationNumber"));
        s.setFullName(record.get("FullName"));
        s.setGender(record.get("Gender"));
        String dobStr = record.get("DOB");
        LocalDate dob = null;
        if (dobStr != null && !dobStr.isEmpty()) {
            for (DateTimeFormatter fmt : dateFormatters) {
                try { dob = LocalDate.parse(dobStr, fmt); break; }
                catch (DateTimeParseException ignored) {}
            }
        }
        s.setDob(dob);
        s.setEmail(record.get("Email"));
        s.setPhone(record.get("Phone"));
        String deptStr = record.get("DepartmentId");
        s.setDepartmentId(deptStr.isEmpty() ? null : Long.parseLong(deptStr));
        String campusStr = record.get("CampusId");
        s.setCampusId(campusStr.isEmpty() ? null : Long.parseLong(campusStr));
        s.setProgram(record.get("Program"));
        String yearStr = record.get("Year");
        s.setYear(yearStr.isEmpty() ? 1 : Integer.parseInt(yearStr));
        s.setGpa(0.0);
        s.setStatus("ACTIVE");
        return s;
    }
}