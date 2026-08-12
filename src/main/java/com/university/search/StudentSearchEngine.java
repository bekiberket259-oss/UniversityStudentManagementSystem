package com.university.search;

import com.university.dao.StudentDAO;
import com.university.dao.impl.StudentDAOImpl;
import com.university.model.Student;
import com.university.model.Course;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Search engine that queries students only.
 * The {@link #searchCourses} method is not supported – use {@link CourseSearchEngine} instead.
 */
public class StudentSearchEngine implements SearchService {

    private static final Logger logger = LoggerFactory.getLogger(StudentSearchEngine.class);
    private final StudentDAO studentDAO;

    /** Default constructor – uses the standard DAO implementation. */
    public StudentSearchEngine() {
        this(new StudentDAOImpl());
    }

    /** Constructor for dependency injection (useful for testing). */
    public StudentSearchEngine(StudentDAO studentDAO) {
        this.studentDAO = studentDAO;
    }

    @Override
    public List<Student> searchStudents(String keyword, int page, int pageSize) {
        if (keyword == null || keyword.isBlank()) {
            logger.debug("Empty student search keyword – returning empty list");
            return List.of();
        }
        if (page < 1) page = 1;
        if (pageSize > 100) pageSize = 100;

        logger.debug("Searching students with keyword '{}' (page {}, size {})", keyword, page, pageSize);
        return studentDAO.search(keyword, page, pageSize);
    }

    @Override
    public List<Course> searchCourses(String keyword, int page, int pageSize) {
        throw new UnsupportedOperationException(
                "StudentSearchEngine does not support course search – use CourseSearchEngine instead");
    }
}