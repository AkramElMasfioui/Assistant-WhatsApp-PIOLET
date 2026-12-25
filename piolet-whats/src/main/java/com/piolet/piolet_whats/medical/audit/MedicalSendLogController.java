
package com.piolet.piolet_whats.medical.audit;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medical/send-logs")
public class MedicalSendLogController {

    private final MedicalSendLogService service;

    public MedicalSendLogController(MedicalSendLogService service) {
        this.service = service;
    }

    @GetMapping
    public List<MedicalSendLog> getAllLogs() {
        return service.getAllLogs();
    }

    @GetMapping("/recipient/{phoneNumber}")
    public List<MedicalSendLog> getLogsByRecipient(
            @PathVariable String phoneNumber) {
        return service.getLogsByRecipient(phoneNumber);
    }
}
