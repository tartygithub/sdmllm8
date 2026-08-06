package com.enterprise.documentmanager.domain.repository;

import com.enterprise.documentmanager.domain.model.WorkflowTask;
import java.util.List;
import java.util.Optional;

public interface WorkflowTaskRepository {
    WorkflowTask save(WorkflowTask task);
    Optional<WorkflowTask> findById(String id);
    List<WorkflowTask> findAll();
    List<WorkflowTask> findByDocumentId(String documentId);
    List<WorkflowTask> findByStatus(String status);
}
