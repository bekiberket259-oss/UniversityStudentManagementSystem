package com.university.dto;

import java.util.ArrayList;
import java.util.List;

public class SemesterGradeDTO {
    private String academicYear;      // e.g., "2025/26"
    private String name;              // e.g., "Semester I"
    private String gpa;               // semester GPA formatted string
    private int totalCredits;         // total credits attempted
    private int creditsEarned;        // credits successfully passed
    private List<CourseGradeDTO> courses;

    public SemesterGradeDTO() {}

    // Getters and setters
    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGpa() { return gpa; }
    public void setGpa(String gpa) { this.gpa = gpa; }

    public int getTotalCredits() { return totalCredits; }
    public void setTotalCredits(int totalCredits) { this.totalCredits = totalCredits; }

    public int getCreditsEarned() { return creditsEarned; }
    public void setCreditsEarned(int creditsEarned) { this.creditsEarned = creditsEarned; }

    public List<CourseGradeDTO> getCourses() { return courses; }
    public void setCourses(List<CourseGradeDTO> courses) { this.courses = courses; }
}