package com.university.archive;

import com.university.database.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Archives old student records (graduated/inactive for many years)
 * by moving them to archive tables.
 */
public class StudentArchiveService {

    private static final Logger logger = LoggerFactory.getLogger(StudentArchiveService.class);

    private static final String ARCHIVE_STUDENTS_SQL =
        "INSERT INTO students_archive (id, registration_number, user_id, full_name, gender, dob, email, phone, " +
        "department_id, campus_id, program, year, gpa, status, photo_path, created_at, updated_at) " +
        "SELECT id, registration_number, user_id, full_name, gender, dob, email, phone, " +
        "department_id, campus_id, program, year, gpa, status, photo_path, created_at, updated_at " +
        "FROM students WHERE status = 'INACTIVE' AND updated_at < NOW() - INTERVAL '5 years'";

    private static final String DELETE_ARCHIVED_STUDENTS_SQL =
        "DELETE FROM students WHERE status = 'INACTIVE' AND updated_at < NOW() - INTERVAL '5 years'";

    /**
     * Archives students who have been inactive for more than 5 years.
     *
     * @return number of students archived (and deleted)
     */
    public int archiveOldStudents() {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Copy to archive table
            int archivedCount;
            try (PreparedStatement ps = conn.prepareStatement(ARCHIVE_STUDENTS_SQL)) {
                archivedCount = ps.executeUpdate();
                logger.info("Archived {} student records to students_archive.", archivedCount);
            }

            // Delete from main table
            int deletedCount = 0;
            try (PreparedStatement ps = conn.prepareStatement(DELETE_ARCHIVED_STUDENTS_SQL)) {
                deletedCount = ps.executeUpdate();
                logger.info("Deleted {} archived student records from main table.", deletedCount);
            }

            conn.commit();
            return archivedCount;  // or deletedCount, they should be equal
        } catch (SQLException e) {
            logger.error("Error archiving old students", e);
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            }
            return 0;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException e) { /* ignore */ }
                try { conn.close(); } catch (SQLException e) { /* ignore */ }
            }
        }
    }
}