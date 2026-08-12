package com.university.dao;

import com.university.model.Program;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for {@link Program} entities.
 * Manages degree programs (e.g., BSc Computer Science, MSc Data Science).
 */
public interface ProgramDAO {

    /**
     * Inserts a new program.
     * @param program the program to insert
     * @return the generated program ID
     */
    Long insert(Program program);

    /**
     * Finds a program by primary key.
     * @param id the program ID
     * @return an {@link Optional} containing the program
     */
    Optional<Program> findById(Long id);

    /**
     * Retrieves all non‑deleted programs with pagination.
     * @param page page number
     * @param pageSize page size
     * @return list of programs
     */
    List<Program> findAll(int page, int pageSize);

    /**
     * Counts all non‑deleted programs.
     * @return total count
     */
    int countAll();

    /**
     * Updates an existing program.
     * @param program the updated program
     * @return true if successful
     */
    boolean update(Program program);

    /**
     * Soft‑deletes a program.
     * @param programId the program ID
     * @param deletedBy user ID performing the deletion
     * @return true if successful
     */
    boolean softDelete(Long programId, Long deletedBy);

    /**
     * Hard deletes a program permanently.
     * @param programId the program ID
     * @return true if deleted
     */
    boolean hardDelete(Long programId);

    /**
     * Finds programs offered by a specific department.
     * @param departmentId the department ID
     * @return list of programs
     */
    List<Program> findByDepartment(Long departmentId);

    /**
     * Finds programs by degree type (e.g., "Bachelor", "Master").
     * @param degreeType the degree type
     * @param page page number
     * @param pageSize page size
     * @return list of programs
     */
    List<Program> findByDegreeType(String degreeType, int page, int pageSize);

    /**
     * Searches programs by name or degree type.
     * @param keyword search term
     * @param page page number
     * @param pageSize page size
     * @return matching programs
     */
    List<Program> search(String keyword, int page, int pageSize);
}