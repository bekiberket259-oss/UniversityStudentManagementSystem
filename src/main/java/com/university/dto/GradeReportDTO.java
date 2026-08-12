package com.university.dto;

import java.util.List;

public class GradeReportDTO {
    private String cumulativeGpa;
    private int totalCredits;
    private int completedCredits;
    private String academicStanding;
    private List<SemesterGradeDTO> semesters;

    // Transcript specific fields
    private String admissionYear;
    private String studyLevel;
    private String transcriptId;
    private String generatedDate;
    private String validUntil;
    private String verificationCode;

    public GradeReportDTO() {}

    // Getters and setters
    public String getCumulativeGpa() { return cumulativeGpa; }
    public void setCumulativeGpa(String cumulativeGpa) { this.cumulativeGpa = cumulativeGpa; }

    public int getTotalCredits() { return totalCredits; }
    public void setTotalCredits(int totalCredits) { this.totalCredits = totalCredits; }

    public int getCompletedCredits() { return completedCredits; }
    public void setCompletedCredits(int completedCredits) { this.completedCredits = completedCredits; }

    public String getAcademicStanding() { return academicStanding; }
    public void setAcademicStanding(String academicStanding) { this.academicStanding = academicStanding; }

    public List<SemesterGradeDTO> getSemesters() { return semesters; }
    public void setSemesters(List<SemesterGradeDTO> semesters) { this.semesters = semesters; }

    public String getAdmissionYear() { return admissionYear; }
    public void setAdmissionYear(String admissionYear) { this.admissionYear = admissionYear; }

    public String getStudyLevel() { return studyLevel; }
    public void setStudyLevel(String studyLevel) { this.studyLevel = studyLevel; }

    public String getTranscriptId() { return transcriptId; }
    public void setTranscriptId(String transcriptId) { this.transcriptId = transcriptId; }

    public String getGeneratedDate() { return generatedDate; }
    public void setGeneratedDate(String generatedDate) { this.generatedDate = generatedDate; }

    public String getValidUntil() { return validUntil; }
    public void setValidUntil(String validUntil) { this.validUntil = validUntil; }

    public String getVerificationCode() { return verificationCode; }
    public void setVerificationCode(String verificationCode) { this.verificationCode = verificationCode; }
}