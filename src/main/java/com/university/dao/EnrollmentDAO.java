package com.university.dao;

import com.university.model.Enrollment;
import java.util.List;
import java.util.Optional;
import java.util.Map;
public interface EnrollmentDAO {

    Long insert(Enrollment enrollment);
    Optional<Enrollment> findById(Long id);
    List<Enrollment> findByStudentId(Long studentId);
    List<Enrollment> findByCourseOfferingId(Long courseOfferingId);
    Optional<Enrollment> findByStudentAndOffering(Long studentId, Long courseOfferingId);
    List<Enrollment> findAll(int page, int pageSize);
    boolean updateStatus(Enrollment enrollment);
    boolean softDelete(Long enrollmentId, Long deletedBy);
    boolean hardDelete(Long enrollmentId);
    int countByOffering(Long courseOfferingId, boolean excludeDropped);
    boolean isAlreadyEnrolled(Long studentId, Long courseOfferingId);
    long countAll();

    boolean withdrawEnrollment(Long enrollmentId);

    /**
     * Returns paginated, filtered, sorted enrollment history for a student.
     * Each row is an Object[] with:
     * [0] enrollmentId, [1] courseCode, [2] courseTitle, [3] credits,
     * [4] instructorName, [5] academicYear, [6] semesterName,
     * [7] enrollmentDate (Timestamp), [8] status, [9] gradeLetter,
     * [10] gradePoint (Double), [11] gradePublished (Boolean)
     */
    List<Object[]> findHistoryByStudentId(Long studentId, int page, int pageSize,
                                          String search, String status, String sort);

    /** Count of records matching the same filters (for pagination). */
    long countHistoryByStudentId(Long studentId, String search, String status);
    
    
    Map<String, Long> countByStatusForOffering(Long offeringId);
}