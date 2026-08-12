package com.university.service;

import com.university.model.AcademicYear;
import com.university.model.Semester;
import com.university.model.Semester.TermType;

import java.util.List;
import java.util.Optional;

/**
 * Manages academic years and semesters.
 */
public interface AcademicTermService {

    // ---- Academic Year ----
    Long createAcademicYear(AcademicYear year);
    void updateAcademicYear(AcademicYear year);
    void deleteAcademicYear(Long yearId, Long deletedBy);
    Optional<AcademicYear> getAcademicYearById(Long yearId);
    List<AcademicYear> getAllAcademicYears(int page, int pageSize);
    long countAcademicYears();

    /** Sets the given academic year as the current one. */
    void setCurrentAcademicYear(Long yearId);
    Optional<AcademicYear> getCurrentAcademicYear();

    // ---- Semester ----
    Long createSemester(Semester semester);
    void updateSemester(Semester semester);
    void deleteSemester(Long semesterId, Long deletedBy);
    Optional<Semester> getSemesterById(Long semesterId);
    List<Semester> getSemestersByAcademicYear(Long yearId);
    List<Semester> getSemestersByTermType(Long yearId, TermType termType);
    long countSemesters();

    /** Sets the given semester as the current one. */
    void setCurrentSemester(Long semesterId);
    Optional<Semester> getCurrentSemester();
}