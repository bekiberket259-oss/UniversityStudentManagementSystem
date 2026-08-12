package com.university.service;

import com.university.model.Grade;
import java.util.List;
import java.util.Optional;

/**
 * Business operations for student grades.
 */
public interface GradeService {

    /** Enters a new grade and returns its ID. */
    Long createGrade(Grade grade);

    /** Updates an existing grade (e.g., after approval). */
    void updateGrade(Grade grade);

    /** Retrieves a grade by its primary key. */
    Optional<Grade> getGradeById(Long gradeId);

    /** Retrieves the grade attached to a specific enrollment. */
    Optional<Grade> getGradeByEnrollmentId(Long enrollmentId);

    /** Lists all grades for a student. */
    List<Grade> getGradesByStudent(Long studentId);

    /** Lists all grades for a course offering. */
    List<Grade> getGradesByCourseOffering(Long courseOfferingId);

    /** Lists grades submitted by a specific instructor, with pagination. */
    List<Grade> getGradesByInstructor(Long instructorUserId, int page, int pageSize);

    /** Lists all grades (paginated). */
    List<Grade> getAllGrades(int page, int pageSize);

    /** Counts all approved grades for a student (for GPA calculation). */
    int countApprovedByStudent(Long studentId);

    /** Counts all non‑deleted grades. */
    long countAll();
}