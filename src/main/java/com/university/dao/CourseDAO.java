package com.university.dao;

import com.university.model.Course;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public interface CourseDAO {

    Long insert(Course course);

    Optional<Course> findById(Long id);

    Optional<Course> findByCode(String code);

    List<Course> findAll(int page, int pageSize);

    int countAll();

    boolean update(Course course);

    boolean softDelete(Long courseId, Long deletedBy);

    boolean hardDelete(Long courseId);

    List<Course> findByDepartment(Long departmentId, int page, int pageSize);

    List<Course> findByInstructor(Long instructorId);

    List<Course> search(String keyword, int page, int pageSize);

    boolean updateCapacity(Long courseId, int newCapacity);

    /** Returns a map of course ID → Course for the given list of IDs. */
    Map<Long, Course> findByIds(List<Long> courseIds);

    /** Returns a map from course ID to list of prerequisite course IDs. */
    Map<Long, List<Long>> findPrerequisitesForCourses(Set<Long> courseIds);

    /** Checks whether a course with the given code exists (non‑deleted). */
    boolean existsByCode(String code);
}