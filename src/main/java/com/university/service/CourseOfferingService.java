package com.university.service;

import com.university.model.CourseOffering;
import java.util.List;
import java.util.Optional;

public interface CourseOfferingService {

    /** Returns all non‑deleted, active course offerings (for admins). */
    List<CourseOffering> getAllActiveOfferings();

    /** Returns all offerings assigned to a specific instructor. */
    List<CourseOffering> getOfferingsByInstructor(Long instructorUserId);

    /** Returns a single offering by its ID, enriched with course/semester names. */
    Optional<CourseOffering> getOfferingById(Long offeringId);
}