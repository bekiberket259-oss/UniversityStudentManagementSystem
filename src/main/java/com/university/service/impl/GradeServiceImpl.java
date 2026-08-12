package com.university.service.impl;

import com.university.dao.GradeDAO;
import com.university.dao.impl.GradeDAOImpl;
import com.university.model.Grade;
import com.university.service.GradeService;

import java.util.List;
import java.util.Optional;

public class GradeServiceImpl implements GradeService {

    private final GradeDAO gradeDAO = new GradeDAOImpl();

    @Override
    public Long createGrade(Grade grade) { return gradeDAO.insert(grade); }
    @Override
    public void updateGrade(Grade grade) { gradeDAO.update(grade); }
    @Override
    public Optional<Grade> getGradeById(Long gradeId) { return gradeDAO.findById(gradeId); }
    @Override
    public Optional<Grade> getGradeByEnrollmentId(Long enrollmentId) { return gradeDAO.findByEnrollmentId(enrollmentId); }
    @Override
    public List<Grade> getGradesByStudent(Long studentId) { return gradeDAO.findByStudentId(studentId); }
    @Override
    public List<Grade> getGradesByCourseOffering(Long courseOfferingId) { return gradeDAO.findByCourseOfferingId(courseOfferingId); }
    @Override
    public List<Grade> getGradesByInstructor(Long instructorUserId, int page, int pageSize) { return gradeDAO.findByInstructor(instructorUserId, page, pageSize); }
    @Override
    public List<Grade> getAllGrades(int page, int pageSize) { return gradeDAO.findAll(page, pageSize); }
    @Override
    public int countApprovedByStudent(Long studentId) { return gradeDAO.countApprovedByStudent(studentId); }
    @Override
    public long countAll() { return 0; }
}