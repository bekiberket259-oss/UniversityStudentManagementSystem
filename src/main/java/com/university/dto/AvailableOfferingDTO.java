package com.university.dto;

import java.util.List;

public class AvailableOfferingDTO {

    private Long id;
    private String courseCode;
    private String courseTitle;
    private int credits;
    private int seatsAvailable;
    private boolean alreadyEnrolled;
    private boolean canEnroll;
    private String schedule;
    private List<PrerequisiteStatus> prerequisites;
    private boolean waitlistAllowed;

    public AvailableOfferingDTO() {}

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public int getSeatsAvailable() { return seatsAvailable; }
    public void setSeatsAvailable(int seatsAvailable) { this.seatsAvailable = seatsAvailable; }

    public boolean isAlreadyEnrolled() { return alreadyEnrolled; }
    public void setAlreadyEnrolled(boolean alreadyEnrolled) { this.alreadyEnrolled = alreadyEnrolled; }

    public boolean isCanEnroll() { return canEnroll; }
    public void setCanEnroll(boolean canEnroll) { this.canEnroll = canEnroll; }

    public String getSchedule() { return schedule; }
    public void setSchedule(String schedule) { this.schedule = schedule; }

    public List<PrerequisiteStatus> getPrerequisites() { return prerequisites; }
    public void setPrerequisites(List<PrerequisiteStatus> prerequisites) {
        this.prerequisites = prerequisites;
    }

    public boolean isWaitlistAllowed() { return waitlistAllowed; }
    public void setWaitlistAllowed(boolean waitlistAllowed) { this.waitlistAllowed = waitlistAllowed; }

    // Inner class
    public static class PrerequisiteStatus {
        private String code;
        private boolean met;

        public PrerequisiteStatus() {}

        public PrerequisiteStatus(String code, boolean met) {
            this.code = code;
            this.met = met;
        }

        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }

        public boolean isMet() { return met; }
        public void setMet(boolean met) { this.met = met; }
    }
}