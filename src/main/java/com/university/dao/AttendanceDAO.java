package com.university.dao;

import com.university.model.Attendance;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceDAO {

    Long insert(Attendance attendance);

    /** Inserts using the given connection (for batch transactions). */
    Long insert(Attendance attendance, Connection conn) throws SQLException;

    Optional<Attendance> findById(Long id);

    List<Attendance> findByStudentAndOffering(Long studentId, Long courseOfferingId);

    List<Attendance> findByOfferingAndDate(Long courseOfferingId, LocalDate date);

    boolean update(Attendance attendance);

    boolean softDelete(Long attendanceId, Long deletedBy);

    boolean hardDelete(Long attendanceId);

    double getAttendancePercentage(Long studentId, Long courseOfferingId);

    int countPresentDays(Long studentId, Long courseOfferingId);

    int countTotalRecordsForOffering(Long courseOfferingId);

    List<Attendance> findAll(int page, int pageSize);

    long countAll();
}