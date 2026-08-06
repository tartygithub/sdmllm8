package com.enterprise.documentmanager.domain.repository;

import com.enterprise.documentmanager.domain.model.AuditLog;
import java.util.List;

public interface AuditLogRepository {
    AuditLog save(AuditLog auditLog);
    List<AuditLog> findAll();
    List<AuditLog> findByDocumentId(String documentId);
}
