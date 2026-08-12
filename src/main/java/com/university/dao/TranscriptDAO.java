package com.university.dao;

import com.university.model.Transcript;
import java.util.List;
import java.util.Optional;

public interface TranscriptDAO {

    Long insert(Transcript transcript);

    Optional<Transcript> findById(Long id);

    List<Transcript> findByStudentId(Long studentId);

    Optional<Transcript> findLatestByStudentId(Long studentId);

    boolean update(Transcript transcript);

    boolean softDelete(Long transcriptId, Long deletedBy);

    boolean hardDelete(Long transcriptId);

    int countByStudentId(Long studentId);

    /** Returns the total number of transcript records (all students). */
    long countAll();
}