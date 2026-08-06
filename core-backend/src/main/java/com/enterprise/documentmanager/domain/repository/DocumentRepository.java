package com.enterprise.documentmanager.domain.repository;

import com.enterprise.documentmanager.domain.model.Document;
import java.util.List;
import java.util.Optional;

public interface DocumentRepository {
    Document save(Document document);
    Optional<Document> findById(String id);
    List<Document> findAll();
    void deleteById(String id);
}
