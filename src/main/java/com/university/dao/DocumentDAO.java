package com.university.dao;

import com.university.model.Document;
import java.util.List;
import java.util.Optional;

public interface DocumentDAO {
    Long insert(Document document);
    Optional<Document> findById(Long id);
    List<Document> findAll(int page, int pageSize);
    long countAll();
    List<Document> findByStudentId(Long studentId, int page, int pageSize);  // renamed to match impl
    boolean softDelete(Long documentId, Long deletedBy);
    Optional<String> getFilePath(Long documentId);   // instead of getStoredFileName
}