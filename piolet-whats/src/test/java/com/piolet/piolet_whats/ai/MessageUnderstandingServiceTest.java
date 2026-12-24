package com.piolet.piolet_whats.ai;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MessageUnderstandingServiceTest {

    @Test
    void shouldRejectEmptyMessage() {

        ChatModel chatModel = mock(ChatModel.class);
        ChatClient.Builder builder = ChatClient.builder(chatModel);

        ParsedMessageValidator validator =
                new ParsedMessageValidator();

        CatalogTools catalogTools = mock(CatalogTools.class);

        MessageUnderstandingService service =
                new MessageUnderstandingService(
                        builder,
                        validator,
                        catalogTools
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.understand(" ")
        );

        verifyNoInteractions(chatModel);
    }
}
