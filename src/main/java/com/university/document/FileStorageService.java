package com.university.document;

import java.io.InputStream;
import java.util.Optional;

public interface FileStorageService {
    /**
     * Stores the file and returns the full path where it was saved.
     */
    String storeFile(InputStream inputStream, DocumentMetadata metadata) throws Exception;

    /**
     * Retrieves an InputStream for the given file path.
     */
    InputStream retrieveFile(String filePath) throws Exception;

    /**
     * Deletes the file at the given path. Returns true if successful.
     */
    boolean deleteFile(String filePath);
}