package com.university.importexport;

import com.university.model.Student;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.OutputStream;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

public class ExcelExporter {

    private static final Logger logger = LoggerFactory.getLogger(ExcelExporter.class);

    public void export(List<Student> students, OutputStream outputStream) throws Exception {
        logger.info("Exporting {} students to Excel", students.size());

        SXSSFWorkbook workbook = new SXSSFWorkbook(100);
        workbook.setCompressTempFiles(true);
        SXSSFSheet sheet = workbook.createSheet("Students");   // use SXSSFSheet

        // Styles
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        CellStyle dateStyle = workbook.createCellStyle();
        CreationHelper createHelper = workbook.getCreationHelper();
        dateStyle.setDataFormat(createHelper.createDataFormat().getFormat("yyyy-mm-dd"));

        String[] columns = {"Reg No", "Full Name", "Gender", "DOB", "Email", "Phone",
                "Dept ID", "Campus ID", "Program", "Year", "GPA", "Status"};

        // Track columns for auto‑sizing BEFORE adding any data
        for (int i = 0; i < columns.length; i++) {
            sheet.trackColumnForAutoSizing(i);
        }

        // Header row
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(headerStyle);
        }

        // Data rows
        int rowIdx = 1;
        for (Student s : students) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(s.getRegistrationNumber());
            row.createCell(1).setCellValue(s.getFullName());
            row.createCell(2).setCellValue(s.getGender());
            Cell dobCell = row.createCell(3);
            if (s.getDob() != null) {
                Date date = Date.from(s.getDob().atStartOfDay(ZoneId.systemDefault()).toInstant());
                dobCell.setCellValue(date);
                dobCell.setCellStyle(dateStyle);
            }
            row.createCell(4).setCellValue(s.getEmail());
            row.createCell(5).setCellValue(s.getPhone());
            row.createCell(6).setCellValue(s.getDepartmentId() != null ? s.getDepartmentId().toString() : "");
            row.createCell(7).setCellValue(s.getCampusId() != null ? s.getCampusId().toString() : "");
            row.createCell(8).setCellValue(s.getProgram());
            row.createCell(9).setCellValue(s.getYear());
            row.createCell(10).setCellValue(s.getGpa());
            row.createCell(11).setCellValue(s.getStatus());
        }

        // Auto‑size columns after all data is written
        for (int i = 0; i < columns.length; i++) {
            sheet.autoSizeColumn(i);
        }

        workbook.write(outputStream);
        workbook.close();
        workbook.dispose();   // delete temp files
    }
}