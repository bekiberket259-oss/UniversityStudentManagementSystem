package com.university.service.impl;

import com.university.dao.StudentDAO;
import com.university.dao.impl.StudentDAOImpl;
import com.university.model.Student;
import com.university.service.StudentService;

import java.util.*;
import java.util.stream.Collectors;

public class StudentServiceImpl implements StudentService {

    private final StudentDAO studentDAO;

    // No‑arg constructor
    public StudentServiceImpl() {
        this.studentDAO = new StudentDAOImpl();
    }

    // Constructor for dependency injection
    public StudentServiceImpl(StudentDAO studentDAO) {
        this.studentDAO = studentDAO;
    }

    // ========== Existing methods ==========

    @Override
    public Long createStudent(Student student) {
        validateStudent(student);
        if (studentDAO.findByRegistrationNumber(student.getRegistrationNumber()).isPresent()) {
            throw new IllegalArgumentException("Registration number already exists");
        }
        return studentDAO.insert(student);
    }

    @Override
    public void updateStudent(Student student) {
        if (student.getId() == null) throw new IllegalArgumentException("ID required");
        validateStudent(student);
        studentDAO.update(student);
    }

    @Override
    public void deleteStudent(Long studentId, Long deletedBy) {
        studentDAO.softDelete(studentId, deletedBy);
    }

    @Override
    public Optional<Student> getStudentById(Long studentId) {
        return studentDAO.findById(studentId);
    }

    @Override
    public Optional<Student> getStudentByRegistrationNumber(String regNumber) {
        return studentDAO.findByRegistrationNumber(regNumber);
    }

    @Override
    public List<Student> getAllStudents(int page, int pageSize) {
        if (page < 1) page = 1;
        if (pageSize > 100) pageSize = 100;
        return studentDAO.findAll(page, pageSize);
    }

    @Override
    public long countAll() {
        return studentDAO.countAll();
    }

    @Override
    public long countByStatus(String status) {
        return studentDAO.countByStatus(status);
    }

    @Override
    public List<Student> searchStudents(String keyword, int page, int pageSize) {
        if (keyword == null || keyword.isBlank()) return getAllStudents(page, pageSize);
        if (page < 1) page = 1;
        if (pageSize > 100) pageSize = 100;
        return studentDAO.search(keyword, page, pageSize);
    }

    // ========== NEW method for autocomplete ==========
    @Override
    public List<Student> searchStudents(String query, int maxResults) {
        if (query == null || query.isBlank()) {
            return Collections.emptyList();
        }
        return studentDAO.search(query.trim(), maxResults);
    }

    @Override
    public List<Student> getStudentsByDepartment(Long departmentId, int page, int pageSize) {
        if (page < 1) page = 1;
        if (pageSize > 100) pageSize = 100;
        return studentDAO.findByDepartment(departmentId, page, pageSize);
    }

    // ========== NEW method for dropdown ==========

    @Override
    public List<Map<String, Object>> getAllStudentsForDropdown() {
        return studentDAO.findAll(1, Integer.MAX_VALUE).stream()
                .map(s -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", s.getId());
                    map.put("fullName", s.getFullName());
                    map.put("registrationNumber", s.getRegistrationNumber());
                    return map;
                })
                .collect(Collectors.toList());
    }

    // ========== Private helper ==========
    private void validateStudent(Student s) {
        if (s == null) throw new IllegalArgumentException("Student null");
        if (s.getRegistrationNumber() == null || s.getRegistrationNumber().isBlank())
            throw new IllegalArgumentException("Registration number required");
        if (s.getFullName() == null || s.getFullName().isBlank())
            throw new IllegalArgumentException("Full name required");
        if (s.getDob() == null) throw new IllegalArgumentException("DOB required");
        if (s.getDepartmentId() == null || s.getCampusId() == null)
            throw new IllegalArgumentException("Department and Campus required");
    }
    @Override
public Optional<Student> getStudentByUserId(Long userId) {
    return studentDAO.findByUserId(userId);
}
@Override
public void updatePhoto(Long studentId, String photoPath) {
    Student s = studentDAO.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student not found"));
    s.setPhotoPath(photoPath);
    studentDAO.update(s);   // or a dedicated updatePhoto method
}






}