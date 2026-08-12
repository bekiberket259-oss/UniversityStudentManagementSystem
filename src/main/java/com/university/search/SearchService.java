package com.university.search;

import com.university.model.Student;
import com.university.model.Course;
import java.util.List;

/**
 * Contract for search engines that query students and courses.
 * Implementations may specialise in only one entity type.
 */
public interface SearchService {

    /**
     * Searches students by name, registration number, or email.
     * @param keyword  search term (must not be blank)
     * @param page     page number (1‑based)
     * @param pageSize maximum number of results per page (capped at 100)
     * @return matching students, or an empty list if none found
     */
    List<Student> searchStudents(String keyword, int page, int pageSize);

    /**
     * Searches courses by code, title, or department name.
     * @param keyword  search term (must not be blank)
     * @param page     page number (1‑based)
     * @param pageSize maximum number of results per page (capped at 100)
     * @return matching courses, or an empty list if none found
     */
    List<Course> searchCourses(String keyword, int page, int pageSize);
}