package com.university.analytics;

import java.io.Serializable;
import java.util.Map;

/**
 * Holds computed statistics about students.
 */
public class StudentStatistics implements Serializable {

    private static final long serialVersionUID = 1L;

    private long totalStudents;
    private long activeStudents;
    private long graduatedStudents;
    private Map<String, Long> studentsByDepartment;   // department name -> count
    private Map<String, Long> studentsByProgram;       // program name -> count
    private Map<Integer, Long> studentsByYear;         // year -> count

    public StudentStatistics() {}

    public StudentStatistics(long totalStudents, long activeStudents, long graduatedStudents,
                             Map<String, Long> studentsByDepartment,
                             Map<String, Long> studentsByProgram,
                             Map<Integer, Long> studentsByYear) {
        this.totalStudents = totalStudents;
        this.activeStudents = activeStudents;
        this.graduatedStudents = graduatedStudents;
        this.studentsByDepartment = studentsByDepartment;
        this.studentsByProgram = studentsByProgram;
        this.studentsByYear = studentsByYear;
    }

    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }

    public long getActiveStudents() { return activeStudents; }
    public void setActiveStudents(long activeStudents) { this.activeStudents = activeStudents; }

    public long getGraduatedStudents() { return graduatedStudents; }
    public void setGraduatedStudents(long graduatedStudents) { this.graduatedStudents = graduatedStudents; }

    public Map<String, Long> getStudentsByDepartment() { return studentsByDepartment; }
    public void setStudentsByDepartment(Map<String, Long> studentsByDepartment) { this.studentsByDepartment = studentsByDepartment; }

    public Map<String, Long> getStudentsByProgram() { return studentsByProgram; }
    public void setStudentsByProgram(Map<String, Long> studentsByProgram) { this.studentsByProgram = studentsByProgram; }

    public Map<Integer, Long> getStudentsByYear() { return studentsByYear; }
    public void setStudentsByYear(Map<Integer, Long> studentsByYear) { this.studentsByYear = studentsByYear; }
}