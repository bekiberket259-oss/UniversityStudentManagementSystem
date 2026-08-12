package com.university.service;

/**
 * Calculates and updates student GPA based on grades and credit hours.
 */
public interface GpaEngineService {

    /**
     * Recalculates the cumulative GPA for a student and updates the student record.
     *
     * @param studentId the student whose GPA should be recalculated
     * @return the new cumulative GPA
     */
    double recalculateGpa(Long studentId);

    /**
     * Returns the GPA contribution of a single grade (letter + credits).
     *
     * @param letterGrade e.g., "A", "B+"
     * @param credits     credit hours of the course
     * @return quality points earned
     */
    double gradeToQualityPoints(String letterGrade, int credits);
}
