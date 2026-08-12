package com.university.service;

import com.university.model.Student;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface StudentService {

    Long createStudent(Student student);
    void updateStudent(Student student);
    void deleteStudent(Long studentId, Long deletedBy);
    Optional<Student> getStudentById(Long studentId);
    Optional<Student> getStudentByRegistrationNumber(String regNumber);
    List<Student> getAllStudents(int page, int pageSize);
    long countAll();
    long countByStatus(String status);

    /** Paginated search (existing method). */
    List<Student> searchStudents(String keyword, int page, int pageSize);

    /**
     * Lightweight search for autocomplete fields.
     * Returns up to {@code maxResults} students matching the query (name or registration number).
     */
    List<Student> searchStudents(String query, int maxResults);

    List<Student> getStudentsByDepartment(Long departmentId, int page, int pageSize);
    List<Map<String, Object>> getAllStudentsForDropdown();
    
    
    // inside com.university.service.StudentService interface
Optional<Student> getStudentByUserId(Long userId);
    
    
    void updatePhoto(Long studentId, String photoPath);
}

