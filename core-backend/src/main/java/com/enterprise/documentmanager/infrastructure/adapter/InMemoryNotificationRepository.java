package com.enterprise.documentmanager.infrastructure.adapter;

import com.enterprise.documentmanager.domain.model.Notification;
import com.enterprise.documentmanager.domain.repository.NotificationRepository;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class InMemoryNotificationRepository implements NotificationRepository {
    private final Map<String, Notification> store = new ConcurrentHashMap<>();

    @Override
    public Notification save(Notification notification) {
        if (notification.getId() == null) {
            notification.setId(UUID.randomUUID().toString());
        }
        store.put(notification.getId(), notification);
        return notification;
    }

    @Override
    public List<Notification> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public List<Notification> findByRecipient(String recipient) {
        return store.values().stream()
                .filter(n -> Objects.equals(n.getRecipient(), recipient))
                .collect(Collectors.toList());
    }
}
