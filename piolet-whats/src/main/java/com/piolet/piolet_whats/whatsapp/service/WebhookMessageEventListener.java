
package com.piolet.piolet_whats.whatsapp.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

@Component
public class WebhookMessageEventListener {

    private final WebhookMessageProcessor messageProcessor;

    public WebhookMessageEventListener(WebhookMessageProcessor messageProcessor) {
        this.messageProcessor = messageProcessor;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(WebhookMessageReceivedEvent event) {
        messageProcessor.processMessage(event.messageId());
    }
}
