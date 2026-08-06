package com.enterprise.documentmanager.infrastructure.adapter;

import com.enterprise.documentmanager.domain.model.AuditLog;
import com.enterprise.documentmanager.domain.repository.AuditLogRepository;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class InMemoryAuditLogRepository implements AuditLogRepository {
    private final Map<String, AuditLog> store = new ConcurrentHashMap<>();

    @Override
    public AuditLog save(AuditLog auditLog) {
        if (auditLog.getId() == null) {
            auditLog.setId(UUID.randomUUID().toString());
        }
        store.put(auditLog.getId(), auditLog);
        return auditLog;
    }

    @Override
    public List<AuditLog> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public List<AuditLog> findByDocumentId(String documentId) {
        return store.values().stream()
                .filter(log -> Objects.equals(log.getDocumentId(), documentId))
                .collect(Collectors.toList());
    }
}
