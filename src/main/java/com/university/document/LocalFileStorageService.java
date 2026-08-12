package com.university.document;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.*;
import java.util.UUID;

public class LocalFileStorageService implements FileStorageService {

    private static final Logger logger = LoggerFactory.getLogger(LocalFileStorageService.class);
    private final Path storageDir;

    public LocalFileStorageService() {
        this.storageDir = Paths.get("D:/usms-storage/documents"); // Adjust as needed
        try {
            Files.createDirectories(storageDir);
        } catch (IOException e) {
            throw new RuntimeException("Could not create storage directory", e);
        }
    }

    @Override
    public String storeFile(InputStream inputStream, DocumentMetadata metadata) throws Exception {
        String sanitized = metadata.getOriginalFileName().replaceAll("[^a-zA-Z0-9._-]", "_");
        String storedName = UUID.randomUUID().toString() + "_" + sanitized;
        Path destination = storageDir.resolve(storedName);
        Files.copy(inputStream, destination, StandardCopyOption.REPLACE_EXISTING);
        return destination.toString();
    }

    @Override
    public InputStream retrieveFile(String filePath) throws Exception {
        Path path = Paths.get(filePath);
        return new FileInputStream(path.toFile());
    }

    @Override
    public boolean deleteFile(String filePath) {
        try {
            return Files.deleteIfExists(Paths.get(filePath));
        } catch (IOException e) {
            logger.error("Could not delete file: {}", filePath, e);
            return false;
        }
    }
}