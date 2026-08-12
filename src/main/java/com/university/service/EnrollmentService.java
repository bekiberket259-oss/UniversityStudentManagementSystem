package com.university.service;

import com.university.dto.AvailableOfferingDTO;
import com.university.model.Enrollment;
import com.university.dto.GradeReportDTO;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import com.university.dto.AttendanceSummaryDTO;
import com.university.dto.EnrollmentStatsDTO;
import com.university.dto.GradeDistributionDTO;
public interface EnrollmentService {

    Long enrollStudent(Long studentId, Long courseOfferingId);

    void dropCourse(Long enrollmentId);

    boolean isAlreadyEnrolled(Long studentId, Long courseOfferingId);

    Optional<Enrollment> getEnrollmentById(Long enrollmentId);

    List<Enrollment> findByStudentId(Long studentId);

    List<Enrollment> findByCourseOfferingId(Long courseOfferingId);

    List<Enrollment> getAllEnrollments(int page, int pageSize);

    long countAll();

    // Attendance-related methods
    List<Map<String, Object>> getEnrolledStudentsForOffering(Long courseOfferingId, String date);
    List<Long> getEnrolledStudentIds(Long courseOfferingId);

    // Secure withdrawal
    void withdrawEnrollment(Long enrollmentId, Long studentUserId) throws Exception;

    /**
     * Returns a fully populated list of available course offerings for a specific student.
     * The DTO contains all the data the enrollment JSP needs:
     * course details, seat availability, enrollment status, prerequisites status,
     * schedule, eligibility flag, and waitlist availability.
     */
    List<AvailableOfferingDTO> getAvailableOfferingsForStudent(Long studentId);
    
    /**
 * Returns paginated, filtered, sorted enrollment history for a student.
 * @param studentId internal student ID
 * @param page page number (1‑based)
 * @param pageSize records per page
 * @param search optional search on course code/title
 * @param status optional status filter (ENROLLED, COMPLETED, etc.)
 * @param sort column to sort by (courseCode, credits, enrollmentDate, status)
 * @return an object containing the list of DTOs and total matching records
 */
Map<String, Object> getEnrollmentHistory(Long studentId, int page, int pageSize,
                                         String search, String status, String sort);
    
    
    GradeReportDTO getGradeReport(Long studentId);
    /**
 * Returns an attendance summary for each enrolled student in the given offering.
 * Only call if the caller is authorized to view this offering.
 */
List<AttendanceSummaryDTO> getAttendanceSummary(Long offeringId);

/**
 * Returns aggregated enrollment statistics for a course offering.
 */
EnrollmentStatsDTO getEnrollmentStats(Long offeringId);
// In com.university.service.EnrollmentService interface
GradeDistributionDTO getGradeDistribution(Long offeringId);
    
}