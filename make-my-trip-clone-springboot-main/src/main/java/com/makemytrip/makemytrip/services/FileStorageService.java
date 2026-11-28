package com.makemytrip.makemytrip.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class FileStorageService {

    public static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5 MB
    public static final int MAX_PHOTOS_PER_REVIEW = 5;

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(".jpg", ".jpeg", ".png", ".webp");

    private final Path storageDirectory;

    public FileStorageService(@Value("${makemytrip.upload.dir:uploads/reviews}") String uploadDir) {
        this.storageDirectory = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.storageDirectory);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize upload storage directory", e);
        }
    }

    /**
     * Validates and securely stores an uploaded image file, returning its public URL reference.
     */
    public String storeFile(MultipartFile file) {
        validateFile(file);

        String originalFilename = file.getOriginalFilename();
        String extension = getSafeExtension(originalFilename);
        String uniqueFilename = "rev_img_" + UUID.randomUUID().toString().replace("-", "") + extension;

        Path targetLocation = this.storageDirectory.resolve(uniqueFilename).normalize();

        // Path traversal defense
        if (!targetLocation.startsWith(this.storageDirectory)) {
            throw new SecurityException("Invalid file storage target: Path traversal attempt detected.");
        }

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store uploaded review photograph", e);
        }

        return "/uploads/reviews/" + uniqueFilename;
    }

    /**
     * Validates magic bytes, size, and format of the uploaded photograph.
     */
    public void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Cannot upload empty or null file");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds maximum permitted limit of 5MB");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            throw new IllegalArgumentException("File must have a valid filename");
        }

        // Prevent path traversal in original name
        if (originalFilename.contains("..") || originalFilename.contains("/") || originalFilename.contains("\\")) {
            throw new SecurityException("Filename contains invalid path traversal characters");
        }

        String extension = getSafeExtension(originalFilename);
        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new IllegalArgumentException("Unsupported file extension. Allowed formats: JPEG, PNG, WebP.");
        }

        // Magic bytes validation to ensure file content matches image type
        try (InputStream is = file.getInputStream()) {
            byte[] header = new byte[12];
            int read = is.read(header);
            if (read < 4) {
                throw new IllegalArgumentException("Corrupted or invalid image header.");
            }

            if (!isSupportedImageFormat(header)) {
                throw new IllegalArgumentException("File signature verification failed: File is not a valid JPEG, PNG, or WebP image.");
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to inspect file magic bytes", e);
        }
    }

    private boolean isSupportedImageFormat(byte[] header) {
        // JPEG: FF D8 FF
        if ((header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8 && (header[2] & 0xFF) == 0xFF) {
            return true;
        }

        // PNG: 89 50 4E 47 (0x89 'P' 'N' 'G')
        if ((header[0] & 0xFF) == 0x89 && header[1] == 'P' && header[2] == 'N' && header[3] == 'G') {
            return true;
        }

        // WebP: 'R' 'I' 'F' 'F' ... 'W' 'E' 'B' 'P'
        if (header.length >= 12 &&
                header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F' &&
                header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P') {
            return true;
        }

        return false;
    }

    private String getSafeExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == filename.length() - 1) {
            throw new IllegalArgumentException("File has no extension");
        }
        return filename.substring(dotIndex).toLowerCase();
    }

    /**
     * Deletes a photograph file safely from disk.
     */
    public boolean deleteFile(String relativeUrl) {
        if (relativeUrl == null || !relativeUrl.startsWith("/uploads/reviews/")) {
            return false;
        }

        String filename = relativeUrl.substring("/uploads/reviews/".length());
        Path filePath = this.storageDirectory.resolve(filename).normalize();

        // Safety check: must stay within storage directory
        if (!filePath.startsWith(this.storageDirectory)) {
            throw new SecurityException("Illegal file deletion attempt: Path traversal detected.");
        }

        try {
            return Files.deleteIfExists(filePath);
        } catch (IOException e) {
            return false;
        }
    }

    public Path getStorageDirectory() {
        return storageDirectory;
    }
}

