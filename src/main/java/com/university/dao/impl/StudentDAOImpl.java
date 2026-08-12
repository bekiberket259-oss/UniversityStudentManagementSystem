package com.university.dao.impl;

import com.university.dao.StudentDAO;
import com.university.database.DBConnection;
import com.university.model.Student;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StudentDAOImpl implements StudentDAO {

    private static final Logger logger = LoggerFactory.getLogger(StudentDAOImpl.class);

    private static final String STUDENT_COLUMNS =
        "id, registration_number, user_id, full_name, gender, dob, email, phone, " +
        "department_id, campus_id, program, year, gpa, status, photo_path, version, " +
        "created_at, updated_at, deleted, deleted_at, deleted_by";

    private static final String INSERT =
        "INSERT INTO students (registration_number, user_id, full_name, gender, dob, email, phone, " +
        "department_id, campus_id, program, year, gpa, status, photo_path, created_at, updated_at) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

    private static final String SELECT_BY_ID =
        "SELECT " + STUDENT_COLUMNS + " FROM students WHERE id = ? AND deleted = false";

    private static final String SELECT_BY_REG_NO =
        "SELECT " + STUDENT_COLUMNS + " FROM students WHERE registration_number = ? AND deleted = false";

    private static final String SELECT_BY_USER_ID =
        "SELECT " + STUDENT_COLUMNS + " FROM students WHERE user_id = ? AND deleted = false";

    private static final String SELECT_ALL =
        "SELECT " + STUDENT_COLUMNS + " FROM students WHERE deleted = false ORDER BY registration_number LIMIT ? OFFSET ?";

    private static final String COUNT_ALL = "SELECT COUNT(*) FROM students WHERE deleted = false";

    private static final String UPDATE =
        "UPDATE students SET full_name = ?, gender = ?, dob = ?, email = ?, phone = ?, " +
        "department_id = ?, campus_id = ?, program = ?, year = ?, status = ?, photo_path = ?, " +
        "version = version + 1, updated_at = NOW() " +
        "WHERE id = ? AND version = ? AND deleted = false";

    private static final String UPDATE_GPA = "UPDATE students SET gpa = ?, updated_at = NOW() WHERE id = ?";

    private static final String UPDATE_PHOTO_PATH =
        "UPDATE students SET photo_path = ?, updated_at = NOW() WHERE id = ? AND deleted = false";

    private static final String SOFT_DELETE =
        "UPDATE students SET deleted = true, deleted_at = NOW(), deleted_by = ?, status = 'INACTIVE' WHERE id = ?";

    private static final String HARD_DELETE = "DELETE FROM students WHERE id = ?";

    private static final String SELECT_BY_DEPT =
        "SELECT " + STUDENT_COLUMNS + " FROM students WHERE department_id = ? AND deleted = false LIMIT ? OFFSET ?";

    private static final String SELECT_BY_CAMPUS =
        "SELECT " + STUDENT_COLUMNS + " FROM students WHERE campus_id = ? AND deleted = false LIMIT ? OFFSET ?";

    private static final String SEARCH =
        "SELECT " + STUDENT_COLUMNS + " FROM students WHERE " +
        "(full_name ILIKE ? OR registration_number ILIKE ? OR email ILIKE ?) AND deleted = false " +
        "LIMIT ? OFFSET ?";

    private static final String AUTOCOMPLETE_SEARCH =
        "SELECT " + STUDENT_COLUMNS + " FROM students WHERE " +
        "(full_name ILIKE ? OR registration_number ILIKE ?) AND deleted = false " +
        "ORDER BY full_name LIMIT ?";

    private static final String COUNT_BY_STATUS =
        "SELECT COUNT(*) FROM students WHERE status = ? AND deleted = false";

    private static final String PASSED_COURSE_IDS =
        "SELECT DISTINCT co.course_id FROM enrollments e " +
        "JOIN course_offerings co ON e.course_offering_id = co.id " +
        "WHERE e.student_id = ? AND e.status = 'COMPLETED' AND e.deleted = false";

    // ---------- Public methods ----------

    @Override
    public Long insert(Student student) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            setStudentParameters(ps, student);
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating student failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting student: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public void batchInsert(List<Student> students, Connection conn) throws SQLException {
        String sql = "INSERT INTO students (registration_number, user_id, full_name, gender, dob, email, phone, " +
                     "department_id, campus_id, program, year, gpa, status, photo_path, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Student s : students) {
                setStudentParameters(ps, s);
                ps.addBatch();
            }
            ps.executeBatch();
        }
        logger.info("Batch inserted {} students.", students.size());
    }

    @Override
    public Optional<Student> findById(Long id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding student by id {}: {}", id, e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Student> findByRegistrationNumber(String regNumber) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_REG_NO)) {
            ps.setString(1, regNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding student by reg {}: {}", regNumber, e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Student> findByUserId(Long userId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_USER_ID)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding student by user id {}: {}", userId, e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Student> findAll(int page, int pageSize) {
        List<Student> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding all students: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public int countAll() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_ALL);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Error counting students: {}", e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public boolean update(Student student) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, student.getFullName());
            ps.setString(2, student.getGender());
            ps.setDate(3, java.sql.Date.valueOf(student.getDob()));
            ps.setString(4, student.getEmail());
            ps.setString(5, student.getPhone());
            ps.setLong(6, student.getDepartmentId());
            ps.setLong(7, student.getCampusId());
            ps.setString(8, student.getProgram());
            ps.setInt(9, student.getYear());
            ps.setString(10, student.getStatus());
            ps.setString(11, student.getPhotoPath());
            ps.setLong(12, student.getId());
            ps.setInt(13, student.getVersion());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new RuntimeException("Concurrent modification detected. Please reload and try again.");
            }
            return true;
        } catch (SQLException e) {
            logger.error("Error updating student: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean updateGpa(Long studentId, double newGpa) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_GPA)) {
            ps.setDouble(1, newGpa);
            ps.setLong(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating GPA for student {}: {}", studentId, e.getMessage(), e);
            return false;
        }
    }

    // ---------- NEW METHOD: update photo path only ----------
    @Override
    public boolean updatePhotoPath(Long studentId, String photoPath) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_PHOTO_PATH)) {
            ps.setString(1, photoPath);
            ps.setLong(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating photo path for student {}: {}", studentId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean softDelete(Long studentId, Long deletedBy) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SOFT_DELETE)) {
            ps.setLong(1, deletedBy);
            ps.setLong(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error soft deleting student: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean hardDelete(Long studentId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(HARD_DELETE)) {
            ps.setLong(1, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error hard deleting student: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public List<Student> findByDepartment(Long departmentId, int page, int pageSize) {
        List<Student> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_DEPT)) {
            ps.setLong(1, departmentId);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding students by dept: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Student> findByCampus(Long campusId, int page, int pageSize) {
        List<Student> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_CAMPUS)) {
            ps.setLong(1, campusId);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding students by campus: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Student> search(String keyword, int page, int pageSize) {
        List<Student> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SEARCH)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setInt(4, pageSize);
            ps.setInt(5, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error searching students: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Student> search(String query, int maxResults) {
        List<Student> list = new ArrayList<>();
        String pattern = "%" + query + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(AUTOCOMPLETE_SEARCH)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setInt(3, maxResults);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error in autocomplete search: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Set<Long> getPassedCourseIds(Long studentId) {
        Set<Long> ids = new HashSet<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(PASSED_COURSE_IDS)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getLong("course_id"));
            }
        } catch (SQLException e) {
            logger.error("Error getting passed courses for student {}", studentId, e);
        }
        return ids;
    }

    @Override
    public int countByStatus(String status) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_BY_STATUS)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Error counting students by status: {}", e.getMessage(), e);
        }
        return 0;
    }

    // ---------- Helper methods ----------
    private void setStudentParameters(PreparedStatement ps, Student s) throws SQLException {
        ps.setString(1, s.getRegistrationNumber());
        if (s.getUserId() != null) ps.setLong(2, s.getUserId());
        else ps.setNull(2, Types.BIGINT);
        ps.setString(3, s.getFullName());
        ps.setString(4, s.getGender());
        ps.setDate(5, java.sql.Date.valueOf(s.getDob()));
        ps.setString(6, s.getEmail());
        ps.setString(7, s.getPhone());
        ps.setLong(8, s.getDepartmentId());
        ps.setLong(9, s.getCampusId());
        ps.setString(10, s.getProgram());
        ps.setInt(11, s.getYear());
        ps.setDouble(12, s.getGpa());
        ps.setString(13, s.getStatus());
        ps.setString(14, s.getPhotoPath());
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getLong("id"));
        s.setRegistrationNumber(rs.getString("registration_number"));
        long userId = rs.getLong("user_id");
        if (!rs.wasNull()) s.setUserId(userId);
        s.setFullName(rs.getString("full_name"));
        s.setGender(rs.getString("gender"));
        s.setDob(rs.getDate("dob").toLocalDate());
        s.setEmail(rs.getString("email"));
        s.setPhone(rs.getString("phone"));
        s.setDepartmentId(rs.getLong("department_id"));
        s.setCampusId(rs.getLong("campus_id"));
        s.setProgram(rs.getString("program"));
        s.setYear(rs.getInt("year"));
        s.setGpa(rs.getDouble("gpa"));
        s.setStatus(rs.getString("status"));
        s.setPhotoPath(rs.getString("photo_path"));
        s.setVersion(rs.getInt("version"));
        s.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        s.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        s.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) s.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) s.setDeletedBy(deletedBy);
        return s;
    }
}