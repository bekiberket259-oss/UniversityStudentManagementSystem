package com.university.dao;

import com.university.model.Student;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Set;  

public interface StudentDAO {

    Long insert(Student student);
    void batchInsert(List<Student> students, Connection conn) throws SQLException;
    Optional<Student> findById(Long id);
    Optional<Student> findByRegistrationNumber(String registrationNumber);
    Optional<Student> findByUserId(Long userId);
    List<Student> findAll(int page, int pageSize);
    int countAll();
    boolean update(Student student);
    boolean updateGpa(Long studentId, double newGpa);
    boolean softDelete(Long studentId, Long deletedBy);
    boolean hardDelete(Long studentId);
    List<Student> findByDepartment(Long departmentId, int page, int pageSize);
    List<Student> findByCampus(Long campusId, int page, int pageSize);

    /** Paginated search (existing). */
    List<Student> search(String keyword, int page, int pageSize);

    /**
     * Lightweight search for autocomplete.
     * Returns up to {@code maxResults} matching students.
     */
    List<Student> search(String query, int maxResults);
    // inside com.university.dao.StudentDAO interface
/**
 * Returns IDs of courses the student has passed.
 */
Set<Long> getPassedCourseIds(Long studentId);

    int countByStatus(String status);
    
boolean updatePhotoPath(Long studentId, String photoPath);
    
    
}