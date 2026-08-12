package com.university.dto;

import java.math.BigDecimal;
import java.util.List;

public class GradeDistributionDTO {

    private int totalStudents;
    private String averageGpa;          // formatted string, e.g. "3.25"
    private int passRate;               // percentage, e.g. 84
    private List<GradeCount> gradeCounts;   // ordered list A+, A, A-, ..., F

    // Getters and setters
    public int getTotalStudents() { return totalStudents; }
    public void setTotalStudents(int totalStudents) { this.totalStudents = totalStudents; }

    public String getAverageGpa() { return averageGpa; }
    public void setAverageGpa(String averageGpa) { this.averageGpa = averageGpa; }

    public int getPassRate() { return passRate; }
    public void setPassRate(int passRate) { this.passRate = passRate; }

    public List<GradeCount> getGradeCounts() { return gradeCounts; }
    public void setGradeCounts(List<GradeCount> gradeCounts) { this.gradeCounts = gradeCounts; }

    // ----- Inner class -----
    public static class GradeCount {
        private String grade;       // e.g. "A+", "A", "B"
        private long count;
        private int percentage;     // 0‑100

        public GradeCount() {}
        public GradeCount(String grade, long count, int percentage) {
            this.grade = grade;
            this.count = count;
            this.percentage = percentage;
        }

        public String getGrade() { return grade; }
        public void setGrade(String grade) { this.grade = grade; }
        public long getCount() { return count; }
        public void setCount(long count) { this.count = count; }
        public int getPercentage() { return percentage; }
        public void setPercentage(int percentage) { this.percentage = percentage; }
    }
}