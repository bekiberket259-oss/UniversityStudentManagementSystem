package com.university.document;
import java.io.InputStream;
import java.util.Set;

public class DocumentValidator {

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10 MB
    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
        "application/pdf",
        "image/jpeg",
        "image/png",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    public void validateMetadata(DocumentMetadata metadata) throws IllegalArgumentException {
        if (metadata.getOriginalFileName() == null || metadata.getOriginalFileName().isBlank()) {
            throw new IllegalArgumentException("File name is required");
        }
        if (metadata.getFileSize() <= 0 || metadata.getFileSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size must be between 1 byte and 10 MB");
        }
        if (!ALLOWED_MIME_TYPES.contains(metadata.getMimeType())) {
            throw new IllegalArgumentException("MIME type not allowed: " + metadata.getMimeType());
        }
    }

    public String detectContentType(InputStream inputStream) {
        // Simple extension‑based detection; in production use Apache Tika
        // For now, return the original MIME (the caller has already validated it)
        // In a real implementation, read the first bytes and probe.
        // We'll just return "application/octet-stream" and skip actual detection to avoid complexity.
        return "application/octet-stream"; // placeholder – adjust as needed
    }

    public Set<String> getAllowedMimeTypes() {
        return ALLOWED_MIME_TYPES;
    }
}