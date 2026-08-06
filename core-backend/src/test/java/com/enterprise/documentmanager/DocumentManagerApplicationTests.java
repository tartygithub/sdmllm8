package com.enterprise.documentmanager;

import com.enterprise.documentmanager.domain.model.Document;
import com.enterprise.documentmanager.domain.model.WorkflowTask;
import com.enterprise.documentmanager.domain.repository.DocumentRepository;
import com.enterprise.documentmanager.domain.repository.WorkflowTaskRepository;
import com.enterprise.documentmanager.usecase.DocumentManagementUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DocumentManagerApplicationTests {

    @Autowired
    private DocumentManagementUseCase documentUseCase;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private WorkflowTaskRepository workflowTaskRepository;

    @Test
    void contextLoads() {
        assertNotNull(documentUseCase);
    }

    @Test
    void testUploadAndWorkflowProcess() throws Exception {
        MockMultipartFile mockFile = new MockMultipartFile(
                "file",
                "test_policy.pdf",
                "application/pdf",
                "Mock PDF content for enterprise policy guidelines.".getBytes()
        );

        Document doc = documentUseCase.uploadAndProcess(mockFile, "Test Policy Document", "test_user");

        assertNotNull(doc);
        assertEquals("Test Policy Document", doc.getTitle());
        assertEquals("PENDING_APPROVAL", doc.getStatus());
        assertTrue(doc.isWatermarked());
        assertNotNull(doc.getDigitalSignature());

        // Assert AI analytical properties are loaded
        assertNotNull(doc.getSummary());
        assertTrue(doc.getComplianceScore() > 0);
        assertNotNull(doc.getRiskLevel());

        // Assert workflow task was initiated
        List<WorkflowTask> tasks = workflowTaskRepository.findByDocumentId(doc.getId());
        assertEquals(1, tasks.size());
        WorkflowTask task = tasks.get(0);
        assertEquals("PENDING", task.getStatus());
        assertEquals("compliance_officer", task.getAssignedTo());

        // Resolve workflow task
        documentUseCase.reviewDocument(task.getId(), "APPROVED", "compliance_officer", "Looks excellent");

        // Verify state update
        Document updatedDoc = documentRepository.findById(doc.getId()).orElse(null);
        assertNotNull(updatedDoc);
        assertEquals("APPROVED", updatedDoc.getStatus());
    }

    @Test
    void testUploadMaliciousFileBlock() {
        MockMultipartFile maliciousFile = new MockMultipartFile(
                "file",
                "eicar_threat.exe",
                "application/octet-stream",
                "X5O!P%@AP[4\\PZX54(P^)7CC)7}$EICAR-STANDARD-ANTIVIRUS-TEST-FILE!$H+H*".getBytes()
        );

        assertThrows(SecurityException.class, () -> {
            documentUseCase.uploadAndProcess(maliciousFile, "Malicious Upload", "attacker");
        });
    }
}
