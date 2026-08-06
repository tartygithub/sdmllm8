package com.enterprise.documentmanager.domain.repository;

import com.enterprise.documentmanager.domain.model.Notification;
import java.util.List;

public interface NotificationRepository {
    Notification save(Notification notification);
    List<Notification> findAll();
    List<Notification> findByRecipient(String recipient);
}
