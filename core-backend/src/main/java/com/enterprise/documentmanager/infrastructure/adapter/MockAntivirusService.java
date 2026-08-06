package com.enterprise.documentmanager.infrastructure.adapter;

import com.enterprise.documentmanager.domain.service.AntivirusService;
import org.springframework.stereotype.Component;
import java.io.InputStream;

@Component
public class MockAntivirusService implements AntivirusService {

    @Override
    public boolean scan(InputStream fileStream, String filename) {
        if (filename == null) return true;
        String lower = filename.toLowerCase();

        // Block simple simulation of malicious payloads (ClamAV mock)
        if (lower.contains("eicar") || lower.contains(".exe") || lower.contains("malicious")) {
            return false;
        }
        return true;
    }
}
