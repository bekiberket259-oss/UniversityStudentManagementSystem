package com.university.analytics;

import java.io.Serializable;
import java.util.Map;

/**
 * Holds grade‑ and attendance‑related performance statistics.
 */
public class PerformanceStatistics implements Serializable {

    private static final long serialVersionUID = 1L;

    private double overallGpaAverage;
    private Map<String, Long> gradeDistribution;        // letter grade -> count
    private double averageAttendanceRate;

    public PerformanceStatistics() {}

    public PerformanceStatistics(double overallGpaAverage,
                                 Map<String, Long> gradeDistribution,
                                 double averageAttendanceRate) {
        this.overallGpaAverage = overallGpaAverage;
        this.gradeDistribution = gradeDistribution;
        this.averageAttendanceRate = averageAttendanceRate;
    }

    public double getOverallGpaAverage() { return overallGpaAverage; }
    public void setOverallGpaAverage(double overallGpaAverage) { this.overallGpaAverage = overallGpaAverage; }

    public Map<String, Long> getGradeDistribution() { return gradeDistribution; }
    public void setGradeDistribution(Map<String, Long> gradeDistribution) { this.gradeDistribution = gradeDistribution; }

    public double getAverageAttendanceRate() { return averageAttendanceRate; }
    public void setAverageAttendanceRate(double averageAttendanceRate) { this.averageAttendanceRate = averageAttendanceRate; }
}