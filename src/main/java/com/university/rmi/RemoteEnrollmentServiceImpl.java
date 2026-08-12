package com.university.rmi;

import com.university.model.Enrollment;
import com.university.service.EnrollmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class RemoteEnrollmentServiceImpl extends UnicastRemoteObject implements RemoteEnrollmentService {

    private static final Logger logger = LoggerFactory.getLogger(RemoteEnrollmentServiceImpl.class);
    private final transient EnrollmentService enrollmentService;
    private final transient SecurityTokenValidator tokenValidator;

    public RemoteEnrollmentServiceImpl(EnrollmentService enrollmentService, SecurityTokenValidator tokenValidator)
            throws RemoteException {
        super();
        this.enrollmentService = enrollmentService;
        this.tokenValidator = tokenValidator;
    }

    private void validateToken(String token) throws RemoteException {
        if (token == null || !tokenValidator.isValid(token)) {
            logger.warn("Invalid token");
            throw new RemoteException("Unauthorized");
        }
    }

    @Override
    public boolean isStudentEnrolled(String authToken, Long studentId, Long offeringId) throws RemoteException {
        validateToken(authToken);
        try { return enrollmentService.isAlreadyEnrolled(studentId, offeringId); }
        catch (Exception e) { throw new RemoteException("Check failed", e); }
    }

    @Override
    public Long enrollStudent(String authToken, Long studentId, Long courseOfferingId) throws RemoteException {
        validateToken(authToken);
        logger.info("Remote enroll student {} to offering {}", studentId, courseOfferingId);
        try { return enrollmentService.enrollStudent(studentId, courseOfferingId); }
        catch (Exception e) { throw new RemoteException("Enrollment failed", e); }
    }

    @Override
    public void dropCourse(String authToken, Long enrollmentId) throws RemoteException {
        validateToken(authToken);
        logger.info("Remote drop enrollment {}", enrollmentId);
        try { enrollmentService.dropCourse(enrollmentId); }
        catch (Exception e) { throw new RemoteException("Drop failed", e); }
    }

    @Override
    public Enrollment getEnrollmentById(String authToken, Long enrollmentId) throws RemoteException {
        validateToken(authToken);
        try { return enrollmentService.getEnrollmentById(enrollmentId).orElse(null); }
        catch (Exception e) { throw new RemoteException("Get enrollment failed", e); }
    }

    @Override
    public List<Enrollment> getEnrollmentsByStudent(String authToken, Long studentId) throws RemoteException {
        validateToken(authToken);
        try { return enrollmentService.findByStudentId(studentId); }
        catch (Exception e) { throw new RemoteException("List by student failed", e); }
    }

    @Override
    public List<Enrollment> getEnrollmentsByCourse(String authToken, Long courseId) throws RemoteException {
        validateToken(authToken);
        try { return enrollmentService.findByCourseOfferingId(courseId); }
        catch (Exception e) { throw new RemoteException("List by course failed", e); }
    }

    @Override
    public List<Enrollment> getAllEnrollments(String authToken, int page, int pageSize) throws RemoteException {
        validateToken(authToken);
        if (pageSize > 100) pageSize = 100;
        try { return enrollmentService.getAllEnrollments(page, pageSize); }
        catch (Exception e) { throw new RemoteException("List all failed", e); }
    }

    @Override
    public long countAll(String authToken) throws RemoteException {
        validateToken(authToken);
        try { return enrollmentService.countAll(); }
        catch (Exception e) { throw new RemoteException("Count failed", e); }
    }
}