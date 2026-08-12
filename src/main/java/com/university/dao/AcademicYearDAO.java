package com.university.dao;

import com.university.model.AcademicYear;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for {@link AcademicYear} entities.
 * Manages academic years (e.g., 2025‑2026).
 */
public interface AcademicYearDAO {

    /**
     * Inserts a new academic year.
     * @param academicYear the academic year to insert
     * @return the generated ID
     */
    Long insert(AcademicYear academicYear);

    /**
     * Finds an academic year by primary key.
     * @param id the academic year ID
     * @return an {@link Optional} containing the year
     */
    Optional<AcademicYear> findById(Long id);

    /**
     * Retrieves all non‑deleted academic years ordered by start date descending.
     * @param page page number
     * @param pageSize page size
     * @return list of academic years
     */
    List<AcademicYear> findAll(int page, int pageSize);

    /**
     * Counts all non‑deleted academic years.
     * @return total count
     */
    int countAll();

    /**
     * Updates an existing academic year.
     * @param academicYear the updated data
     * @return true if successful
     */
    boolean update(AcademicYear academicYear);

    /**
     * Soft‑deletes an academic year.
     * @param academicYearId the year ID
     * @param deletedBy user ID performing the deletion
     * @return true if successful
     */
    boolean softDelete(Long academicYearId, Long deletedBy);

    /**
     * Hard deletes an academic year permanently.
     * @param academicYearId the year ID
     * @return true if deleted
     */
    boolean hardDelete(Long academicYearId);

    /**
     * Retrieves the currently active academic year (isCurrent = true).
     * @return an {@link Optional} containing the current year
     */
    Optional<AcademicYear> findCurrent();

    /**
     * Sets all academic years as not current, then sets the specified year as current.
     * @param academicYearId the year to make current
     * @return true if successful
     */
    boolean setCurrent(Long academicYearId);

    /**
     * Searches academic years by name (e.g., "2025‑2026").
     * @param keyword search term
     * @return matching years
     */
    List<AcademicYear> searchByName(String keyword);
}