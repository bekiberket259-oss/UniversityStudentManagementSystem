package com.university.service.impl;

import com.university.dao.TranscriptDAO;
import com.university.dao.impl.TranscriptDAOImpl;
import com.university.model.Transcript;
import com.university.service.TranscriptService;

import java.util.List;
import java.util.Optional;

public class TranscriptServiceImpl implements TranscriptService {

    private final TranscriptDAO transcriptDAO;

    // No-arg constructor – uses the default DAO implementation
    public TranscriptServiceImpl() {
        this.transcriptDAO = new TranscriptDAOImpl();
    }

    // Constructor for dependency injection
    public TranscriptServiceImpl(TranscriptDAO transcriptDAO) {
        this.transcriptDAO = transcriptDAO;
    }

    @Override
    public Long generateTranscript(Long studentId, Long generatedBy, String description) {
        // Placeholder – implement later when transcript generation is needed
        return null;
    }

    @Override
    public Optional<Transcript> getTranscriptById(Long transcriptId) {
        return transcriptDAO.findById(transcriptId);
    }

    @Override
    public List<Transcript> getTranscriptsByStudent(Long studentId) {
        return transcriptDAO.findByStudentId(studentId);
    }

    @Override
    public Optional<Transcript> getLatestTranscript(Long studentId) {
        return transcriptDAO.findLatestByStudentId(studentId);
    }

    @Override
    public void deleteTranscript(Long transcriptId, Long deletedBy) {
        transcriptDAO.softDelete(transcriptId, deletedBy);
    }

    @Override
    public int countByStudent(Long studentId) {
        return transcriptDAO.countByStudentId(studentId);
    }

    @Override
    public long countAll() {
        return transcriptDAO.countAll();
    }
}