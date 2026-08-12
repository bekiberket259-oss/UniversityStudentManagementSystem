package com.university.dao;

import com.university.model.Instructor;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for {@link Instructor} entities.
 * Manages faculty members who teach courses.
 */
public interface InstructorDAO {

    /**
     * Inserts a new instructor record.
     * @param instructor the instructor to insert
     * @return the generated instructor ID
     */
    Long insert(Instructor instructor);

    /**
     * Finds an instructor by primary key.
     * @param id the instructor ID
     * @return an {@link Optional} containing the instructor
     */
    Optional<Instructor> findById(Long id);

    /**
     * Finds an instructor linked to a specific user account.
     * @param userId the user ID
     * @return an {@link Optional} containing the instructor
     */
    Optional<Instructor> findByUserId(Long userId);

    /**
     * Retrieves all non‑deleted instructors with pagination.
     * @param page page number
     * @param pageSize page size
     * @return list of instructors
     */
    List<Instructor> findAll(int page, int pageSize);

    /**
     * Counts all non‑deleted instructors.
     * @return total count
     */
    int countAll();

    /**
     * Updates an existing instructor.
     * @param instructor the updated instructor
     * @return true if successful
     */
    boolean update(Instructor instructor);

    /**
     * Soft‑deletes an instructor.
     * @param instructorId the instructor ID
     * @param deletedBy user ID performing the deletion
     * @return true if successful
     */
    boolean softDelete(Long instructorId, Long deletedBy);

    /**
     * Hard deletes an instructor permanently.
     * @param instructorId the instructor ID
     * @return true if deleted
     */
    boolean hardDelete(Long instructorId);

    /**
     * Finds instructors belonging to a specific department.
     * @param departmentId the department ID
     * @param page page number
     * @param pageSize page size
     * @return list of instructors
     */
    List<Instructor> findByDepartment(Long departmentId, int page, int pageSize);

    /**
     * Searches instructors by name (via user association), specialization, or designation.
     * @param keyword search term
     * @param page page number
     * @param pageSize page size
     * @return matching instructors
     */
    List<Instructor> search(String keyword, int page, int pageSize);
}