package com.university.dao.impl;

import com.university.dao.CourseDAO;
import com.university.database.DBConnection;
import com.university.model.Course;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CourseDAOImpl implements CourseDAO {

    private static final Logger logger = LoggerFactory.getLogger(CourseDAOImpl.class);

    // Updated column list – includes version
    private static final String COURSE_COLUMNS =
        "id, code, title, credits, department_id, capacity, instructor_id, " +
        "academic_term_id, active, description, syllabus_url, version, " +
        "created_at, updated_at, deleted, deleted_at, deleted_by";

    // INSERT – now includes version = 0
    private static final String INSERT =
        "INSERT INTO courses (code, title, credits, department_id, capacity, instructor_id, " +
        "academic_term_id, active, description, syllabus_url, version, created_at, updated_at) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, NOW(), NOW())";

    private static final String SELECT_BY_ID =
        "SELECT " + COURSE_COLUMNS + " FROM courses WHERE id = ? AND deleted = false";

    private static final String SELECT_BY_CODE =
        "SELECT " + COURSE_COLUMNS + " FROM courses WHERE code = ? AND deleted = false";

    private static final String SELECT_ALL =
        "SELECT " + COURSE_COLUMNS + " FROM courses WHERE deleted = false ORDER BY code LIMIT ? OFFSET ?";

    private static final String COUNT_ALL = "SELECT COUNT(*) FROM courses WHERE deleted = false";

    // UPDATE – now with optimistic locking
    private static final String UPDATE =
        "UPDATE courses SET code = ?, title = ?, credits = ?, department_id = ?, capacity = ?, " +
        "instructor_id = ?, academic_term_id = ?, active = ?, description = ?, syllabus_url = ?, " +
        "version = version + 1, updated_at = NOW() " +
        "WHERE id = ? AND version = ? AND deleted = false";

    private static final String SOFT_DELETE =
        "UPDATE courses SET deleted = true, deleted_at = NOW(), deleted_by = ? WHERE id = ?";

    private static final String HARD_DELETE = "DELETE FROM courses WHERE id = ?";

    private static final String SELECT_BY_DEPT =
        "SELECT " + COURSE_COLUMNS + " FROM courses WHERE department_id = ? AND deleted = false LIMIT ? OFFSET ?";

    private static final String SELECT_BY_INSTRUCTOR =
        "SELECT " + COURSE_COLUMNS + " FROM courses WHERE instructor_id = ? AND deleted = false";

    private static final String SEARCH =
        "SELECT " + COURSE_COLUMNS + " FROM courses WHERE (code ILIKE ? OR title ILIKE ?) AND deleted = false LIMIT ? OFFSET ?";

    private static final String UPDATE_CAPACITY =
        "UPDATE courses SET capacity = ?, updated_at = NOW() WHERE id = ? AND deleted = false";

    private static final String EXISTS_BY_CODE =
        "SELECT COUNT(*) FROM courses WHERE code = ? AND deleted = false";

    // New: batch fetch by IDs
    private static final String SELECT_BY_IDS =
        "SELECT " + COURSE_COLUMNS + " FROM courses WHERE id = ANY(?) AND deleted = false";

    // Prerequisites query
    private static final String FIND_PREREQUISITES =
        "SELECT course_id, prereq_course_id FROM course_prerequisites WHERE course_id = ANY(?)";

    // ---------- Existing methods unchanged ----------

    @Override
    public Long insert(Course course) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, course.getCode());
            ps.setString(2, course.getTitle());
            ps.setBigDecimal(3, course.getCredits());
            ps.setLong(4, course.getDepartmentId());
            ps.setInt(5, course.getCapacity());
            if (course.getInstructorId() != null) ps.setLong(6, course.getInstructorId());
            else ps.setNull(6, Types.BIGINT);
            if (course.getAcademicTermId() != null) ps.setLong(7, course.getAcademicTermId());
            else ps.setNull(7, Types.BIGINT);
            ps.setBoolean(8, course.isActive());
            if (course.getDescription() != null) ps.setString(9, course.getDescription());
            else ps.setNull(9, Types.VARCHAR);
            if (course.getSyllabusUrl() != null) ps.setString(10, course.getSyllabusUrl());
            else ps.setNull(10, Types.VARCHAR);

            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating course failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting course: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Course> findById(Long id) {
        return findSingle(SELECT_BY_ID, ps -> ps.setLong(1, id));
    }

    @Override
    public Optional<Course> findByCode(String code) {
        return findSingle(SELECT_BY_CODE, ps -> ps.setString(1, code));
    }

    @Override
    public List<Course> findAll(int page, int pageSize) {
        List<Course> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding all courses: {}", e.getMessage(), e);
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
            logger.error("Error counting courses: {}", e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public boolean update(Course course) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {

            ps.setString(1, course.getCode());
            ps.setString(2, course.getTitle());
            ps.setBigDecimal(3, course.getCredits());
            ps.setLong(4, course.getDepartmentId());
            ps.setInt(5, course.getCapacity());
            if (course.getInstructorId() != null) ps.setLong(6, course.getInstructorId());
            else ps.setNull(6, Types.BIGINT);
            if (course.getAcademicTermId() != null) ps.setLong(7, course.getAcademicTermId());
            else ps.setNull(7, Types.BIGINT);
            ps.setBoolean(8, course.isActive());
            if (course.getDescription() != null) ps.setString(9, course.getDescription());
            else ps.setNull(9, Types.VARCHAR);
            if (course.getSyllabusUrl() != null) ps.setString(10, course.getSyllabusUrl());
            else ps.setNull(10, Types.VARCHAR);
            // WHERE clause parameters: id and version
            ps.setLong(11, course.getId());
            ps.setInt(12, course.getVersion());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new RuntimeException("Concurrent modification detected. Please reload and try again.");
            }
            return true;
        } catch (SQLException e) {
            logger.error("Error updating course: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean softDelete(Long courseId, Long deletedBy) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SOFT_DELETE)) {
            ps.setLong(1, deletedBy);
            ps.setLong(2, courseId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error soft deleting course: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean hardDelete(Long courseId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(HARD_DELETE)) {
            ps.setLong(1, courseId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error hard deleting course: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public List<Course> findByDepartment(Long departmentId, int page, int pageSize) {
        List<Course> list = new ArrayList<>();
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
            logger.error("Error finding courses by dept: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Course> findByInstructor(Long instructorId) {
        List<Course> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_INSTRUCTOR)) {
            ps.setLong(1, instructorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding courses by instructor: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Course> search(String keyword, int page, int pageSize) {
        List<Course> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SEARCH)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setInt(3, pageSize);
            ps.setInt(4, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error searching courses: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean updateCapacity(Long courseId, int newCapacity) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_CAPACITY)) {
            ps.setInt(1, newCapacity);
            ps.setLong(2, courseId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating capacity: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean existsByCode(String code) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(EXISTS_BY_CODE)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("Error checking course existence: {}", e.getMessage(), e);
        }
        return false;
    }

    // ---------- NEW METHODS ----------

    @Override
    public Map<Long, Course> findByIds(List<Long> courseIds) {
        Map<Long, Course> result = new HashMap<>();
        if (courseIds.isEmpty()) return result;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_IDS)) {
            Array array = conn.createArrayOf("bigint", courseIds.toArray());
            ps.setArray(1, array);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Course c = mapRow(rs);
                    result.put(c.getId(), c);
                }
            }
        } catch (SQLException e) {
            logger.error("Error fetching courses by IDs", e);
        }
        return result;
    }

    @Override
    public Map<Long, List<Long>> findPrerequisitesForCourses(Set<Long> courseIds) {
        Map<Long, List<Long>> result = new HashMap<>();
        if (courseIds.isEmpty()) return result;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_PREREQUISITES)) {
            Array array = conn.createArrayOf("bigint", courseIds.toArray());
            ps.setArray(1, array);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Long courseId = rs.getLong("course_id");
                    Long prereqId = rs.getLong("prereq_course_id");
                    result.computeIfAbsent(courseId, k -> new ArrayList<>()).add(prereqId);
                }
            }
        } catch (SQLException e) {
            logger.error("Error fetching prerequisites", e);
        }
        return result;
    }

    // ---------- Helper methods ----------
    private Optional<Course> findSingle(String sql, PreparedStatementSetter setter) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.setParameters(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error in findSingle: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    private Course mapRow(ResultSet rs) throws SQLException {
        Course c = new Course();
        c.setId(rs.getLong("id"));
        c.setCode(rs.getString("code"));
        c.setTitle(rs.getString("title"));
        c.setCredits(rs.getBigDecimal("credits"));
        c.setDepartmentId(rs.getLong("department_id"));
        c.setCapacity(rs.getInt("capacity"));

        long instrId = rs.getLong("instructor_id");
        if (!rs.wasNull()) c.setInstructorId(instrId);
        long termId = rs.getLong("academic_term_id");
        if (!rs.wasNull()) c.setAcademicTermId(termId);

        c.setActive(rs.getBoolean("active"));
        c.setDescription(rs.getString("description"));
        c.setSyllabusUrl(rs.getString("syllabus_url"));
        c.setVersion(rs.getInt("version"));

        c.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        c.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        c.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) c.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) c.setDeletedBy(deletedBy);
        return c;
    }

    @FunctionalInterface
    private interface PreparedStatementSetter {
        void setParameters(PreparedStatement ps) throws SQLException;
    }
}