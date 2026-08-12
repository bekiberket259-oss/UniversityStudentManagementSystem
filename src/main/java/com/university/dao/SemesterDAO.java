package com.university.dao;

import com.university.model.Semester;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for {@link Semester} entities.
 * Manages semesters within academic years (e.g., Fall 2025, Spring 2026).
 */
public interface SemesterDAO {

    /**
     * Inserts a new semester.
     * @param semester the semester to insert
     * @return the generated ID
     */
    Long insert(Semester semester);

    /**
     * Finds a semester by primary key.
     * @param id the semester ID
     * @return an {@link Optional} containing the semester
     */
    Optional<Semester> findById(Long id);

    /**
     * Retrieves all non‑deleted semesters for a specific academic year.
     * @param academicYearId the academic year ID
     * @return list of semesters
     */
    List<Semester> findByAcademicYear(Long academicYearId);

    /**
     * Retrieves all non‑deleted semesters (paginated).
     * @param page page number
     * @param pageSize page size
     * @return list of semesters
     */
    List<Semester> findAll(int page, int pageSize);

    /**
     * Counts all non‑deleted semesters.
     * @return total count
     */
    int countAll();

    /**
     * Updates an existing semester.
     * @param semester the updated semester
     * @return true if successful
     */
    boolean update(Semester semester);

    /**
     * Soft‑deletes a semester.
     * @param semesterId the semester ID
     * @param deletedBy user ID performing the deletion
     * @return true if successful
     */
    boolean softDelete(Long semesterId, Long deletedBy);

    /**
     * Hard deletes a semester permanently.
     * @param semesterId the semester ID
     * @return true if deleted
     */
    boolean hardDelete(Long semesterId);

    /**
     * Retrieves the currently active semester (isCurrent = true).
     * @return an {@link Optional} containing the current semester
     */
    Optional<Semester> findCurrent();

    /**
     * Sets a semester as the current one, unsetting any previously current semester.
     * @param semesterId the semester ID to set as current
     * @return true if successful
     */
    boolean setCurrent(Long semesterId);

    /**
     * Finds semesters of a specific term type (FALL, SPRING, SUMMER) in an academic year.
     * @param academicYearId the academic year ID
     * @param termType the term type
     * @return list of matching semesters
     */
    List<Semester> findByTermType(Long academicYearId, Semester.TermType termType);
}