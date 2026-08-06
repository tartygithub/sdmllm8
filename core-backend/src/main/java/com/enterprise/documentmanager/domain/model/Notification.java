package com.enterprise.documentmanager.domain.model;

import java.time.LocalDateTime;

public class Notification {
    private String id;
    private String recipient;
    private String subject;
    private String message;
    private String channel; // EMAIL, SMS, IN_APP
    private boolean read;
    private LocalDateTime sentTime;

    public Notification() {}

    public Notification(String id, String recipient, String subject, String message, String channel, boolean read, LocalDateTime sentTime) {
        this.id = id;
        this.recipient = recipient;
        this.subject = subject;
        this.message = message;
        this.channel = channel;
        this.read = read;
        this.sentTime = sentTime;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getChannel() { return channel; }
    public void setChannel(String channel) { this.channel = channel; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public LocalDateTime getSentTime() { return sentTime; }
    public void setSentTime(LocalDateTime sentTime) { this.sentTime = sentTime; }
}
