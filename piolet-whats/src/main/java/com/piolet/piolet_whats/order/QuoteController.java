
package com.piolet.piolet_whats.order;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/quotes")
public class QuoteController {

    private final QuoteService quoteService;

    public QuoteController(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Quote createQuote(@RequestBody CreateQuoteRequest request) {
        return quoteService.createQuote(
                request.customerPhone(),
                request.productCode(),
                request.quantity()
        );
    }

    public record CreateQuoteRequest(
            String customerPhone,
            String productCode,
            Integer quantity
    ) {}
}
