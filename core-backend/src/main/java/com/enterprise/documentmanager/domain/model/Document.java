package com.enterprise.documentmanager.domain.model;

import java.time.LocalDateTime;
import java.util.List;

public class Document {
    private String id;
    private String title;
    private String originalFilename;
    private String mimeType;
    private long fileSize;
    private String storagePath;
    private String status; // UPLOADED, PENDING_APPROVAL, APPROVED, REJECTED, ARCHIVED
    private LocalDateTime uploadTime;
    private String digitalSignature;
    private boolean watermarked;
    private String currentVersion; // e.g. "v1.0"

    // AI Analytical features
    private String summary;
    private List<String> missingSections;
    private double complianceScore;
    private List<String> suggestedImprovements;
    private double qualityScore;
    private String riskLevel; // LOW, MEDIUM, HIGH
    private String riskDescription;
    private boolean duplicateDetected;
    private String duplicateOfId;

    public Document() {}

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getOriginalFilename() { return originalFilename; }
    public void setOriginalFilename(String originalFilename) { this.originalFilename = originalFilename; }

    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }

    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }

    public String getStoragePath() { return storagePath; }
    public void setStoragePath(String storagePath) { this.storagePath = storagePath; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getUploadTime() { return uploadTime; }
    public void setUploadTime(LocalDateTime uploadTime) { this.uploadTime = uploadTime; }

    public String getDigitalSignature() { return digitalSignature; }
    public void setDigitalSignature(String digitalSignature) { this.digitalSignature = digitalSignature; }

    public boolean isWatermarked() { return watermarked; }
    public void setWatermarked(boolean watermarked) { this.watermarked = watermarked; }

    public String getCurrentVersion() { return currentVersion; }
    public void setCurrentVersion(String currentVersion) { this.currentVersion = currentVersion; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public List<String> getMissingSections() { return missingSections; }
    public void setMissingSections(List<String> missingSections) { this.missingSections = missingSections; }

    public double getComplianceScore() { return complianceScore; }
    public void setComplianceScore(double complianceScore) { this.complianceScore = complianceScore; }

    public List<String> getSuggestedImprovements() { return suggestedImprovements; }
    public void setSuggestedImprovements(List<String> suggestedImprovements) { this.suggestedImprovements = suggestedImprovements; }

    public double getQualityScore() { return qualityScore; }
    public void setQualityScore(double qualityScore) { this.qualityScore = qualityScore; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public String getRiskDescription() { return riskDescription; }
    public void setRiskDescription(String riskDescription) { this.riskDescription = riskDescription; }

    public boolean isDuplicateDetected() { return duplicateDetected; }
    public void setDuplicateDetected(boolean duplicateDetected) { this.duplicateDetected = duplicateDetected; }

    public String getDuplicateOfId() { return duplicateOfId; }
    public void setDuplicateOfId(String duplicateOfId) { this.duplicateOfId = duplicateOfId; }
}
