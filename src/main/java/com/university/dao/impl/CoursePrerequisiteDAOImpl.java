package com.university.dao.impl;

import com.university.dao.CoursePrerequisiteDAO;
import com.university.database.DBConnection;

import java.sql.*;
import java.util.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CoursePrerequisiteDAOImpl implements CoursePrerequisiteDAO {

    private static final Logger logger = LoggerFactory.getLogger(CoursePrerequisiteDAOImpl.class);

    private static final String FIND_BY_COURSE_IDS =
        "SELECT course_id, prereq_course_id FROM course_prerequisites WHERE course_id = ANY(?)";

    @Override
    public Map<Long, List<Long>> findByCourseIds(Set<Long> courseIds) {
        Map<Long, List<Long>> result = new HashMap<>();
        if (courseIds.isEmpty()) return result;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_COURSE_IDS)) {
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
}