package com.university.service;

import com.university.model.Course;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface CourseService {

    Long createCourse(Course course);

    void updateCourse(Course course);

    void deleteCourse(Long courseId, Long deletedBy);

    Optional<Course> getCourseById(Long courseId);

    Optional<Course> getCourseByCode(String code);

    List<Course> getAllCourses(int page, int pageSize);

    long countAll();

    List<Course> searchCourses(String keyword, int page, int pageSize);

    List<Course> getCoursesByDepartment(Long departmentId, int page, int pageSize);

    /** Returns the list of course offering IDs taught by the given instructor. */
    List<Long> getOfferingIdsByInstructor(Long instructorUserId);

    /** Returns lightweight maps (id, courseCode, courseTitle) for the given offering IDs. */
    List<Map<String, Object>> getOfferingsByIds(List<Long> offeringIds);

    /** Returns all active course offerings as maps with id, courseCode, courseTitle. */
    List<Map<String, Object>> getAllActiveOfferings();
}