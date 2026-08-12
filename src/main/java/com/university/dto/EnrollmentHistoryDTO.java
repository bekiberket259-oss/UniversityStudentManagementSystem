package com.university.dto;

public class EnrollmentHistoryDTO {

    private String publicId;            // e.g. ENR-123
    private String courseCode;
    private String courseTitle;
    private int credits;
    private String instructorName;
    private String academicYear;        // e.g. "2025/26"
    private String semester;            // e.g. "Semester II"
    private String formattedEnrollmentDate; // e.g. "Aug 10, 2026"
    private String status;
    private String gradeLetter;         // e.g. "A", nullable
    private Double gradePoint;          // e.g. 4.0, nullable

    public EnrollmentHistoryDTO() {}

    // Getters and setters
    public String getPublicId() { return publicId; }
    public void setPublicId(String publicId) { this.publicId = publicId; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public String getInstructorName() { return instructorName; }
    public void setInstructorName(String instructorName) { this.instructorName = instructorName; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public String getFormattedEnrollmentDate() { return formattedEnrollmentDate; }
    public void setFormattedEnrollmentDate(String formattedEnrollmentDate) {
        this.formattedEnrollmentDate = formattedEnrollmentDate;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getGradeLetter() { return gradeLetter; }
    public void setGradeLetter(String gradeLetter) { this.gradeLetter = gradeLetter; }

    public Double getGradePoint() { return gradePoint; }
    public void setGradePoint(Double gradePoint) { this.gradePoint = gradePoint; }
}