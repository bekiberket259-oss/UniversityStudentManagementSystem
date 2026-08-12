package com.university.service;

import com.university.model.Program;
import java.util.List;
import java.util.Optional;

/**
 * Business operations for degree programs.
 */
public interface ProgramService {

    Long createProgram(Program program);
    void updateProgram(Program program);
    void deleteProgram(Long programId, Long deletedBy);
    Optional<Program> getProgramById(Long programId);
    List<Program> getAllPrograms(int page, int pageSize);
    long countAll();
    List<Program> getProgramsByDepartment(Long departmentId);
    List<Program> getProgramsByDegreeType(String degreeType, int page, int pageSize);
    List<Program> searchPrograms(String keyword, int page, int pageSize);
}