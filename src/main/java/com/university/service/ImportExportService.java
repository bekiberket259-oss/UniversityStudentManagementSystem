package com.university.service;

import com.university.importexport.ImportResult;
import com.university.model.Student;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

/**
 * Handles bulk import and export of data (students, courses, etc.).
 */
public interface ImportExportService {

    /**
     * Imports students from an Excel input stream.
     * @return a result containing success/failure counts and error details.
     */
    ImportResult importStudentsFromExcel(InputStream inputStream) throws Exception;

    /**
     * Imports students from a CSV input stream.
     * @return import result with detailed errors.
     */
    ImportResult importStudentsFromCsv(InputStream inputStream) throws Exception;

    /**
     * Exports a list of students to an Excel file and writes it to the output stream.
     * @param students     the student list to export
     * @param outputStream the stream to write the workbook to (e.g., response.getOutputStream())
     */
    void exportStudentsToExcel(List<Student> students, OutputStream outputStream) throws Exception;

    /**
     * Exports students to a CSV file and writes it to the output stream.
     */
    void exportStudentsToCsv(List<Student> students, OutputStream outputStream) throws Exception;
}