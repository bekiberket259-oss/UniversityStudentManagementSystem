package com.university.archive;

import com.university.database.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Archives enrollment records that are older than a certain number of years.
 */
public class EnrollmentArchiveService {

    private static final Logger logger = LoggerFactory.getLogger(EnrollmentArchiveService.class);

    private static final String ARCHIVE_ENROLLMENTS_SQL =
        "INSERT INTO enrollments_archive (id, student_id, course_offering_id, enrollment_date, status, grade_id, created_at, updated_at) " +
        "SELECT e.id, e.student_id, e.course_offering_id, e.enrollment_date, e.status, e.grade_id, e.created_at, e.updated_at " +
        "FROM enrollments e JOIN course_offerings co ON e.course_offering_id = co.id " +
        "JOIN semesters s ON co.semester_id = s.id " +
        "WHERE s.end_date < NOW() - INTERVAL '10 years'";

    private static final String DELETE_ARCHIVED_ENROLLMENTS_SQL =
        "DELETE FROM enrollments USING enrollments e " +
        "JOIN course_offerings co ON e.course_offering_id = co.id " +
        "JOIN semesters s ON co.semester_id = s.id " +
        "WHERE s.end_date < NOW() - INTERVAL '10 years' AND enrollments.id = e.id";

    /**
     * Archives enrollments that are older than 10 years.
     *
     * @return number of enrollments archived
     */
    public int archiveOldEnrollments() {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int archivedCount;
            try (PreparedStatement ps = conn.prepareStatement(ARCHIVE_ENROLLMENTS_SQL)) {
                archivedCount = ps.executeUpdate();
                logger.info("Archived {} enrollment records.", archivedCount);
            }

            int deletedCount;
            try (PreparedStatement ps = conn.prepareStatement(DELETE_ARCHIVED_ENROLLMENTS_SQL)) {
                deletedCount = ps.executeUpdate();
                logger.info("Deleted {} archived enrollment records from main table.", deletedCount);
            }

            conn.commit();
            return archivedCount;
        } catch (SQLException e) {
            logger.error("Error archiving old enrollments", e);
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