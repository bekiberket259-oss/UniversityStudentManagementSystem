package com.university.service;

import com.university.model.Document;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;

public interface DocumentService {
    Long uploadDocument(InputStream inputStream, String fileName, String mimeType,
                        long fileSize, Long studentId, Long uploadedBy, String description) throws Exception;
    Optional<Document> getDocumentById(Long documentId);
    List<Document> getDocumentsByStudent(Long studentId, int page, int pageSize);
    Optional<InputStream> getDocumentStream(Long documentId);
    boolean deleteDocument(Long documentId, Long deletedBy);
    List<Document> getAllDocuments(int page, int pageSize);
    long countAllDocuments();
}