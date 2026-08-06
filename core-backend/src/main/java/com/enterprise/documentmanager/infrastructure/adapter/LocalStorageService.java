package com.enterprise.documentmanager.infrastructure.adapter;

import com.enterprise.documentmanager.domain.service.StorageService;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class LocalStorageService implements StorageService {

    private final Path rootDir;

    public LocalStorageService() {
        this.rootDir = Paths.get("data/storage").toAbsolutePath();
        try {
            Files.createDirectories(this.rootDir);
        } catch (Exception e) {
            throw new RuntimeException("Could not initialize local storage root directory", e);
        }
    }

    @Override
    public String store(InputStream inputStream, String filename, String docId) {
        try {
            Path targetPath = rootDir.resolve(docId + "_" + filename);
            Files.copy(inputStream, targetPath);
            return targetPath.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to store file: " + filename, e);
        }
    }

    @Override
    public InputStream retrieve(String storagePath) {
        try {
            return new FileInputStream(new File(storagePath));
        } catch (Exception e) {
            throw new RuntimeException("Failed to retrieve file from " + storagePath, e);
        }
    }

    @Override
    public void delete(String storagePath) {
        try {
            Files.deleteIfExists(Paths.get(storagePath));
        } catch (Exception e) {
            // Log warning
        }
    }
}
