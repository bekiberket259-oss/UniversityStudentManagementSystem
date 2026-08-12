package com.university.service;

import com.university.model.Instructor;
import java.util.List;
import java.util.Optional;

/**
 * Business operations for instructors.
 */
public interface InstructorService {

    Long createInstructor(Instructor instructor);
    void updateInstructor(Instructor instructor);
    void deleteInstructor(Long instructorId, Long deletedBy);
    Optional<Instructor> getInstructorById(Long instructorId);
    Optional<Instructor> getInstructorByUserId(Long userId);
    List<Instructor> getAllInstructors(int page, int pageSize);
    long countAll();
    List<Instructor> getInstructorsByDepartment(Long departmentId, int page, int pageSize);
    List<Instructor> searchInstructors(String keyword, int page, int pageSize);
}
