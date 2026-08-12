package com.university.service;

import com.university.model.Student;
import com.university.model.Course;
import com.university.model.SearchResults;   // ← this import was missing
import java.util.List;

/**
 * Unified search engine for students, courses, and other entities.
 * Uses PostgreSQL full‑text search behind the scenes.
 */
public interface SearchService {

    /**
     * Searches students by name, registration number, or email.
     */
    List<Student> searchStudents(String keyword, int page, int pageSize);

    /**
     * Searches courses by code, title, or department name.
     */
    List<Course> searchCourses(String keyword, int page, int pageSize);

    /**
     * Performs a global search across multiple entity types.
     * Returns results grouped by type.
     */
    SearchResults globalSearch(String keyword, int page, int pageSize);
}