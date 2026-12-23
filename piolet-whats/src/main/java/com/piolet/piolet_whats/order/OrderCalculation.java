
package com.piolet.piolet_whats.order;

import java.math.BigDecimal;

public record OrderCalculation(
        String productCode,
        String productName,
        int quantity,
        BigDecimal totalPrice
) {
}
