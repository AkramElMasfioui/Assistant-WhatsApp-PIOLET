package com.piolet.piolet_whats.whatsapp.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "webhook_messages")
public class WebhookMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "whatsapp_message_id", nullable = false, unique = true)
    private String whatsappMessageId;

    @Column(nullable = false)
    private String sender;

    @Column(name = "message_text")
    private String messageText;

    @Column(name = "message_type", nullable = false)
    private String messageType;

    @Column(name = "media_id")
    private String mediaId;

    @Column(name = "mime_type")
    private String mimeType;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    @Column(nullable = false)
    private String status;

    protected WebhookMessage() {
    }

    public WebhookMessage(
            String whatsappMessageId,
            String sender,
            String messageText,
            Instant receivedAt
    ) {
        this(whatsappMessageId, sender, messageText, receivedAt, "TEXT", null, null);
    }

    public WebhookMessage(
            String whatsappMessageId,
            String sender,
            String messageText,
            Instant receivedAt,
            String messageType,
            String mediaId,
            String mimeType
    ) {
        this.whatsappMessageId = whatsappMessageId;
        this.sender = sender;
        this.messageText = messageText;
        this.receivedAt = receivedAt;
        this.messageType = messageType;
        this.mediaId = mediaId;
        this.mimeType = mimeType;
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

    public String getMessageType() {
        return messageType;
    }

    public String getMediaId() {
        return mediaId;
    }

    public String getMimeType() {
        return mimeType;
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
