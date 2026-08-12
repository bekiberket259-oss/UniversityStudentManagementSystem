package com.university.service;

import com.university.model.Attendance;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface AttendanceService {

    Long markAttendance(Attendance attendance);

    /** @return true if the update succeeded (version check passed) */
    boolean updateAttendance(Attendance attendance);

    Optional<Attendance> getAttendanceById(Long attendanceId);

    List<Attendance> getAttendanceByStudentAndOffering(Long studentId, Long courseOfferingId);

    List<Attendance> getAttendanceByOfferingAndDate(Long courseOfferingId, LocalDate date);

    List<Attendance> getAllAttendance(int page, int pageSize);

    double getAttendancePercentage(Long studentId, Long courseOfferingId);

    long countAll();

    // ---- Reporting methods ----
    List<Map<String, Object>> getAttendanceReportData(Long studentId, Long courseOfferingId,
                                                      LocalDate startDate, LocalDate endDate,
                                                      Attendance.Status status,
                                                      List<Long> allowedCourseOfferingIds,
                                                      int page, int pageSize);

    long countAttendanceReportData(Long studentId, Long courseOfferingId,
                                   LocalDate startDate, LocalDate endDate,
                                   Attendance.Status status,
                                   List<Long> allowedCourseOfferingIds);

    Map<String, Object> getAttendanceSummary(Long studentId, Long courseOfferingId,
                                            LocalDate startDate, LocalDate endDate,
                                            Attendance.Status status,
                                            List<Long> allowedCourseOfferingIds);

    boolean isInstructorOfOffering(Long instructorUserId, Long courseOfferingId);

    /** Saves a batch of attendance records in a single database transaction. */
    void saveAttendanceBatch(List<Attendance> records);
}