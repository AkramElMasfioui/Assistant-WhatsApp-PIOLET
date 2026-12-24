
package com.piolet.piolet_whats.ai;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiTestController {

    private final AiConversationService aiConversationService;

    public AiTestController(AiConversationService aiConversationService) {
        this.aiConversationService = aiConversationService;
    }

    @PostMapping("/understand")
    public String understand(@RequestBody AiTestRequest request) {
        return aiConversationService.process(
                request.phone(),
                request.message()
        );
    }

    public record AiTestRequest(
            String phone,
            String message
    ) {}
}
