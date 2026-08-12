package com.university.dto;

import java.util.List;

/**
 * DTO that holds a page of student results and pagination metadata.
 * Used by {@code AdminStudentListServlet} to pass data to the student list JSP.
 */
public class StudentListDTO {

    private List<StudentListItemDTO> students;   // lightweight student view models
    private int currentPage;
    private int totalPages;
    private int pageSize;
    private long totalStudents;

    // convenience methods for first/last result (often calculated, but can be stored)
    public int getFirstResult() {
        if (totalStudents == 0) return 0;
        return (currentPage - 1) * pageSize + 1;
    }

    public int getLastResult() {
        return (int) Math.min((long) currentPage * pageSize, totalStudents);
    }

    // Getters and setters
    public List<StudentListItemDTO> getStudents() { return students; }
    public void setStudents(List<StudentListItemDTO> students) { this.students = students; }

    public int getCurrentPage() { return currentPage; }
    public void setCurrentPage(int currentPage) { this.currentPage = currentPage; }

    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }

    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }

    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }
}