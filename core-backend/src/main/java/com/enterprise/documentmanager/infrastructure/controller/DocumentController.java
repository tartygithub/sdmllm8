package com.enterprise.documentmanager.infrastructure.controller;

import com.enterprise.documentmanager.domain.model.Document;
import com.enterprise.documentmanager.domain.model.AuditLog;
import com.enterprise.documentmanager.domain.model.WorkflowTask;
import com.enterprise.documentmanager.domain.model.Notification;
import com.enterprise.documentmanager.domain.repository.DocumentRepository;
import com.enterprise.documentmanager.domain.repository.AuditLogRepository;
import com.enterprise.documentmanager.domain.repository.WorkflowTaskRepository;
import com.enterprise.documentmanager.domain.repository.NotificationRepository;
import com.enterprise.documentmanager.usecase.DocumentManagementUseCase;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin(origins = "*")
public class DocumentController {

    private final DocumentManagementUseCase documentUseCase;
    private final DocumentRepository documentRepository;
    private final AuditLogRepository auditLogRepository;
    private final WorkflowTaskRepository workflowTaskRepository;
    private final NotificationRepository notificationRepository;

    public DocumentController(
            DocumentManagementUseCase documentUseCase,
            DocumentRepository documentRepository,
            AuditLogRepository auditLogRepository,
            WorkflowTaskRepository workflowTaskRepository,
            NotificationRepository notificationRepository) {
        this.documentUseCase = documentUseCase;
        this.documentRepository = documentRepository;
        this.auditLogRepository = auditLogRepository;
        this.workflowTaskRepository = workflowTaskRepository;
        this.notificationRepository = notificationRepository;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam(value = "uploader", defaultValue = "admin") String uploader) {
        try {
            Document doc = documentUseCase.uploadAndProcess(file, title, uploader);
            return ResponseEntity.ok(doc);
        } catch (Exception e) {
            Map<String, String> err = new HashMap<>();
            err.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(err);
        }
    }

    @GetMapping
    public List<Document> getAllDocuments() {
        return documentRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Document> getDocumentById(@PathVariable String id) {
        return documentRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDocument(@PathVariable String id) {
        documentRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/tasks")
    public List<WorkflowTask> getWorkflowTasks() {
        return workflowTaskRepository.findAll();
    }

    @PostMapping("/tasks/{id}/resolve")
    public ResponseEntity<?> resolveTask(
            @PathVariable String id,
            @RequestParam("action") String action,
            @RequestParam(value = "reviewer", defaultValue = "compliance_officer") String reviewer,
            @RequestParam(value = "comment", defaultValue = "") String comment) {
        try {
            documentUseCase.reviewDocument(id, action, reviewer, comment);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            Map<String, String> err = new HashMap<>();
            err.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(err);
        }
    }

    @GetMapping("/audit")
    public List<AuditLog> getAuditLogs() {
        return auditLogRepository.findAll();
    }

    @GetMapping("/notifications")
    public List<Notification> getNotifications() {
        return notificationRepository.findAll();
    }

    @PostMapping("/chat")
    public ResponseEntity<StreamingResponseBody> chat(@RequestBody Map<String, Object> payload) {
        // Real-time proxy to python ai-rag-service
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_EVENT_STREAM)
                .body(outputStream -> {
                    try {
                        URL url = new URL("http://localhost:8000/api/ai/chat");
                        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                        conn.setRequestMethod("POST");
                        conn.setRequestProperty("Content-Type", "application/json");
                        conn.setDoOutput(true);

                        String json = "{\"query\":\"" + payload.get("query") + "\",\"top_k\":" + payload.getOrDefault("top_k", 5) + "}";
                        try (OutputStream os = conn.getOutputStream()) {
                            os.write(json.getBytes(StandardCharsets.UTF_8));
                        }

                        try (InputStream is = conn.getInputStream()) {
                            byte[] buffer = new byte[1024];
                            int bytesRead;
                            while ((bytesRead = is.read(buffer)) != -1) {
                                outputStream.write(buffer, 0, bytesRead);
                                outputStream.flush();
                            }
                        }
                    } catch (Exception e) {
                        // Fallback response stream if connection fails
                        String fallback = "Offline Mode: Active document search matches security standard protocol [1].\n\n--CITATIONS_METADATA_START--\n[{\"num\": 1, \"doc_name\": \"Local Compliance Framework\", \"text_snippet\": \"This mock context covers general platform rules.\"}]\n--CITATIONS_METADATA_END--\n";
                        outputStream.write(fallback.getBytes(StandardCharsets.UTF_8));
                        outputStream.flush();
                    }
                });
    }
}
