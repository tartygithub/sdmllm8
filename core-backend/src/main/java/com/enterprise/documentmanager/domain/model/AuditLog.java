package com.enterprise.documentmanager.domain.model;

import java.time.LocalDateTime;

public class AuditLog {
    private String id;
    private String documentId;
    private String action; // UPLOADED, SIGNED, WATERMARKED, APPROVED, REJECTED, ARCHIVED, SECURITY_SCAN
    private String performedBy;
    private LocalDateTime timestamp;
    private String details;
    private String ipAddress;

    public AuditLog() {}

    public AuditLog(String id, String documentId, String action, String performedBy, LocalDateTime timestamp, String details, String ipAddress) {
        this.id = id;
        this.documentId = documentId;
        this.action = action;
        this.performedBy = performedBy;
        this.timestamp = timestamp;
        this.details = details;
        this.ipAddress = ipAddress;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getPerformedBy() { return performedBy; }
    public void setPerformedBy(String performedBy) { this.performedBy = performedBy; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
}
