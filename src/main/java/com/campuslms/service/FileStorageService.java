package com.campuslms.service;

import com.campuslms.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> BLOCKED_EXTENSIONS = Set.of(
            "exe", "bat", "cmd", "sh", "ps1", "msi", "jar", "js", "vbs", "scr", "com", "pif"
    );

    private final Path root;

    public FileStorageService(@Value("${app.upload-dir:uploads}") String uploadDir) {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not create upload directory: " + root, ex);
        }
    }

    public StoredFile store(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Please choose a non-empty file to upload.");
        }
        String originalName = sanitize(file.getOriginalFilename());
        String extension = extensionOf(originalName);
        if (BLOCKED_EXTENSIONS.contains(extension)) {
            throw new BusinessException("Files of type ." + extension + " are not allowed.");
        }

        String relativeName = folder + "/" + UUID.randomUUID() + (extension.isBlank() ? "" : "." + extension);
        Path destination = root.resolve(relativeName).normalize();
        if (!destination.startsWith(root)) {
            throw new BusinessException("Invalid file path.");
        }
        try {
            Files.createDirectories(destination.getParent());
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new BusinessException("Could not save the uploaded file. Please try again.");
        }
        return new StoredFile(originalName, relativeName.replace('\\', '/'), file.getContentType(), file.getSize());
    }

    public Resource load(String storedFileName) {
        Path file = root.resolve(storedFileName).normalize();
        if (!file.startsWith(root) || !Files.exists(file)) {
            throw new BusinessException("The requested file is no longer available.");
        }
        return new FileSystemResource(file);
    }

    public void delete(String storedFileName) {
        if (storedFileName == null) {
            return;
        }
        Path file = root.resolve(storedFileName).normalize();
        if (file.startsWith(root)) {
            try {
                Files.deleteIfExists(file);
            } catch (IOException ignored) {
                // Best-effort cleanup; a missing file must not break the request.
            }
        }
    }

    private String sanitize(String fileName) {
        String clean = Paths.get(Objects.requireNonNullElse(fileName, "file")).getFileName().toString();
        clean = clean.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
        if (clean.isBlank()) {
            return "file";
        }
        return clean.length() > 180 ? clean.substring(clean.length() - 180) : clean;
    }

    private String extensionOf(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    public record StoredFile(String originalName, String storedName, String contentType, long size) {
    }
}
