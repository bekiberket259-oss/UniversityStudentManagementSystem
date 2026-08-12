package com.university.service.impl;

import com.university.dao.AttendanceDAO;
import com.university.dao.CourseDAO;
import com.university.dao.CourseOfferingDAO;
import com.university.dao.EnrollmentDAO;
import com.university.dao.GradeDAO;
import com.university.dao.StudentDAO;
import com.university.dao.impl.AttendanceDAOImpl;
import com.university.dao.impl.CourseDAOImpl;
import com.university.dao.impl.CourseOfferingDAOImpl;
import com.university.dao.impl.EnrollmentDAOImpl;
import com.university.dao.impl.GradeDAOImpl;
import com.university.dao.impl.StudentDAOImpl;
import com.university.dto.AttendanceSummaryDTO;
import com.university.dto.AvailableOfferingDTO;
import com.university.dto.CourseGradeDTO;
import com.university.dto.EnrollmentHistoryDTO;
import com.university.dto.EnrollmentStatsDTO;
import com.university.dto.GradeDistributionDTO;
import com.university.dto.GradeReportDTO;
import com.university.dto.SemesterGradeDTO;
import com.university.model.Attendance;
import com.university.model.Course;
import com.university.model.CourseOffering;
import com.university.model.Enrollment;
import com.university.model.Grade;
import com.university.model.Student;
import com.university.service.EnrollmentService;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentDAO enrollmentDAO;
    private final StudentDAO studentDAO;
    private final AttendanceDAO attendanceDAO;
    private final CourseOfferingDAO courseOfferingDAO;
    private final CourseDAO courseDAO;
    private final GradeDAO gradeDAO;                     // NEW

    private static final Set<String> ALLOWED_SORT_COLUMNS = Set.of(
            "courseCode", "credits", "enrollmentDate", "status"
    );

    // No‑arg constructor
    public EnrollmentServiceImpl() {
        this.enrollmentDAO = new EnrollmentDAOImpl();
        this.studentDAO = new StudentDAOImpl();
        this.attendanceDAO = new AttendanceDAOImpl();
        this.courseOfferingDAO = new CourseOfferingDAOImpl();
        this.courseDAO = new CourseDAOImpl();
        this.gradeDAO = new GradeDAOImpl();              // NEW
    }

    // Constructor for dependency injection
    public EnrollmentServiceImpl(EnrollmentDAO enrollmentDAO,
                                 StudentDAO studentDAO,
                                 AttendanceDAO attendanceDAO,
                                 CourseOfferingDAO courseOfferingDAO,
                                 CourseDAO courseDAO,
                                 GradeDAO gradeDAO) {    // NEW parameter
        this.enrollmentDAO = enrollmentDAO;
        this.studentDAO = studentDAO;
        this.attendanceDAO = attendanceDAO;
        this.courseOfferingDAO = courseOfferingDAO;
        this.courseDAO = courseDAO;
        this.gradeDAO = gradeDAO;                       // NEW
    }

    @Override
    public Long enrollStudent(Long studentId, Long courseOfferingId) {
        if (enrollmentDAO.isAlreadyEnrolled(studentId, courseOfferingId)) {
            throw new IllegalStateException("Student already enrolled");
        }
        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(studentId);
        enrollment.setCourseOfferingId(courseOfferingId);
        enrollment.setEnrollmentDate(LocalDateTime.now());
        enrollment.setStatus(Enrollment.Status.ENROLLED);
        return enrollmentDAO.insert(enrollment);
    }

    @Override
    public void dropCourse(Long enrollmentId) {
        Optional<Enrollment> enr = enrollmentDAO.findById(enrollmentId);
        if (enr.isPresent()) {
            Enrollment e = enr.get();
            e.setStatus(Enrollment.Status.DROPPED);
            enrollmentDAO.updateStatus(e);
        }
    }

    @Override
    public boolean isAlreadyEnrolled(Long studentId, Long courseOfferingId) {
        return enrollmentDAO.isAlreadyEnrolled(studentId, courseOfferingId);
    }

    @Override
    public Optional<Enrollment> getEnrollmentById(Long enrollmentId) {
        return enrollmentDAO.findById(enrollmentId);
    }

    @Override
    public List<Enrollment> findByStudentId(Long studentId) {
        return enrollmentDAO.findByStudentId(studentId);
    }

    @Override
    public List<Enrollment> findByCourseOfferingId(Long courseOfferingId) {
        return enrollmentDAO.findByCourseOfferingId(courseOfferingId);
    }

    @Override
    public List<Enrollment> getAllEnrollments(int page, int pageSize) {
        if (page < 1) page = 1;
        if (pageSize > 100) pageSize = 100;
        return enrollmentDAO.findAll(page, pageSize);
    }

    @Override
    public long countAll() {
        return enrollmentDAO.countAll();
    }

    @Override
    public List<Map<String, Object>> getEnrolledStudentsForOffering(Long courseOfferingId, String date) {
        List<Enrollment> enrollments = enrollmentDAO.findByCourseOfferingId(courseOfferingId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Enrollment enr : enrollments) {
            Optional<Student> studentOpt = studentDAO.findById(enr.getStudentId());
            if (studentOpt.isEmpty()) continue;
            Student s = studentOpt.get();
            Map<String, Object> map = new HashMap<>();
            map.put("studentId", s.getId());
            map.put("fullName", s.getFullName());
            map.put("registrationNumber", s.getRegistrationNumber());
            if (date != null && !date.isBlank()) {
                LocalDate localDate = LocalDate.parse(date);
                List<Attendance> existing = attendanceDAO.findByStudentAndOffering(s.getId(), courseOfferingId);
                Optional<Attendance> today = existing.stream()
                        .filter(a -> a.getDate().equals(localDate))
                        .findFirst();
                map.put("currentStatus", today.map(a -> a.getStatus().name()).orElse(""));
                map.put("remarks", today.map(Attendance::getRemarks).orElse(""));
            } else {
                map.put("currentStatus", "");
                map.put("remarks", "");
            }
            result.add(map);
        }
        return result;
    }

    @Override
    public List<Long> getEnrolledStudentIds(Long courseOfferingId) {
        return enrollmentDAO.findByCourseOfferingId(courseOfferingId).stream()
                .map(Enrollment::getStudentId)
                .collect(Collectors.toList());
    }

    @Override
    public void withdrawEnrollment(Long enrollmentId, Long studentUserId) throws Exception {
        Optional<Student> studentOpt = studentDAO.findByUserId(studentUserId);
        if (studentOpt.isEmpty()) {
            throw new IllegalArgumentException("Student record not found");
        }
        Long studentId = studentOpt.get().getId();

        Enrollment enrollment = enrollmentDAO.findById(enrollmentId)
            .orElseThrow(() -> new IllegalArgumentException("Enrollment not found"));

        if (!studentId.equals(enrollment.getStudentId())) {
            throw new IllegalArgumentException("You are not authorized to withdraw this enrollment");
        }

        if (!"ENROLLED".equals(enrollment.getStatus().name())) {
            throw new IllegalArgumentException("This enrollment is not active");
        }

        Optional<CourseOffering> offeringOpt = courseOfferingDAO.findById(enrollment.getCourseOfferingId());
        if (offeringOpt.isPresent()) {
            CourseOffering offering = offeringOpt.get();
            LocalDateTime deadline = offering.getWithdrawalDeadline();
            if (deadline != null && LocalDateTime.now().isAfter(deadline)) {
                throw new IllegalArgumentException("The withdrawal deadline for this course has passed");
            }
        }

        boolean withdrawn = enrollmentDAO.withdrawEnrollment(enrollmentId);
        if (!withdrawn) {
            throw new RuntimeException("Withdrawal failed – the enrollment may have been modified concurrently");
        }
    }

    @Override
    public List<AvailableOfferingDTO> getAvailableOfferingsForStudent(Long studentId) {
        List<CourseOffering> activeOfferings = courseOfferingDAO.findAllActive();
        if (activeOfferings.isEmpty()) return Collections.emptyList();

        List<Enrollment> studentEnrollments = enrollmentDAO.findByStudentId(studentId);

        Set<Long> enrolledOfferingIds = studentEnrollments.stream()
                .map(Enrollment::getCourseOfferingId)
                .collect(Collectors.toSet());

        Set<Long> courseIds = activeOfferings.stream()
                .map(CourseOffering::getCourseId)
                .collect(Collectors.toSet());
        Map<Long, Course> courseMap = courseDAO.findByIds(new ArrayList<>(courseIds));

        Map<Long, List<Long>> prerequisitesMap = courseDAO.findPrerequisitesForCourses(courseIds);
        Set<Long> completedCourseIds = studentDAO.getPassedCourseIds(studentId);

        List<AvailableOfferingDTO> result = new ArrayList<>();
        for (CourseOffering offering : activeOfferings) {
            Course course = courseMap.get(offering.getCourseId());
            if (course == null) continue;

            AvailableOfferingDTO dto = new AvailableOfferingDTO();
            dto.setId(offering.getId());
            dto.setCourseCode(course.getCode());
            dto.setCourseTitle(course.getTitle());
            dto.setCredits(course.getCredits() != null ? course.getCredits().intValue() : 0);

            int seats = offering.getCapacity() - offering.getEnrolledCount();
            dto.setSeatsAvailable(Math.max(0, seats));
            dto.setAlreadyEnrolled(enrolledOfferingIds.contains(offering.getId()));

            List<Long> prereqCourseIds = prerequisitesMap.getOrDefault(course.getId(), Collections.emptyList());
            List<AvailableOfferingDTO.PrerequisiteStatus> prereqStatuses = new ArrayList<>();
            boolean allPrereqsMet = true;
            for (Long prereqId : prereqCourseIds) {
                Course prereqCourse = courseMap.get(prereqId);
                if (prereqCourse == null) continue;
                boolean met = completedCourseIds.contains(prereqId);
                prereqStatuses.add(new AvailableOfferingDTO.PrerequisiteStatus(prereqCourse.getCode(), met));
                if (!met) allPrereqsMet = false;
            }
            dto.setPrerequisites(prereqStatuses);

            String schedule = offering.getSchedule();
            dto.setSchedule(schedule != null ? schedule : "Schedule not available");

            boolean canEnroll = !dto.isAlreadyEnrolled()
                    && allPrereqsMet
                    && seats > 0
                    && !hasScheduleConflict(studentEnrollments, offering)
                    && isEnrollmentPeriodOpen(offering);
            dto.setCanEnroll(canEnroll);

            boolean waitlistAllowed = (seats == 0) && offering.isWaitlistEnabled();
            dto.setWaitlistAllowed(waitlistAllowed);

            result.add(dto);
        }
        return result;
    }

    @Override
    public Map<String, Object> getEnrollmentHistory(Long studentId, int page, int pageSize,
                                                    String search, String status, String sort) {
        if (sort == null || !ALLOWED_SORT_COLUMNS.contains(sort)) {
            sort = "enrollmentDate";
        }

        List<Object[]> rows = enrollmentDAO.findHistoryByStudentId(studentId, page, pageSize,
                search, status, sort);
        long total = enrollmentDAO.countHistoryByStudentId(studentId, search, status);

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");
        List<EnrollmentHistoryDTO> list = new ArrayList<>();
        for (Object[] row : rows) {
            EnrollmentHistoryDTO dto = new EnrollmentHistoryDTO();
            Long enrollmentId = (Long) row[0];
            dto.setPublicId("ENR-" + enrollmentId);

            dto.setCourseCode((String) row[1]);
            dto.setCourseTitle((String) row[2]);
            dto.setCredits(((Number) row[3]).intValue());
            dto.setInstructorName((String) row[4]);
            dto.setAcademicYear((String) row[5]);
            dto.setSemester((String) row[6]);

            Timestamp ts = (Timestamp) row[7];
            if (ts != null) {
                dto.setFormattedEnrollmentDate(ts.toLocalDateTime().format(dateFormatter));
            } else {
                dto.setFormattedEnrollmentDate("—");
            }

            dto.setStatus((String) row[8]);

            Boolean published = row[11] != null && (Boolean) row[11];
            if (published && row[9] != null) {
                dto.setGradeLetter((String) row[9]);
                if (row[10] != null) {
                    dto.setGradePoint(((Number) row[10]).doubleValue());
                }
            }
            list.add(dto);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return result;
    }

    @Override
    public GradeReportDTO getGradeReport(Long studentId) {
        List<Object[]> rows = enrollmentDAO.findHistoryByStudentId(
                studentId, 1, Integer.MAX_VALUE, null, "COMPLETED", "enrollmentDate");

        Map<String, SemesterGradeDTO> semesterMap = new LinkedHashMap<>();
        int totalCredits = 0;
        int completedCredits = 0;
        double totalGradePoints = 0.0;

        for (Object[] row : rows) {
            String courseCode = (String) row[1];
            String courseTitle = (String) row[2];
            int credits = ((Number) row[3]).intValue();
            String academicYear = (String) row[5];
            String semesterName = (String) row[6];
            String gradeLetter = (String) row[9];
            Double gradePoint = (Double) row[10];
            Boolean published = row[11] != null && (Boolean) row[11];

            if (!published || gradeLetter == null || gradePoint == null) continue;

            totalCredits += credits;
            if (!"F".equalsIgnoreCase(gradeLetter)) {
                completedCredits += credits;
            }
            totalGradePoints += gradePoint * credits;

            String courseStatus = "F".equalsIgnoreCase(gradeLetter) ? "FAILED" : "PASSED";

            String key = academicYear + "||" + semesterName;
            SemesterGradeDTO sem = semesterMap.computeIfAbsent(key, k -> {
                SemesterGradeDTO s = new SemesterGradeDTO();
                s.setAcademicYear(academicYear);
                s.setName(semesterName);
                s.setCourses(new ArrayList<>());
                return s;
            });

            CourseGradeDTO courseGrade = new CourseGradeDTO();
            courseGrade.setCourseCode(courseCode);
            courseGrade.setCourseTitle(courseTitle);
            courseGrade.setCredits(credits);
            courseGrade.setGradeLetter(gradeLetter);
            courseGrade.setGradePoint(String.format("%.1f", gradePoint));
            courseGrade.setStatus(courseStatus);

            sem.getCourses().add(courseGrade);
            sem.setTotalCredits(sem.getTotalCredits() + credits);
            if (!"F".equalsIgnoreCase(gradeLetter)) {
                sem.setCreditsEarned(sem.getCreditsEarned() + credits);
            }
        }

        for (SemesterGradeDTO sem : semesterMap.values()) {
            double semPoints = 0.0;
            for (CourseGradeDTO c : sem.getCourses()) {
                Double gp = null;
                try { gp = Double.parseDouble(c.getGradePoint()); } catch (Exception ignored) {}
                if (gp != null) semPoints += gp * c.getCredits();
            }
            double semGpa = sem.getTotalCredits() > 0 ? semPoints / sem.getTotalCredits() : 0.0;
            sem.setGpa(String.format("%.2f", semGpa));
        }

        double cumulative = totalCredits > 0 ? totalGradePoints / totalCredits : 0.0;
        String cumulativeGpa = String.format("%.2f", cumulative);
        String standing = cumulative >= 2.0 ? "Good Standing" : "Probation";

        String transcriptId = "TR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String generatedDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm"));
        String validUntil = LocalDateTime.now().plusYears(1).format(DateTimeFormatter.ofPattern("MMM dd, yyyy"));
        String verificationCode = UUID.randomUUID().toString().substring(0, 12).toUpperCase();

        Optional<Student> studentOpt = studentDAO.findById(studentId);
        String admissionYear = "";
        String studyLevel = "";
        if (studentOpt.isPresent()) {
            admissionYear = studentOpt.get().getDob() != null ?
                    String.valueOf(studentOpt.get().getDob().getYear()) : "N/A";
            studyLevel = "Year " + (studentOpt.get().getYear() > 0 ? studentOpt.get().getYear() : "N/A");
        }

        GradeReportDTO report = new GradeReportDTO();
        report.setCumulativeGpa(cumulativeGpa);
        report.setTotalCredits(totalCredits);
        report.setCompletedCredits(completedCredits);
        report.setAcademicStanding(standing);
        report.setSemesters(new ArrayList<>(semesterMap.values()));
        report.setAdmissionYear(admissionYear);
        report.setStudyLevel(studyLevel);
        report.setTranscriptId(transcriptId);
        report.setGeneratedDate(generatedDate);
        report.setValidUntil(validUntil);
        report.setVerificationCode(verificationCode);

        return report;
    }

    private boolean hasScheduleConflict(List<Enrollment> studentEnrollments, CourseOffering offering) {
        return false;
    }

    private boolean isEnrollmentPeriodOpen(CourseOffering offering) {
        return true;
    }

    @Override
    public List<AttendanceSummaryDTO> getAttendanceSummary(Long offeringId) {
        List<Enrollment> enrollments = enrollmentDAO.findByCourseOfferingId(offeringId);
        if (enrollments.isEmpty()) {
            return Collections.emptyList();
        }

        List<AttendanceSummaryDTO> summaryList = new ArrayList<>();
        final double MIN_GOOD_PERCENTAGE = 75.0;

        for (Enrollment enr : enrollments) {
            Optional<Student> studentOpt = studentDAO.findById(enr.getStudentId());
            if (studentOpt.isEmpty()) continue;
            Student student = studentOpt.get();

            List<Attendance> attendanceRecords = attendanceDAO.findByStudentAndOffering(
                    student.getId(), offeringId);

            int total = attendanceRecords.size();
            int present = 0, absent = 0, late = 0, excused = 0;

            for (Attendance att : attendanceRecords) {
                if (att.getStatus() == null) continue;
                switch (att.getStatus()) {
                    case PRESENT: present++; break;
                    case ABSENT: absent++; break;
                    case LATE: late++; break;
                    case EXCUSED: excused++; break;
                }
            }

            double percentage = total > 0 ? (present + late + excused) * 100.0 / total : 0;
            AttendanceSummaryDTO dto = new AttendanceSummaryDTO();
            dto.setRegistrationNumber(student.getRegistrationNumber());
            dto.setFullName(student.getFullName());
            dto.setTotalSessions(total);
            dto.setPresentCount(present);
            dto.setAbsentCount(absent);
            dto.setLateCount(late);
            dto.setExcusedCount(excused);
            dto.setAttendancePercentage(Math.round(percentage * 10.0) / 10.0);
            dto.setAttendanceStatus(percentage >= MIN_GOOD_PERCENTAGE ? "GOOD" : "LOW");
            summaryList.add(dto);
        }

        return summaryList;
    }

    @Override
    public EnrollmentStatsDTO getEnrollmentStats(Long offeringId) {
        CourseOffering offering = courseOfferingDAO.findById(offeringId)
                .orElseThrow(() -> new IllegalArgumentException("Offering not found"));

        int capacity = offering.getCapacity();
        int enrolledCount = offering.getEnrolledCount();
        int available = Math.max(0, capacity - enrolledCount);
        int enrollmentPercentage = (capacity > 0) ? (enrolledCount * 100) / capacity : 0;

        Map<String, Long> statusCountsMap = enrollmentDAO.countByStatusForOffering(offeringId);

        long total = enrolledCount > 0 ? enrolledCount : statusCountsMap.values().stream()
                .mapToLong(Long::longValue).sum();
        List<EnrollmentStatsDTO.StatusCount> statusList = new ArrayList<>();
        for (Map.Entry<String, Long> entry : statusCountsMap.entrySet()) {
            int pct = (total > 0) ? (int) ((entry.getValue() * 100) / total) : 0;
            statusList.add(new EnrollmentStatsDTO.StatusCount(entry.getKey(), entry.getValue(), pct));
        }

        EnrollmentStatsDTO dto = new EnrollmentStatsDTO();
        dto.setCapacity(capacity);
        dto.setEnrolled(enrolledCount);
        dto.setAvailable(available);
        dto.setEnrollmentPercentage(enrollmentPercentage);
        dto.setStatusCounts(statusList);
        return dto;
    }

    @Override
    public GradeDistributionDTO getGradeDistribution(Long offeringId) {
        List<Enrollment> enrollments = enrollmentDAO.findByCourseOfferingId(offeringId);
        if (enrollments.isEmpty()) return null;

        LinkedHashMap<String, Long> gradeCounts = new LinkedHashMap<>();
        String[] orderedGrades = {"A+", "A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D+", "D", "F"};
        for (String g : orderedGrades) {
            gradeCounts.put(g, 0L);
        }

        double totalGradePoints = 0.0;
        int gradedStudents = 0;
        int passedStudents = 0;

        for (Enrollment enr : enrollments) {
            if (enr.getGradeId() == null) continue;

            Optional<Grade> gradeOpt = gradeDAO.findById(enr.getGradeId());
            if (gradeOpt.isEmpty()) continue;

            Grade grade = gradeOpt.get();
            String letter = grade.getLetterGrade();
            if (letter != null && gradeCounts.containsKey(letter)) {
                gradeCounts.merge(letter, 1L, Long::sum);
            }

            if (grade.getGradePoint() != null) {
                totalGradePoints += grade.getGradePoint();
            }
            gradedStudents++;
            if (!"F".equalsIgnoreCase(letter)) {
                passedStudents++;
            }
        }

        List<GradeDistributionDTO.GradeCount> list = new ArrayList<>();
        for (Map.Entry<String, Long> entry : gradeCounts.entrySet()) {
            int pct = gradedStudents > 0 ? (int) ((entry.getValue() * 100) / gradedStudents) : 0;
            list.add(new GradeDistributionDTO.GradeCount(entry.getKey(), entry.getValue(), pct));
        }

        String avgGpa = gradedStudents > 0 ? String.format("%.2f", totalGradePoints / gradedStudents) : "0.00";
        int passRate = gradedStudents > 0 ? (passedStudents * 100) / gradedStudents : 0;

        GradeDistributionDTO dto = new GradeDistributionDTO();
        dto.setTotalStudents(gradedStudents);
        dto.setAverageGpa(avgGpa);
        dto.setPassRate(passRate);
        dto.setGradeCounts(list);
        return dto;
    }
}