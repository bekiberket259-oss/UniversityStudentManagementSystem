package com.university.rmi;

import com.university.model.Enrollment;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface RemoteEnrollmentService extends Remote {

    boolean isStudentEnrolled(String authToken, Long studentId, Long offeringId) throws RemoteException;

    Long enrollStudent(String authToken, Long studentId, Long courseOfferingId) throws RemoteException;

    void dropCourse(String authToken, Long enrollmentId) throws RemoteException;

    Enrollment getEnrollmentById(String authToken, Long enrollmentId) throws RemoteException;

    List<Enrollment> getEnrollmentsByStudent(String authToken, Long studentId) throws RemoteException;

    List<Enrollment> getEnrollmentsByCourse(String authToken, Long courseId) throws RemoteException;

    List<Enrollment> getAllEnrollments(String authToken, int page, int pageSize) throws RemoteException;

    long countAll(String authToken) throws RemoteException;
}