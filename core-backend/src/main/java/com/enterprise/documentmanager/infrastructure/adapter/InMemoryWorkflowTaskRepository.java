package com.enterprise.documentmanager.infrastructure.adapter;

import com.enterprise.documentmanager.domain.model.WorkflowTask;
import com.enterprise.documentmanager.domain.repository.WorkflowTaskRepository;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class InMemoryWorkflowTaskRepository implements WorkflowTaskRepository {
    private final Map<String, WorkflowTask> store = new ConcurrentHashMap<>();

    @Override
    public WorkflowTask save(WorkflowTask task) {
        if (task.getId() == null) {
            task.setId(UUID.randomUUID().toString());
        }
        store.put(task.getId(), task);
        return task;
    }

    @Override
    public Optional<WorkflowTask> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<WorkflowTask> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public List<WorkflowTask> findByDocumentId(String documentId) {
        return store.values().stream()
                .filter(t -> Objects.equals(t.getDocumentId(), documentId))
                .collect(Collectors.toList());
    }

    @Override
    public List<WorkflowTask> findByStatus(String status) {
        return store.values().stream()
                .filter(t -> Objects.equals(t.getStatus(), status))
                .collect(Collectors.toList());
    }
}
