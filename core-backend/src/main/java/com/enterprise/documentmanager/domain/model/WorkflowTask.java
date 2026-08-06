package com.enterprise.documentmanager.domain.model;

import java.time.LocalDateTime;

public class WorkflowTask {
    private String id;
    private String documentId;
    private String documentTitle;
    private String stepName; // e.g. "Compliance Review", "Executive Approval"
    private String status; // PENDING, APPROVED, REJECTED
    private String assignedTo;
    private LocalDateTime createdTime;
    private LocalDateTime completedTime;
    private String comment;

    public WorkflowTask() {}

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public String getDocumentTitle() { return documentTitle; }
    public void setDocumentTitle(String documentTitle) { this.documentTitle = documentTitle; }

    public String getStepName() { return stepName; }
    public void setStepName(String stepName) { this.stepName = stepName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAssignedTo() { return assignedTo; }
    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }

    public LocalDateTime getCreatedTime() { return createdTime; }
    public void setCreatedTime(LocalDateTime createdTime) { this.createdTime = createdTime; }

    public LocalDateTime getCompletedTime() { return completedTime; }
    public void setCompletedTime(LocalDateTime completedTime) { this.completedTime = completedTime; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
