package com.university.rmi;

import com.university.model.Student;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface RemoteStudentService extends Remote {

    Long addStudent(String authToken, Student student) throws RemoteException;

    void updateStudent(String authToken, Student student) throws RemoteException;

    void deleteStudent(String authToken, Long studentId, Long deletedBy) throws RemoteException;

    Student getStudentById(String authToken, Long studentId) throws RemoteException;

    List<Student> searchStudents(String authToken, String keyword, int page, int pageSize) throws RemoteException;

    List<Student> getAllStudents(String authToken, int page, int pageSize) throws RemoteException;

    long countAll(String authToken) throws RemoteException;

    List<Long> addStudents(String authToken, List<Student> students) throws RemoteException;
}