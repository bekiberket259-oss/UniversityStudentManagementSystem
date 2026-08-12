package com.university.importexport;

import com.university.dao.DepartmentDAO;
import com.university.dao.CampusDAO;
import com.university.model.Student;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Validates student data before import. Checks required fields,
 * formats, and referential integrity (department/campus exist).
 */
public class DataValidator {

    private final DepartmentDAO departmentDAO;
    private final CampusDAO campusDAO;

    public DataValidator(DepartmentDAO departmentDAO, CampusDAO campusDAO) {
        this.departmentDAO = departmentDAO;
        this.campusDAO = campusDAO;
    }

    /**
     * Validates a single Student object. Returns an error message or null if valid.
     */
    public String validate(Student s) {
        if (isEmpty(s.getRegistrationNumber())) return "Registration number required";
        if (isEmpty(s.getFullName())) return "Full name required";
        if (isEmpty(s.getEmail())) return "Email required";
        if (isEmpty(s.getStatus())) return "Status required";
        if (s.getDob() == null) return "Date of birth required";
        if (s.getDepartmentId() == null || !departmentExists(s.getDepartmentId()))
            return "Invalid department ID";
        if (s.getCampusId() == null || !campusExists(s.getCampusId()))
            return "Invalid campus ID";
        if (s.getYear() < 1 || s.getYear() > 10) return "Year must be 1-10";
        return null;
    }

    private boolean isEmpty(String str) { return str == null || str.trim().isEmpty(); }
    private boolean departmentExists(Long id) {
        try { return departmentDAO.findById(id).isPresent(); } catch (Exception e) { return false; }
    }
    private boolean campusExists(Long id) {
        try { return campusDAO.findById(id).isPresent(); } catch (Exception e) { return false; }
    }

    // Optional: date parsing helper
    public LocalDate parseDate(String dateStr, DateTimeFormatter... formatters) {
        for (DateTimeFormatter fmt : formatters) {
            try { return LocalDate.parse(dateStr, fmt); }
            catch (DateTimeParseException ignored) { }
        }
        return null;
    }
}