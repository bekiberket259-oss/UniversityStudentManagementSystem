package com.university.dto;

public class CourseGradeDTO {
    private String courseCode;
    private String courseTitle;
    private int credits;
    private String gradeLetter;      // e.g., "A", "F", null
    private String gradePoint;       // e.g., "4.0"
    private String status;           // PENDING, PASSED, FAILED, INCOMPLETE, WITHDRAWN

    public CourseGradeDTO() {}

    // Getters and setters
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public String getGradeLetter() { return gradeLetter; }
    public void setGradeLetter(String gradeLetter) { this.gradeLetter = gradeLetter; }

    public String getGradePoint() { return gradePoint; }
    public void setGradePoint(String gradePoint) { this.gradePoint = gradePoint; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}