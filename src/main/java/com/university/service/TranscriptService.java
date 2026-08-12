package com.university.service;

import com.university.model.Transcript;
import java.util.List;
import java.util.Optional;

public interface TranscriptService {

    Long generateTranscript(Long studentId, Long generatedBy, String description);

    Optional<Transcript> getTranscriptById(Long transcriptId);

    List<Transcript> getTranscriptsByStudent(Long studentId);

    Optional<Transcript> getLatestTranscript(Long studentId);

    void deleteTranscript(Long transcriptId, Long deletedBy);

    int countByStudent(Long studentId);

    /** Returns the total number of transcripts in the system. */
    long countAll();
}