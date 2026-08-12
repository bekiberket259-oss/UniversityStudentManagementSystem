package com.university.dao;

import com.university.model.Grade;
import java.util.List;
import java.util.Optional;

public interface GradeDAO {

    /** Insert a new grade record. */
    Long insert(Grade grade);

    /** Find a grade by its primary key. */
    Optional<Grade> findById(Long id);

    /** Find the grade linked to a specific enrollment. */
    Optional<Grade> findByEnrollmentId(Long enrollmentId);

    /** All grades for a student (across all offerings). */
    List<Grade> findByStudentId(Long studentId);

    /** Grades submitted by a specific instructor (paginated). */
    List<Grade> findByInstructor(Long instructorUserId, int page, int pageSize);

    /** All grades for a course offering (via enrollments). */
    List<Grade> findByCourseOfferingId(Long courseOfferingId);

    /** Update an existing grade. */
    boolean update(Grade grade);

    /** Soft‑delete a grade. */
    boolean softDelete(Long gradeId, Long deletedBy);

    /** Hard‑delete a grade permanently. */
    boolean hardDelete(Long gradeId);

    /** Count of approved grades for a student (used in GPA). */
    int countApprovedByStudent(Long studentId);

    /** Paginated list of all non‑deleted grades. */
    List<Grade> findAll(int page, int pageSize);
}