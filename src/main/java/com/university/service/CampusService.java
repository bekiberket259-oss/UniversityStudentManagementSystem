package com.university.service;

import com.university.model.Campus;
import java.util.List;
import java.util.Optional;

public interface CampusService {

    Long createCampus(Campus campus);
    void updateCampus(Campus campus);
    void deleteCampus(Long campusId, Long deletedBy);
    Optional<Campus> getCampusById(Long campusId);

    /** Paginated list of all non‑deleted campuses. */
    List<Campus> getAllCampuses(int page, int pageSize);

    /** Convenience method – returns all campuses without pagination (for dropdowns). */
    List<Campus> getAllCampuses();

    long countAll();
    List<Campus> searchCampuses(String keyword, int page, int pageSize);
    void setActiveStatus(Long campusId, boolean active);

    /** Checks whether a campus with the given ID exists (non‑deleted). */
    boolean existsById(Long id);
}