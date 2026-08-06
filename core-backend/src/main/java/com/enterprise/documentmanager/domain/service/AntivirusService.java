package com.enterprise.documentmanager.domain.service;

import java.io.InputStream;

public interface AntivirusService {
    boolean scan(InputStream fileStream, String filename);
}
