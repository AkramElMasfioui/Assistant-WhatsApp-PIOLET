package com.piolet.piolet_whats.medical.review;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/medical/review-cases")
public class MedicalReviewCaseController {

    private final MedicalReviewCaseService reviewCaseService;

    public MedicalReviewCaseController(MedicalReviewCaseService reviewCaseService) {
        this.reviewCaseService = reviewCaseService;
    }

    @GetMapping
    public List<ReviewCaseResponse> getAllCases() {
        return reviewCaseService.getAllCases()
                .stream()
                .map(reviewCase -> new ReviewCaseResponse(
                        reviewCase.getId(),
                        reviewCase.getSenderPhone(),
                        reviewCase.getReasonCode(),
                        reviewCase.getStatus(),
                        reviewCase.getCreatedAt()
                ))
                .toList();
    }

    public record ReviewCaseResponse(
            Long id,
            String senderPhone,
            String reasonCode,
            String status,
            LocalDateTime createdAt
    ) {}
}