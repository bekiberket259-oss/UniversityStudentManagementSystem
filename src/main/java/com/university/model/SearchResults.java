package com.university.model;

import java.io.Serializable;
import java.util.List;

/**
 * Container for global search results across multiple entity types.
 */
public class SearchResults implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<Student> students;
    private List<Course> courses;

    public SearchResults() {}

    public SearchResults(List<Student> students, List<Course> courses) {
        this.students = students;
        this.courses = courses;
    }

    public List<Student> getStudents() { return students; }
    public void setStudents(List<Student> students) { this.students = students; }

    public List<Course> getCourses() { return courses; }
    public void setCourses(List<Course> courses) { this.courses = courses; }
}