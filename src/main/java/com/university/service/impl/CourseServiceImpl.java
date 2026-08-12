package com.university.service.impl;

import com.university.dao.CourseDAO;
import com.university.dao.CourseOfferingDAO;
import com.university.dao.impl.CourseDAOImpl;
import com.university.dao.impl.CourseOfferingDAOImpl; // adjust if your offering DAO is elsewhere
import com.university.exception.DuplicateCourseException;
import com.university.model.Course;
import com.university.service.CourseService;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class CourseServiceImpl implements CourseService {

    private final CourseDAO courseDAO;
    private final CourseOfferingDAO offeringDAO;

    // Default constructor for manual instantiation (no DI)
    public CourseServiceImpl() {
        this.courseDAO = new CourseDAOImpl();
        this.offeringDAO = new CourseOfferingDAOImpl(); // if you don't have this yet, you can skip the offering methods
    }

    // Constructor for dependency injection (preferred later)
    public CourseServiceImpl(CourseDAO courseDAO, CourseOfferingDAO offeringDAO) {
        this.courseDAO = courseDAO;
        this.offeringDAO = offeringDAO;
    }

    @Override
    public Long createCourse(Course course) {
        if (courseDAO.existsByCode(course.getCode())) {
            throw new DuplicateCourseException("Course code '" + course.getCode() + "' already exists.");
        }
        return courseDAO.insert(course);
    }

    @Override
    public void updateCourse(Course course) {
        // Check if code changed and new code is already taken
        if (course.getCode() != null) {
            Optional<Course> existing = courseDAO.findByCode(course.getCode());
            if (existing.isPresent() && !existing.get().getId().equals(course.getId())) {
                throw new DuplicateCourseException("Cannot update: code '" + course.getCode() + "' is already used by another course.");
            }
        }
        boolean updated = courseDAO.update(course);
        if (!updated) {
            throw new RuntimeException("Course update failed.");
        }
    }

    @Override
    public void deleteCourse(Long courseId, Long deletedBy) {
        boolean deleted = courseDAO.softDelete(courseId, deletedBy);
        if (!deleted) {
            throw new RuntimeException("Course deletion failed.");
        }
    }

    @Override
    public Optional<Course> getCourseById(Long courseId) {
        return courseDAO.findById(courseId);
    }

    @Override
    public Optional<Course> getCourseByCode(String code) {
        return courseDAO.findByCode(code);
    }

    @Override
    public List<Course> getAllCourses(int page, int pageSize) {
        return courseDAO.findAll(page, pageSize);
    }

    @Override
    public long countAll() {
        return courseDAO.countAll();
    }

    @Override
    public List<Course> searchCourses(String keyword, int page, int pageSize) {
        return courseDAO.search(keyword, page, pageSize);
    }

    @Override
    public List<Course> getCoursesByDepartment(Long departmentId, int page, int pageSize) {
        return courseDAO.findByDepartment(departmentId, page, pageSize);
    }

    // ---------- Offering‑related methods ----------
    // These depend on a CourseOfferingDAO. If you don't have that yet, comment them out or implement stubs.

    @Override
    public List<Long> getOfferingIdsByInstructor(Long instructorUserId) {
        return offeringDAO.findOfferingIdsByInstructor(instructorUserId);
    }

    @Override
    public List<Map<String, Object>> getOfferingsByIds(List<Long> offeringIds) {
        if (offeringIds == null || offeringIds.isEmpty()) return List.of();
        List<Object[]> rows = offeringDAO.findByIdsWithCourseDetails(offeringIds); // returns (id, code, title)
        return rows.stream()
                .map(row -> Map.of(
                        "id", row[0],
                        "courseCode", row[1],
                        "courseTitle", row[2]
                ))
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getAllActiveOfferings() {
        List<Object[]> rows = offeringDAO.findAllActiveWithCourseDetails();
        return rows.stream()
                .map(row -> Map.of(
                        "id", row[0],
                        "courseCode", row[1],
                        "courseTitle", row[2]
                ))
                .collect(Collectors.toList());
    }
}