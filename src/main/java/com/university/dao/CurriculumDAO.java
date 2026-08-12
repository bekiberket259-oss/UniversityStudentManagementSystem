package com.university.dao;

import com.university.model.Curriculum;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for {@link Curriculum} entries.
 * Maps courses to programs with semester sequencing and mandatory flags.
 */
public interface CurriculumDAO {

    /**
     * Inserts a new curriculum mapping.
     * @param curriculum the curriculum entry
     * @return the generated ID
     */
    Long insert(Curriculum curriculum);

    /**
     * Finds a curriculum record by primary key.
     * @param id the curriculum ID
     * @return an {@link Optional} containing the record
     */
    Optional<Curriculum> findById(Long id);

    /**
     * Retrieves all curriculum entries for a specific program, ordered by semester.
     * @param programId the program ID
     * @return list of curriculum entries
     */
    List<Curriculum> findByProgramId(Long programId);

    /**
     * Retrieves all curriculum entries where a specific course appears (which programs use it).
     * @param courseId the course ID
     * @return list of curriculum entries
     */
    List<Curriculum> findByCourseId(Long courseId);

    /**
     * Updates an existing curriculum mapping.
     * @param curriculum the updated data
     * @return true if successful
     */
    boolean update(Curriculum curriculum);

    /**
     * Soft‑deletes a curriculum entry.
     * @param curriculumId the curriculum ID
     * @param deletedBy user ID performing the deletion
     * @return true if successful
     */
    boolean softDelete(Long curriculumId, Long deletedBy);

    /**
     * Hard deletes a curriculum entry permanently.
     * @param curriculumId the curriculum ID
     * @return true if deleted
     */
    boolean hardDelete(Long curriculumId);

    /**
     * Checks if a course is already mapped to a program at a given semester sequence.
     * @param programId the program ID
     * @param courseId the course ID
     * @return true if the mapping exists
     */
    boolean existsMapping(Long programId, Long courseId);
}