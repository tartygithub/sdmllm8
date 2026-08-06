package com.enterprise.documentmanager.infrastructure.adapter;

import com.enterprise.documentmanager.domain.model.Document;
import com.enterprise.documentmanager.domain.repository.DocumentRepository;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryDocumentRepository implements DocumentRepository {
    private final Map<String, Document> store = new ConcurrentHashMap<>();

    @Override
    public Document save(Document document) {
        if (document.getId() == null) {
            document.setId(UUID.randomUUID().toString());
        }
        store.put(document.getId(), document);
        return document;
    }

    @Override
    public Optional<Document> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Document> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void deleteById(String id) {
        store.remove(id);
    }
}
