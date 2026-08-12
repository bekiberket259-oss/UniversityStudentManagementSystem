package com.university.dao.impl;

import com.university.dao.AttendanceDAO;
import com.university.database.DBConnection;
import com.university.model.Attendance;
import com.university.model.Attendance.Status;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AttendanceDAOImpl implements AttendanceDAO {

    private static final Logger logger = LoggerFactory.getLogger(AttendanceDAOImpl.class);

    private static final String ATTENDANCE_COLUMNS =
        "id, student_id, course_offering_id, date, status, remarks, created_at, updated_at, deleted, deleted_at, deleted_by";

    private static final String INSERT =
        "INSERT INTO attendance (student_id, course_offering_id, date, status, remarks, created_at, updated_at) " +
        "VALUES (?, ?, ?, CAST(? AS attendance_status), ?, NOW(), NOW())";

    private static final String SELECT_BY_ID =
        "SELECT " + ATTENDANCE_COLUMNS + " FROM attendance WHERE id = ? AND deleted = false";

    private static final String SELECT_BY_STUDENT_OFFERING =
        "SELECT " + ATTENDANCE_COLUMNS + " FROM attendance WHERE student_id = ? AND course_offering_id = ? AND deleted = false ORDER BY date";

    private static final String SELECT_BY_OFFERING_DATE =
        "SELECT " + ATTENDANCE_COLUMNS + " FROM attendance WHERE course_offering_id = ? AND date = ? AND deleted = false";

    private static final String UPDATE =
        "UPDATE attendance SET status = CAST(? AS attendance_status), remarks = ?, updated_at = NOW() WHERE id = ? AND deleted = false";

    private static final String SOFT_DELETE =
        "UPDATE attendance SET deleted = true, deleted_at = NOW(), deleted_by = ? WHERE id = ?";

    private static final String HARD_DELETE = "DELETE FROM attendance WHERE id = ?";

    private static final String GET_ATTENDANCE_PERCENTAGE =
        "SELECT (COUNT(CASE WHEN status = 'PRESENT' THEN 1 END) * 100.0 / NULLIF(COUNT(*), 0)) FROM attendance WHERE student_id = ? AND course_offering_id = ? AND deleted = false";

    private static final String COUNT_PRESENT =
        "SELECT COUNT(*) FROM attendance WHERE student_id = ? AND course_offering_id = ? AND status = 'PRESENT' AND deleted = false";

    private static final String COUNT_TOTAL_RECORDS_FOR_OFFERING =
        "SELECT COUNT(*) FROM attendance WHERE course_offering_id = ? AND deleted = false";

    private static final String SELECT_ALL =
        "SELECT " + ATTENDANCE_COLUMNS + " FROM attendance WHERE deleted = false ORDER BY date DESC LIMIT ? OFFSET ?";

    private static final String COUNT_ALL =
        "SELECT COUNT(*) FROM attendance WHERE deleted = false";

    @Override
    public Long insert(Attendance attendance) {
        try (Connection conn = DBConnection.getConnection()) {
            return insert(attendance, conn);
        } catch (SQLException e) {
            logger.error("Error inserting attendance: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Long insert(Attendance attendance, Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, attendance.getStudentId());
            ps.setLong(2, attendance.getCourseOfferingId());
            ps.setDate(3, Date.valueOf(attendance.getDate()));
            ps.setString(4, attendance.getStatus().name());
            ps.setString(5, attendance.getRemarks());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating attendance record failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        }
    }

    @Override
    public Optional<Attendance> findById(Long id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding attendance by id {}: {}", id, e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Attendance> findByStudentAndOffering(Long studentId, Long courseOfferingId) {
        List<Attendance> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_STUDENT_OFFERING)) {
            ps.setLong(1, studentId);
            ps.setLong(2, courseOfferingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding attendance by student & offering: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Attendance> findByOfferingAndDate(Long courseOfferingId, LocalDate date) {
        List<Attendance> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_OFFERING_DATE)) {
            ps.setLong(1, courseOfferingId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding attendance by offering & date: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean update(Attendance attendance) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, attendance.getStatus().name());
            ps.setString(2, attendance.getRemarks());
            ps.setLong(3, attendance.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating attendance: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean softDelete(Long attendanceId, Long deletedBy) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SOFT_DELETE)) {
            ps.setLong(1, deletedBy);
            ps.setLong(2, attendanceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error soft deleting attendance: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean hardDelete(Long attendanceId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(HARD_DELETE)) {
            ps.setLong(1, attendanceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error hard deleting attendance: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public double getAttendancePercentage(Long studentId, Long courseOfferingId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(GET_ATTENDANCE_PERCENTAGE)) {
            ps.setLong(1, studentId);
            ps.setLong(2, courseOfferingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double val = rs.getDouble(1);
                    return rs.wasNull() ? 0.0 : val;
                }
            }
        } catch (SQLException e) {
            logger.error("Error calculating attendance percentage: {}", e.getMessage(), e);
        }
        return 0.0;
    }

    @Override
    public int countPresentDays(Long studentId, Long courseOfferingId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_PRESENT)) {
            ps.setLong(1, studentId);
            ps.setLong(2, courseOfferingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Error counting present days: {}", e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public int countTotalRecordsForOffering(Long courseOfferingId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_TOTAL_RECORDS_FOR_OFFERING)) {
            if (courseOfferingId != null) {
                ps.setLong(1, courseOfferingId);
            } else {
                return (int) countAll();
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Error counting total records for offering: {}", e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public List<Attendance> findAll(int page, int pageSize) {
        List<Attendance> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding all attendance records: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public long countAll() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_ALL);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getLong(1);
        } catch (SQLException e) {
            logger.error("Error counting all attendance records: {}", e.getMessage(), e);
        }
        return 0;
    }

    // ---------- Row mapper ----------
    private Attendance mapRow(ResultSet rs) throws SQLException {
        Attendance a = new Attendance();
        a.setId(rs.getLong("id"));
        a.setStudentId(rs.getLong("student_id"));
        a.setCourseOfferingId(rs.getLong("course_offering_id"));
        a.setDate(rs.getDate("date").toLocalDate());
        a.setStatus(Status.valueOf(rs.getString("status")));
        a.setRemarks(rs.getString("remarks"));
        a.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        a.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        a.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) a.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) a.setDeletedBy(deletedBy);
        return a;
    }
}