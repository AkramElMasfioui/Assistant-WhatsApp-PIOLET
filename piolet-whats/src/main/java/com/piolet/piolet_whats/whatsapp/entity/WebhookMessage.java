
package com.piolet.piolet_whats.whatsapp.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "webhook_messages")
public class WebhookMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "whatsapp_message_id", nullable = false, unique = true)
    private String whatsappMessageId;

    @Column(name = "sender", nullable = false)
    private String sender;

    @Column(name = "message_text", columnDefinition = "text")
    private String messageText;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "RECEIVED";

    protected WebhookMessage() {
    }

    public WebhookMessage(String whatsappMessageId, String sender,
                          String messageText, Instant receivedAt) {
        this.whatsappMessageId = whatsappMessageId;
        this.sender = sender;
        this.messageText = messageText;
        this.receivedAt = receivedAt;
        this.status = "RECEIVED";
    }

    public Long getId() {
        return id;
    }

    public String getWhatsappMessageId() {
        return whatsappMessageId;
    }

    public String getSender() {
        return sender;
    }

    public String getMessageText() {
        return messageText;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public String getStatus() {
        return status;
    }

    public void markProcessing() {
        this.status = "PROCESSING";
    }

    public void markProcessed() {
        this.status = "PROCESSED";
    }

    public void markFailed() {
        this.status = "FAILED";
    }
}
