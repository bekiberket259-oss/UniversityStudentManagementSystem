package com.university.dao;

import com.university.model.Campus;
import java.util.List;
import java.util.Optional;

public interface CampusDAO {

    Long insert(Campus campus);
    Optional<Campus> findById(Long id);

    /** Paginated list of non‑deleted campuses. */
    List<Campus> findAll(int page, int pageSize);

    /** Returns **all** non‑deleted campuses (for dropdowns, etc.). */
    List<Campus> findAll();   // ← added

    int countAll();
    boolean update(Campus campus);
    boolean softDelete(Long campusId, Long deletedBy);
    boolean hardDelete(Long campusId);
    List<Campus> search(String keyword, int page, int pageSize);
    boolean setActiveStatus(Long campusId, boolean active);
}