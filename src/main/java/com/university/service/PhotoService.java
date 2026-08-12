package com.university.service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.imageio.stream.ImageInputStream;
/**
 * Handles photo validation, storage, and optional resizing.
 * All uploaded photos are stored outside the web application root.
 */
public class PhotoService {

    private static final Logger logger = LoggerFactory.getLogger(PhotoService.class);
    private static final Path STORAGE_DIR = Paths.get("D:/usms-storage/photos"); // adjust as needed
    private static final long MAX_FILE_SIZE = 2 * 1024 * 1024; // 2 MB
    private static final int MAX_WIDTH = 2000;
    private static final int MAX_HEIGHT = 2000;

    static {
        try {
            Files.createDirectories(STORAGE_DIR);
        } catch (IOException e) {
            throw new RuntimeException("Could not create photo storage directory: " + STORAGE_DIR, e);
        }
    }

    /**
     * Validates the uploaded image (content type, magic bytes, dimensions),
     * optionally resizes it, and saves it to the secure storage directory.
     *
     * @param inputStream the uploaded file content
     * @return the relative path to the stored photo (e.g., "profiles/abc123.jpg")
     * @throws IllegalArgumentException if the file is not a valid image or violates constraints
     * @throws IOException if storage fails
     */
    public String validateAndStorePhoto(InputStream inputStream) throws IOException {
        // Read bytes once for multiple validations
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        inputStream.transferTo(baos);
        byte[] fileBytes = baos.toByteArray();

        if (fileBytes.length > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds 2 MB.");
        }

        // Validate as image using ImageIO
        BufferedImage image;
        try (ByteArrayInputStream bis = new ByteArrayInputStream(fileBytes)) {
            image = ImageIO.read(bis);
        }
        if (image == null) {
            throw new IllegalArgumentException("Uploaded file is not a valid image.");
        }

        int width = image.getWidth();
        int height = image.getHeight();
        if (width > MAX_WIDTH || height > MAX_HEIGHT) {
            throw new IllegalArgumentException("Image dimensions exceed " + MAX_WIDTH + "x" + MAX_HEIGHT + " px.");
        }

        // Determine the actual format (JPEG or PNG)
        String formatName;
        try (ByteArrayInputStream bis = new ByteArrayInputStream(fileBytes)) {
            try (ImageInputStream iis = ImageIO.createImageInputStream(bis)) {
                java.util.Iterator<javax.imageio.ImageReader> readers = ImageIO.getImageReaders(iis);
                if (readers.hasNext()) {
                    formatName = readers.next().getFormatName().toLowerCase();
                } else {
                    throw new IllegalArgumentException("Cannot determine image format.");
                }
            }
        }
        if (!"jpeg".equals(formatName) && !"png".equals(formatName)) {
            throw new IllegalArgumentException("Only JPEG and PNG images are allowed.");
        }

        // Optionally resize to a max profile dimension (e.g., 400x400)
        BufferedImage finalImage = resizeIfNeeded(image, 400, 400);

        // Generate a random filename
        String extension = "jpeg".equals(formatName) ? "jpg" : formatName;
        String storedName = UUID.randomUUID().toString() + "." + extension;
        Path destination = STORAGE_DIR.resolve(storedName);
        // Verify path stays within storage directory (prevent path traversal)
        if (!destination.normalize().startsWith(STORAGE_DIR)) {
            throw new SecurityException("Invalid file path.");
        }

        // Write the final image
        ImageIO.write(finalImage, formatName, destination.toFile());
        logger.info("Photo stored: {}", destination);

        // Return the relative path (just the filename, or a subpath)
        return storedName;
    }

    /**
     * Reads a photo from storage and returns its InputStream.
     */
    public InputStream getPhotoInputStream(String storedName) throws IOException {
        Path file = STORAGE_DIR.resolve(storedName);
        if (!Files.exists(file) || !file.normalize().startsWith(STORAGE_DIR)) {
            throw new FileNotFoundException("Photo not found.");
        }
        return new FileInputStream(file.toFile());
    }

    // -------- private helpers --------
    private BufferedImage resizeIfNeeded(BufferedImage original, int maxWidth, int maxHeight) {
        int w = original.getWidth();
        int h = original.getHeight();
        if (w <= maxWidth && h <= maxHeight) {
            return original; // no resize needed
        }

        double scale = Math.min((double) maxWidth / w, (double) maxHeight / h);
        int newW = (int) (w * scale);
        int newH = (int) (h * scale);

        BufferedImage resized = new BufferedImage(newW, newH, original.getType() == BufferedImage.TYPE_CUSTOM
                ? BufferedImage.TYPE_INT_RGB : original.getType());
        Graphics2D g = resized.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(original, 0, 0, newW, newH, null);
        g.dispose();
        return resized;
    }
}