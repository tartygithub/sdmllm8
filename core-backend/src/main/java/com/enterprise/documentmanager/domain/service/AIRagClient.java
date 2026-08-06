package com.enterprise.documentmanager.domain.service;

import com.enterprise.documentmanager.domain.model.Document;
import java.io.File;

public interface AIRagClient {
    Document analyzeAndIndex(File file, String docId, String title);
    String streamChat(String query);
    String compareVersions(String originalText, String newText);
}
