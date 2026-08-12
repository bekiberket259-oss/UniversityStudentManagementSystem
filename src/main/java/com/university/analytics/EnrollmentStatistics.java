package com.university.analytics;

import java.io.Serializable;
import java.util.Map;

/**
 * Holds enrollment‑related statistics.
 */
public class EnrollmentStatistics implements Serializable {

    private static final long serialVersionUID = 1L;

    private long totalEnrollments;
    private long currentTermEnrollments;
    private double averageCourseLoad;            // average enrollments per student
    private Map<String, Long> enrollmentsByCourse;   // course code -> count
    private Map<String, Long> enrollmentsByTerm;     // term label -> count

    public EnrollmentStatistics() {}

    public EnrollmentStatistics(long totalEnrollments, long currentTermEnrollments,
                                double averageCourseLoad,
                                Map<String, Long> enrollmentsByCourse,
                                Map<String, Long> enrollmentsByTerm) {
        this.totalEnrollments = totalEnrollments;
        this.currentTermEnrollments = currentTermEnrollments;
        this.averageCourseLoad = averageCourseLoad;
        this.enrollmentsByCourse = enrollmentsByCourse;
        this.enrollmentsByTerm = enrollmentsByTerm;
    }

    public long getTotalEnrollments() { return totalEnrollments; }
    public void setTotalEnrollments(long totalEnrollments) { this.totalEnrollments = totalEnrollments; }

    public long getCurrentTermEnrollments() { return currentTermEnrollments; }
    public void setCurrentTermEnrollments(long currentTermEnrollments) { this.currentTermEnrollments = currentTermEnrollments; }

    public double getAverageCourseLoad() { return averageCourseLoad; }
    public void setAverageCourseLoad(double averageCourseLoad) { this.averageCourseLoad = averageCourseLoad; }

    public Map<String, Long> getEnrollmentsByCourse() { return enrollmentsByCourse; }
    public void setEnrollmentsByCourse(Map<String, Long> enrollmentsByCourse) { this.enrollmentsByCourse = enrollmentsByCourse; }

    public Map<String, Long> getEnrollmentsByTerm() { return enrollmentsByTerm; }
    public void setEnrollmentsByTerm(Map<String, Long> enrollmentsByTerm) { this.enrollmentsByTerm = enrollmentsByTerm; }
}