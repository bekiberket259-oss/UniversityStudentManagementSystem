package com.university.service.impl;

import com.university.dao.AttendanceDAO;
import com.university.dao.CourseDAO;
import com.university.dao.CourseOfferingDAO;
import com.university.dao.StudentDAO;
import com.university.dao.impl.AttendanceDAOImpl;
import com.university.dao.impl.CourseDAOImpl;
import com.university.dao.impl.CourseOfferingDAOImpl;
import com.university.dao.impl.StudentDAOImpl;
import com.university.database.DBConnection;
import com.university.model.Attendance;
import com.university.model.Course;
import com.university.model.CourseOffering;
import com.university.model.Student;
import com.university.service.AttendanceService;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceDAO attendanceDAO;
    private final StudentDAO studentDAO;
    private final CourseOfferingDAO courseOfferingDAO;
    private final CourseDAO courseDAO;

    public AttendanceServiceImpl() {
        this.attendanceDAO      = new AttendanceDAOImpl();
        this.studentDAO         = new StudentDAOImpl();
        this.courseOfferingDAO  = new CourseOfferingDAOImpl();
        this.courseDAO          = new CourseDAOImpl();
    }

    public AttendanceServiceImpl(AttendanceDAO attendanceDAO,
                                 StudentDAO studentDAO,
                                 CourseOfferingDAO courseOfferingDAO,
                                 CourseDAO courseDAO) {
        this.attendanceDAO      = attendanceDAO;
        this.studentDAO         = studentDAO;
        this.courseOfferingDAO  = courseOfferingDAO;
        this.courseDAO          = courseDAO;
    }

    @Override
    public Long markAttendance(Attendance attendance) {
        return attendanceDAO.insert(attendance);
    }

    @Override
    public boolean updateAttendance(Attendance attendance) {
        return attendanceDAO.update(attendance);
    }

    @Override
    public Optional<Attendance> getAttendanceById(Long attendanceId) {
        return attendanceDAO.findById(attendanceId);
    }

    @Override
    public List<Attendance> getAttendanceByStudentAndOffering(Long studentId, Long courseOfferingId) {
        return attendanceDAO.findByStudentAndOffering(studentId, courseOfferingId);
    }

    @Override
    public List<Attendance> getAttendanceByOfferingAndDate(Long courseOfferingId, LocalDate date) {
        return attendanceDAO.findByOfferingAndDate(courseOfferingId, date);
    }

    @Override
    public List<Attendance> getAllAttendance(int page, int pageSize) {
        if (page < 1) page = 1;
        if (pageSize > 100) pageSize = 100;
        return attendanceDAO.findAll(page, pageSize);
    }

    @Override
    public double getAttendancePercentage(Long studentId, Long courseOfferingId) {
        return attendanceDAO.getAttendancePercentage(studentId, courseOfferingId);
    }

    @Override
    public long countAll() {
        return attendanceDAO.countAll();
    }

    // ---- Reporting methods ----

    @Override
    public List<Map<String, Object>> getAttendanceReportData(Long studentId, Long courseOfferingId,
                                                             LocalDate startDate, LocalDate endDate,
                                                             Attendance.Status status,
                                                             List<Long> allowedCourseOfferingIds,
                                                             int page, int pageSize) {
        List<Attendance> all = attendanceDAO.findAll(1, Integer.MAX_VALUE);
        return all.stream()
                .filter(a -> studentId == null || a.getStudentId().equals(studentId))
                .filter(a -> courseOfferingId == null || a.getCourseOfferingId().equals(courseOfferingId))
                .filter(a -> startDate == null || !a.getDate().isBefore(startDate))
                .filter(a -> endDate == null || !a.getDate().isAfter(endDate))
                .filter(a -> status == null || a.getStatus() == status)
                .filter(a -> allowedCourseOfferingIds == null ||
                              allowedCourseOfferingIds.contains(a.getCourseOfferingId()))
                .skip((long) (page - 1) * pageSize)
                .limit(pageSize)
                .map(this::toReportMap)
                .collect(Collectors.toList());
    }

    @Override
    public long countAttendanceReportData(Long studentId, Long courseOfferingId,
                                          LocalDate startDate, LocalDate endDate,
                                          Attendance.Status status,
                                          List<Long> allowedCourseOfferingIds) {
        List<Attendance> all = attendanceDAO.findAll(1, Integer.MAX_VALUE);
        return all.stream()
                .filter(a -> studentId == null || a.getStudentId().equals(studentId))
                .filter(a -> courseOfferingId == null || a.getCourseOfferingId().equals(courseOfferingId))
                .filter(a -> startDate == null || !a.getDate().isBefore(startDate))
                .filter(a -> endDate == null || !a.getDate().isAfter(endDate))
                .filter(a -> status == null || a.getStatus() == status)
                .filter(a -> allowedCourseOfferingIds == null ||
                              allowedCourseOfferingIds.contains(a.getCourseOfferingId()))
                .count();
    }

    @Override
    public Map<String, Object> getAttendanceSummary(Long studentId, Long courseOfferingId,
                                                    LocalDate startDate, LocalDate endDate,
                                                    Attendance.Status status,
                                                    List<Long> allowedCourseOfferingIds) {
        List<Attendance> all = attendanceDAO.findAll(1, Integer.MAX_VALUE);
        List<Attendance> filtered = all.stream()
                .filter(a -> studentId == null || a.getStudentId().equals(studentId))
                .filter(a -> courseOfferingId == null || a.getCourseOfferingId().equals(courseOfferingId))
                .filter(a -> startDate == null || !a.getDate().isBefore(startDate))
                .filter(a -> endDate == null || !a.getDate().isAfter(endDate))
                .filter(a -> status == null || a.getStatus() == status)
                .filter(a -> allowedCourseOfferingIds == null ||
                              allowedCourseOfferingIds.contains(a.getCourseOfferingId()))
                .collect(Collectors.toList());

        long total = filtered.size();
        long present = filtered.stream().filter(a -> a.getStatus() == Attendance.Status.PRESENT).count();
        long absent  = filtered.stream().filter(a -> a.getStatus() == Attendance.Status.ABSENT).count();
        long late    = filtered.stream().filter(a -> a.getStatus() == Attendance.Status.LATE).count();

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalCount", total);
        summary.put("presentCount", present);
        summary.put("absentCount", absent);
        summary.put("lateCount", late);
        summary.put("presentPercent", total > 0 ? Math.round(present * 100.0 / total) : 0);
        summary.put("absentPercent",  total > 0 ? Math.round(absent  * 100.0 / total) : 0);
        summary.put("latePercent",    total > 0 ? Math.round(late    * 100.0 / total) : 0);
        return summary;
    }

    @Override
    public boolean isInstructorOfOffering(Long instructorUserId, Long courseOfferingId) {
        Optional<CourseOffering> offering = courseOfferingDAO.findById(courseOfferingId);
        return offering.isPresent() && instructorUserId.equals(offering.get().getInstructorId());
    }

    @Override
    public void saveAttendanceBatch(List<Attendance> records) {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                for (Attendance att : records) {
                    attendanceDAO.insert(att, conn);
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw new RuntimeException("Batch attendance save failed", e);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // ---- Private helper ----
    private Map<String, Object> toReportMap(Attendance a) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", a.getId());
        map.put("date", a.getDate().toString());
        map.put("studentId", a.getStudentId());
        map.put("courseOfferingId", a.getCourseOfferingId());
        map.put("status", a.getStatus().name());
        map.put("remarks", a.getRemarks());

        Optional<Student> s = studentDAO.findById(a.getStudentId());
        map.put("studentName", s.map(Student::getFullName).orElse("Unknown"));
        map.put("registrationNumber", s.map(Student::getRegistrationNumber).orElse(""));

        Optional<CourseOffering> co = courseOfferingDAO.findById(a.getCourseOfferingId());
        if (co.isPresent()) {
            Optional<Course> c = courseDAO.findById(co.get().getCourseId());
            map.put("courseCode", c.map(Course::getCode).orElse(""));
            map.put("courseTitle", c.map(Course::getTitle).orElse(""));
        } else {
            map.put("courseCode", "");
            map.put("courseTitle", "");
        }
        return map;
    }
}