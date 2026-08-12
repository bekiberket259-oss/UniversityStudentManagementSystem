package com.university.service;

import com.university.analytics.StudentStatistics;
import com.university.analytics.EnrollmentStatistics;
import com.university.analytics.PerformanceStatistics;

/**
 * Provides aggregated analytics for dashboards and reports.
 */
public interface AnalyticsService {

    /** Returns student‑related statistics (counts, distributions). */
    StudentStatistics getStudentStatistics();

    /** Returns enrollment‑related statistics. */
    EnrollmentStatistics getEnrollmentStatistics();

    /** Returns grade and attendance performance statistics. */
    PerformanceStatistics getPerformanceStatistics();
}