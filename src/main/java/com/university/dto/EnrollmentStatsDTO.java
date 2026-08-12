package com.university.dto;

import java.util.List;

public class EnrollmentStatsDTO {

    private int capacity;
    private int enrolled;
    private int available;
    private int enrollmentPercentage;               // e.g. 84
    private List<StatusCount> statusCounts;         // breakdown by enrollment status

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public int getEnrolled() { return enrolled; }
    public void setEnrolled(int enrolled) { this.enrolled = enrolled; }

    public int getAvailable() { return available; }
    public void setAvailable(int available) { this.available = available; }

    public int getEnrollmentPercentage() { return enrollmentPercentage; }
    public void setEnrollmentPercentage(int enrollmentPercentage) { this.enrollmentPercentage = enrollmentPercentage; }

    public List<StatusCount> getStatusCounts() { return statusCounts; }
    public void setStatusCounts(List<StatusCount> statusCounts) { this.statusCounts = statusCounts; }

    // ----- Inner class for status breakdown -----
    public static class StatusCount {
        private String status;      // e.g. ENROLLED, WAITLISTED, DROPPED, WITHDRAWN
        private long count;
        private int percentage;     // e.g. 33

        public StatusCount() {}

        public StatusCount(String status, long count, int percentage) {
            this.status = status;
            this.count = count;
            this.percentage = percentage;
        }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public long getCount() { return count; }
        public void setCount(long count) { this.count = count; }

        public int getPercentage() { return percentage; }
        public void setPercentage(int percentage) { this.percentage = percentage; }
    }
}