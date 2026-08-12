package com.university.dao;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Access to course prerequisites.
 */
public interface CoursePrerequisiteDAO {
    /**
     * Returns a map from course ID → list of prerequisite course IDs.
     * Only includes courses that have prerequisites.
     */
    Map<Long, List<Long>> findByCourseIds(Set<Long> courseIds);
}