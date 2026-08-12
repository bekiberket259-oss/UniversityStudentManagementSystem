package com.university.search;

import com.university.dao.CourseDAO;
import com.university.dao.impl.CourseDAOImpl;
import com.university.model.Course;
import com.university.model.Student;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Search engine that queries courses only.
 * The {@link #searchStudents} method is not supported – use {@link StudentSearchEngine} instead.
 */
public class CourseSearchEngine implements SearchService {

    private static final Logger logger = LoggerFactory.getLogger(CourseSearchEngine.class);
    private final CourseDAO courseDAO;

    public CourseSearchEngine() {
        this(new CourseDAOImpl());
    }

    public CourseSearchEngine(CourseDAO courseDAO) {
        this.courseDAO = courseDAO;
    }

    @Override
    public List<Student> searchStudents(String keyword, int page, int pageSize) {
        throw new UnsupportedOperationException(
                "CourseSearchEngine does not support student search – use StudentSearchEngine instead");
    }

    @Override
    public List<Course> searchCourses(String keyword, int page, int pageSize) {
        if (keyword == null || keyword.isBlank()) {
            logger.debug("Empty course search keyword – returning empty list");
            return List.of();
        }
        if (page < 1) page = 1;
        if (pageSize > 100) pageSize = 100;

        logger.debug("Searching courses with keyword '{}' (page {}, size {})", keyword, page, pageSize);
        return courseDAO.search(keyword, page, pageSize);
    }
}