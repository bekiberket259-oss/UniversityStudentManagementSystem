package com.university.dao.impl;

import com.university.dao.CourseOfferingDAO;
import com.university.database.DBConnection;
import com.university.model.CourseOffering;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CourseOfferingDAOImpl implements CourseOfferingDAO {

    private static final Logger logger = LoggerFactory.getLogger(CourseOfferingDAOImpl.class);

    // Column list (without deleted columns in some queries, but full list here)
    private static final String OFFERING_COLUMNS =
        "id, course_id, semester_id, instructor_id, capacity, enrolled_count, " +
        "created_at, updated_at, deleted, deleted_at, deleted_by";

    // ---------- SQL statements ----------
    private static final String INSERT =
        "INSERT INTO course_offerings (course_id, semester_id, instructor_id, capacity, enrolled_count, " +
        "created_at, updated_at) VALUES (?, ?, ?, ?, 0, NOW(), NOW())";

    private static final String SELECT_BY_ID =
        "SELECT " + OFFERING_COLUMNS + " FROM course_offerings WHERE id = ? AND deleted = false";

    private static final String SELECT_ALL =
        "SELECT " + OFFERING_COLUMNS + " FROM course_offerings WHERE deleted = false " +
        "ORDER BY id LIMIT ? OFFSET ?";

    private static final String SELECT_BY_SEMESTER =
        "SELECT " + OFFERING_COLUMNS + " FROM course_offerings WHERE semester_id = ? AND deleted = false " +
        "ORDER BY id LIMIT ? OFFSET ?";

    private static final String SELECT_BY_COURSE =
        "SELECT " + OFFERING_COLUMNS + " FROM course_offerings WHERE course_id = ? AND deleted = false " +
        "ORDER BY id LIMIT ? OFFSET ?";

    private static final String SELECT_BY_INSTRUCTOR =
        "SELECT " + OFFERING_COLUMNS + " FROM course_offerings WHERE instructor_id = ? AND deleted = false " +
        "ORDER BY id LIMIT ? OFFSET ?";

    private static final String UPDATE =
        "UPDATE course_offerings SET course_id = ?, semester_id = ?, instructor_id = ?, capacity = ?, " +
        "enrolled_count = ?, updated_at = NOW() WHERE id = ? AND deleted = false";

    private static final String SOFT_DELETE =
        "UPDATE course_offerings SET deleted = true, deleted_at = NOW(), deleted_by = ? WHERE id = ?";

    private static final String HARD_DELETE = "DELETE FROM course_offerings WHERE id = ?";

    private static final String INCREMENT_ENROLLED =
        "UPDATE course_offerings SET enrolled_count = enrolled_count + 1, updated_at = NOW() " +
        "WHERE id = ? AND deleted = false AND enrolled_count < capacity";

    private static final String DECREMENT_ENROLLED =
        "UPDATE course_offerings SET enrolled_count = GREATEST(enrolled_count - 1, 0), updated_at = NOW() " +
        "WHERE id = ? AND deleted = false";

    // ---------- Additional methods (now part of the interface) ----------
    private static final String OFFERING_IDS_BY_INSTRUCTOR =
        "SELECT id FROM course_offerings WHERE instructor_id = ? AND deleted = false";

    private static final String OFFERINGS_BY_IDS_WITH_DETAILS =
        "SELECT co.id, c.code, c.title " +
        "FROM course_offerings co JOIN courses c ON co.course_id = c.id " +
        "WHERE co.id = ANY(?) AND co.deleted = false";

    private static final String ALL_ACTIVE_OFFERINGS_WITH_DETAILS =
        "SELECT co.id, c.code, c.title " +
        "FROM course_offerings co JOIN courses c ON co.course_id = c.id " +
        "WHERE co.deleted = false AND c.active = true";

    // ---------- Interface methods implementation ----------

    @Override
    public Long insert(CourseOffering offering) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, offering.getCourseId());
            ps.setLong(2, offering.getSemesterId());
            if (offering.getInstructorId() != null) ps.setLong(3, offering.getInstructorId());
            else ps.setNull(3, Types.BIGINT);
            ps.setInt(4, offering.getCapacity());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating offering failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting course offering: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<CourseOffering> findById(Long id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding offering by id: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<CourseOffering> findAll(int page, int pageSize) {
        List<CourseOffering> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding all offerings: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<CourseOffering> findBySemester(Long semesterId, int page, int pageSize) {
        List<CourseOffering> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_SEMESTER)) {
            ps.setLong(1, semesterId);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding offerings by semester: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<CourseOffering> findByCourse(Long courseId, int page, int pageSize) {
        List<CourseOffering> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_COURSE)) {
            ps.setLong(1, courseId);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding offerings by course: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<CourseOffering> findByInstructor(Long instructorId, int page, int pageSize) {
        List<CourseOffering> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_INSTRUCTOR)) {
            ps.setLong(1, instructorId);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding offerings by instructor: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean update(CourseOffering offering) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setLong(1, offering.getCourseId());
            ps.setLong(2, offering.getSemesterId());
            if (offering.getInstructorId() != null) ps.setLong(3, offering.getInstructorId());
            else ps.setNull(3, Types.BIGINT);
            ps.setInt(4, offering.getCapacity());
            ps.setInt(5, offering.getEnrolledCount());
            ps.setLong(6, offering.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating offering: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean softDelete(Long offeringId, Long deletedBy) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SOFT_DELETE)) {
            ps.setLong(1, deletedBy);
            ps.setLong(2, offeringId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error soft deleting offering: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean hardDelete(Long offeringId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(HARD_DELETE)) {
            ps.setLong(1, offeringId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error hard deleting offering: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean incrementEnrolledCount(Long offeringId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INCREMENT_ENROLLED)) {
            ps.setLong(1, offeringId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error incrementing enrolled count: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean decrementEnrolledCount(Long offeringId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(DECREMENT_ENROLLED)) {
            ps.setLong(1, offeringId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error decrementing enrolled count: {}", e.getMessage(), e);
            return false;
        }
    }

    // ---------- Extra methods (now in the interface) ----------

    @Override
    public List<Long> findOfferingIdsByInstructor(Long instructorUserId) {
        List<Long> ids = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(OFFERING_IDS_BY_INSTRUCTOR)) {
            ps.setLong(1, instructorUserId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getLong("id"));
            }
        } catch (SQLException e) {
            logger.error("Error fetching offering ids by instructor: {}", e.getMessage(), e);
        }
        return ids;
    }

    @Override
    public List<Object[]> findByIdsWithCourseDetails(List<Long> offeringIds) {
        List<Object[]> result = new ArrayList<>();
        if (offeringIds.isEmpty()) return result;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(OFFERINGS_BY_IDS_WITH_DETAILS)) {
            Array array = conn.createArrayOf("bigint", offeringIds.toArray());
            ps.setArray(1, array);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new Object[]{
                        rs.getLong("id"),
                        rs.getString("code"),
                        rs.getString("title")
                    });
                }
            }
        } catch (SQLException e) {
            logger.error("Error fetching offerings by ids: {}", e.getMessage(), e);
        }
        return result;
    }

    @Override
    public List<Object[]> findAllActiveWithCourseDetails() {
        List<Object[]> result = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(ALL_ACTIVE_OFFERINGS_WITH_DETAILS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Object[]{
                    rs.getLong("id"),
                    rs.getString("code"),
                    rs.getString("title")
                });
            }
        } catch (SQLException e) {
            logger.error("Error fetching active offerings: {}", e.getMessage(), e);
        }
        return result;
    }

    // ---------- Row mapping ----------

    private CourseOffering mapRow(ResultSet rs) throws SQLException {
        CourseOffering o = new CourseOffering();
        o.setId(rs.getLong("id"));
        o.setCourseId(rs.getLong("course_id"));
        o.setSemesterId(rs.getLong("semester_id"));
        long instrId = rs.getLong("instructor_id");
        if (!rs.wasNull()) o.setInstructorId(instrId);
        o.setCapacity(rs.getInt("capacity"));
        o.setEnrolledCount(rs.getInt("enrolled_count"));
        o.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        o.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        o.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) o.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) o.setDeletedBy(deletedBy);
        return o;
    }
    // add this SQL constant and method inside CourseOfferingDAOImpl

private static final String SELECT_ALL_ACTIVE =
    "SELECT " + OFFERING_COLUMNS + " FROM course_offerings WHERE deleted = false";
// If you have a specific active flag, add AND active = true
// If you filter by current semester, add a JOIN/WHERE clause

@Override
public List<CourseOffering> findAllActive() {
    List<CourseOffering> list = new ArrayList<>();
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(SELECT_ALL_ACTIVE)) {
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
    } catch (SQLException e) {
        logger.error("Error fetching active offerings", e);
    }
    return list;
}
}