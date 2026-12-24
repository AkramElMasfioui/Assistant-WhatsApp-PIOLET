
package com.piolet.piolet_whats.order;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/confirm")
    public CustomerOrder confirmOrder(@RequestBody ConfirmOrderRequest request) {
        return orderService.confirmQuote(
                request.customerPhone(),
                request.quoteNumber()
        );
    }

    public record ConfirmOrderRequest(
            String customerPhone,
            Integer quoteNumber
    ) {}
}
