package com.university.rmi;

import com.university.model.Student;
import com.university.service.StudentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class RemoteStudentServiceImpl extends UnicastRemoteObject implements RemoteStudentService {

    private static final Logger logger = LoggerFactory.getLogger(RemoteStudentServiceImpl.class);
    private final transient StudentService studentService;
    private final transient SecurityTokenValidator tokenValidator;

    public RemoteStudentServiceImpl(StudentService studentService, SecurityTokenValidator tokenValidator)
            throws RemoteException {
        super();
        this.studentService = studentService;
        this.tokenValidator = tokenValidator;
    }

    private void validateToken(String token) throws RemoteException {
        if (token == null || !tokenValidator.isValid(token)) {
            logger.warn("Invalid or missing security token");
            throw new RemoteException("Unauthorized");
        }
    }

    @Override
    public Long addStudent(String authToken, Student student) throws RemoteException {
        validateToken(authToken);
        logger.info("Remote addStudent");
        try { return studentService.createStudent(student); }
        catch (Exception e) { throw new RemoteException("Failed to create student", e); }
    }

    @Override
    public void updateStudent(String authToken, Student student) throws RemoteException {
        validateToken(authToken);
        logger.info("Remote updateStudent");
        try { studentService.updateStudent(student); }
        catch (Exception e) { throw new RemoteException("Failed to update student", e); }
    }

    @Override
    public void deleteStudent(String authToken, Long studentId, Long deletedBy) throws RemoteException {
        validateToken(authToken);
        logger.info("Remote deleteStudent");
        try { studentService.deleteStudent(studentId, deletedBy); }
        catch (Exception e) { throw new RemoteException("Failed to delete student", e); }
    }

    @Override
    public Student getStudentById(String authToken, Long studentId) throws RemoteException {
        validateToken(authToken);
        try { return studentService.getStudentById(studentId).orElse(null); }
        catch (Exception e) { throw new RemoteException("Failed to get student", e); }
    }

    @Override
    public List<Student> searchStudents(String authToken, String keyword, int page, int pageSize)
            throws RemoteException {
        validateToken(authToken);
        if (pageSize > 100) pageSize = 100;
        try { return studentService.searchStudents(keyword, page, pageSize); }
        catch (Exception e) { throw new RemoteException("Failed to search", e); }
    }

    @Override
    public List<Student> getAllStudents(String authToken, int page, int pageSize) throws RemoteException {
        validateToken(authToken);
        if (pageSize > 100) pageSize = 100;
        try { return studentService.getAllStudents(page, pageSize); }
        catch (Exception e) { throw new RemoteException("Failed to list", e); }
    }

    @Override
    public long countAll(String authToken) throws RemoteException {
        validateToken(authToken);
        try { return studentService.countAll(); }
        catch (Exception e) { throw new RemoteException("Failed to count", e); }
    }

    @Override
    public List<Long> addStudents(String authToken, List<Student> students) throws RemoteException {
        validateToken(authToken);
        if (students == null || students.isEmpty()) return new ArrayList<>();
        logger.info("Remote batch add {} students", students.size());
        try {
            List<Long> ids = new ArrayList<>();
            for (Student s : students) {
                ids.add(studentService.createStudent(s));
            }
            return ids;
        } catch (Exception e) { throw new RemoteException("Batch insert failed", e); }
    }
}