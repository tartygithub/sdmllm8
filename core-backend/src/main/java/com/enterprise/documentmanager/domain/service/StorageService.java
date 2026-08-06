package com.enterprise.documentmanager.domain.service;

import java.io.InputStream;

public interface StorageService {
    String store(InputStream inputStream, String filename, String docId);
    InputStream retrieve(String storagePath);
    void delete(String storagePath);
}
