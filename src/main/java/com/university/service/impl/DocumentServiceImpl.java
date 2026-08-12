package com.university.service.impl;

import com.university.dao.DocumentDAO;
import com.university.dao.impl.DocumentDAOImpl;
import com.university.document.DocumentMetadata;
import com.university.document.FileStorageService;
import com.university.document.DocumentValidator;
import com.university.document.LocalFileStorageService;
import com.university.model.Document;
import com.university.service.DocumentService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class DocumentServiceImpl implements DocumentService {

    private static final Logger logger = LoggerFactory.getLogger(DocumentServiceImpl.class);

    private final DocumentDAO documentDAO;
    private final FileStorageService fileStorageService;
    private final DocumentValidator validator;

    public DocumentServiceImpl() {
        this.documentDAO = new DocumentDAOImpl();
        this.fileStorageService = new LocalFileStorageService();
        this.validator = new DocumentValidator();
    }

    // For testing or DI
    public DocumentServiceImpl(DocumentDAO documentDAO, FileStorageService fileStorageService, DocumentValidator validator) {
        this.documentDAO = documentDAO;
        this.fileStorageService = fileStorageService;
        this.validator = validator;
    }

    @Override
    public Long uploadDocument(InputStream inputStream, String fileName, String mimeType,
                               long fileSize, Long studentId, Long uploadedBy, String description) throws Exception {
        // Build metadata from parameters
        DocumentMetadata metadata = new DocumentMetadata(studentId, fileName, mimeType, fileSize, description, uploadedBy);
        validator.validateMetadata(metadata);

        // Store the file
        String storedPath = fileStorageService.storeFile(inputStream, metadata);

        // Create database record
        Document doc = new Document();
        doc.setFileName(fileName);
        doc.setDescription(description);
        doc.setFileSize(fileSize);
        doc.setFilePath(storedPath);
        doc.setMimeType(mimeType);
        doc.setStudentId(studentId);
        doc.setUploadedBy("User #" + uploadedBy); // adjust as needed
        doc.setUploadedDate(LocalDateTime.now());

        Long docId = documentDAO.insert(doc);
        logger.info("Document uploaded successfully: id={}", docId);
        return docId;
    }

    @Override
    public Optional<Document> getDocumentById(Long documentId) {
        return documentDAO.findById(documentId);
    }

    @Override
    public List<Document> getDocumentsByStudent(Long studentId, int page, int pageSize) {
        return documentDAO.findByStudentId(studentId, page, pageSize);
    }

    @Override
    public Optional<InputStream> getDocumentStream(Long documentId) {
        Optional<Document> docOpt = documentDAO.findById(documentId);
        if (docOpt.isEmpty()) return Optional.empty();

        Document doc = docOpt.get();
        try {
            InputStream stream = fileStorageService.retrieveFile(doc.getFilePath());
            return Optional.of(stream);
        } catch (Exception e) {
            logger.error("Could not open stream for document {}", documentId, e);
            return Optional.empty();
        }
    }

    @Override
    public boolean deleteDocument(Long documentId, Long deletedBy) {
        Optional<Document> docOpt = documentDAO.findById(documentId);
        if (docOpt.isEmpty()) return false;

        Document doc = docOpt.get();
        boolean dbDeleted = documentDAO.softDelete(documentId, deletedBy);
        if (!dbDeleted) {
            logger.error("Soft delete failed for document {}", documentId);
            return false;
        }

        // Delete physical file (best effort)
        boolean fileDeleted = fileStorageService.deleteFile(doc.getFilePath());
        if (!fileDeleted) {
            logger.warn("Physical file could not be deleted: {}", doc.getFilePath());
        }
        return true;
    }

    @Override
    public List<Document> getAllDocuments(int page, int pageSize) {
        return documentDAO.findAll(page, pageSize);
    }

    @Override
    public long countAllDocuments() {
        return documentDAO.countAll();
    }
}